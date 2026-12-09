# Entregável Semana 13: Arquitetura de Dados e Contextos Delimitados em um ERP

**Disciplina:** Modelagem de Banco de Dados
**Aluno(a):** _preencher_

Este projeto divide um ERP de uma loja de varejo (eletrônicos e vestuário) em **3 contextos delimitados**: Vendas, Estoque e Financeiro. Cada contexto usa o SGBD mais adequado ao seu padrão de acesso aos dados (**persistência poliglota**).

## Estrutura do repositório

```
semana-13-erp-poliglota/
├── README.md                          # arquitetura, justificativas, integração e reflexão
├── financeiro/                        # PostgreSQL (relacional)
│   ├── 01_faturas.sql                 # tabela faturas + 2 registros + SUM
│   └── 02_bonus_transacao_saldo.sql   # bônus: BEGIN/COMMIT/ROLLBACK com saldo insuficiente
├── estoque/                           # MongoDB (documentos)
│   └── produtos.js                    # produtos com atributos variáveis
└── vendas/                            # Redis (chave-valor)
    └── carrinho.redis                 # sessão + carrinho com TTL + publicação do evento
```

## Como executar

```bash
# Financeiro (PostgreSQL)
psql -U postgres -f financeiro/01_faturas.sql
psql -U postgres -d erp_financeiro -f financeiro/02_bonus_transacao_saldo.sql

# Estoque (MongoDB)
mongosh --file estoque/produtos.js

# Vendas (Redis)
redis-cli < vendas/carrinho.redis
```

> Os scripts SQL e Redis foram testados no PostgreSQL 16 e no Redis 7.0. No bônus, o erro do cenário 2 é **proposital**: ele prova que a transação foi abortada.

---

## Parte 1: Desenho da arquitetura e contextos

```mermaid
flowchart LR
  subgraph V["Contexto VENDAS · Redis"]
    C[Sessão + Carrinho<br/>Hash com TTL]
  end
  subgraph E["Contexto ESTOQUE · MongoDB"]
    P[(produtos<br/>documentos flexíveis)]
  end
  subgraph F["Contexto FINANCEIRO · PostgreSQL"]
    T[(faturas<br/>contas_cliente)]
  end
  C -- "evento VendaFinalizada<br/>(fila:estoque)" --> P
  C -- "evento VendaFinalizada<br/>(fila:financeiro)" --> T
```

### Limites de cada contexto

| Contexto | Responsabilidade (o que está dentro) | O que NÃO é dele |
|---|---|---|
| **Vendas** | Sessão do cliente, carrinho, finalização da compra (checkout) | Não controla quantidade em estoque nem cobrança |
| **Estoque** | Catálogo de produtos, especificações técnicas, quantidade disponível, baixa de estoque | Não sabe de pagamentos nem de carrinhos |
| **Financeiro** | Faturas, saldos de clientes, pagamentos, relatórios de faturamento | Não sabe detalhes técnicos dos produtos |

Cada contexto tem **seu próprio banco**. Um contexto nunca escreve no banco de outro. A comunicação acontece por **eventos** (Parte 3) e por identificadores compartilhados: `sku` do produto, `cliente_id` e `pedido_id`.

### Escolha do SGBD e justificativa

| Contexto | SGBD | Tipo | Justificativa | Prioridade no CAP |
|---|---|---|---|---|
| **Financeiro** | **PostgreSQL** | Relacional | Dinheiro exige **transações ACID**: um pagamento que debita o saldo e marca a fatura como paga é "tudo ou nada". Precisa de integridade referencial (PK/FK), `CHECK` (saldo nunca negativo), `NUMERIC` para valores monetários e relatórios com `SUM`/`GROUP BY`. O material da Semana 6 é claro: dados financeiros não devem ir para o MongoDB, porque ACID completo é essencial. | **CP**: consistência acima de tudo |
| **Estoque** | **MongoDB** | Documentos | Um celular tem uma dúzia de atributos técnicos (tela, bateria, câmera, RAM...), uma camiseta tem 3 (tamanho, cor, tecido) e uma capinha tem 2. No relacional isso exigiria tabelas extras de atributos e JOINs complexos. No modelo de documentos, cada produto guarda só as especificações que tem (**schema flexível**). O produto é a **unidade natural de acesso**: a tela do produto lê o documento inteiro de uma vez. | Consistência configurável |
| **Vendas** | **Redis** | Chave-valor (cache) | O carrinho muda a cada clique, é lido o tempo todo e é **temporário** (a maioria é abandonada). O Redis trabalha em memória, com leitura e escrita em microssegundos, e o **TTL** descarta sozinho as sessões abandonadas. O acesso é sempre por uma chave (`venda:carrinho:{sessao}`). | **AP**: disponibilidade e performance |

### Entidades principais de cada contexto

| Contexto | Entidade | Principais atributos | Onde fica |
|---|---|---|---|
| Vendas | **Sessao** | `cliente_id`, `nome`, `canal` | Hash `venda:sessao:{id}` |
| Vendas | **Carrinho** | `{sku → quantidade}` | Hash `venda:carrinho:{id}` |
| Estoque | **Produto** | `sku` (único), `nome`, `categoria`, `preco`, `quantidade`, `especificacoes{...}` | Coleção `produtos` |
| Financeiro | **Fatura** (transação) | `id` (PK), `numero` (UNIQUE), `cliente_id`, `pedido_id`, `valor`, `data_emissao`, `status` | Tabela `faturas` |
| Financeiro | **ContaCliente** | `cliente_id` (PK), `nome`, `saldo` (`CHECK saldo >= 0`) | Tabela `contas_cliente` |

---

## Parte 2: Modelagem e scripts

### Financeiro: `financeiro/01_faturas.sql` (consistência e transações)

- Banco `erp_financeiro` e tabela `faturas` com `PRIMARY KEY`, `UNIQUE`, `NOT NULL`, `CHECK (valor > 0)` e `CHECK` de status.
- Os 2 registros são inseridos **dentro de uma transação** (`BEGIN ... COMMIT`).
- Consulta do total faturado:

```sql
SELECT SUM(valor) AS total_faturado FROM faturas WHERE status <> 'CANCELADA';
-- total_faturado = 2308.80
```

### Estoque: `estoque/produtos.js` (flexibilidade de schema)

O mesmo campo `especificacoes` tem formatos completamente diferentes em cada documento:

```javascript
// Celular
especificacoes: { tela: "6.5 polegadas AMOLED", bateria: "5000mAh", camera_principal: "50MP",
                  memoria_ram: "8GB", armazenamento: "128GB", processador: "Octa-core 2.4GHz",
                  sistema: "Android 15", dual_chip: true, cores: ["Preto","Azul","Verde"] }
// Camiseta
especificacoes: { tamanho: ["P","M","G","GG"], cor: "Azul", tecido: "100% algodão" }
```

O script também cria um índice único em `sku`, consulta por atributos que só um tipo de produto possui e faz a baixa de estoque com `$inc`.

### Vendas: `vendas/carrinho.redis` (performance e TTL)

```
HSET venda:sessao:sess-8841 cliente_id 1 nome "Ana Silva" canal web   # armazena a sessão
HSET venda:carrinho:sess-8841 CEL-001 2                                 # armazena o carrinho
EXPIRE venda:carrinho:sess-8841 1800                                    # TTL de 30 min
HGETALL venda:carrinho:sess-8841                                        # recupera o carrinho
```

---

## Parte 3: Integração assíncrona

**Cenário:** a Ana finaliza a compra de 2 smartphones e 2 capinhas.

1. **Vendas (Redis)** lê o carrinho (`HGETALL`), gera o `pedido_id` e **publica um evento** `VendaFinalizada`. O evento vai para **uma fila por contexto interessado**, usando listas do Redis, que o material da Semana 6 indica para "cache, sessões, filas":
   - `LPUSH fila:estoque  {pedido_id, itens:[{sku, qtd}]}`
   - `LPUSH fila:financeiro {pedido_id, cliente_id, valor}`

   Em seguida, Vendas apaga o carrinho (`DEL`) e responde na hora ao cliente: "Pedido recebido!". Vendas **não espera** os outros contextos.
2. **Estoque (MongoDB):** um processo consumidor (*worker*) fica escutando `fila:estoque` (`BRPOP`). Para cada item recebido, faz a baixa:
   ```javascript
   db.produtos.updateOne({ sku: "CEL-001", quantidade: { $gte: 2 } }, { $inc: { quantidade: -2 } })
   ```
   O filtro `quantidade >= 2` impede estoque negativo.
3. **Financeiro (PostgreSQL):** outro *worker* escuta `fila:financeiro` e grava a fatura **dentro de uma transação**:
   ```sql
   BEGIN; INSERT INTO faturas (...) VALUES (...); COMMIT;
   ```
   O `pedido_id UNIQUE` impede que o mesmo evento, se chegar duas vezes, gere duas faturas.

**Por que assíncrono?** Cada contexto continua funcionando mesmo se outro estiver fora do ar. Se o Financeiro cair por alguns minutos, as mensagens esperam na fila e são processadas quando ele voltar. O preço disso é a **consistência eventual** (o "E" do BASE): por alguns instantes, a venda já existe e o estoque ainda não foi baixado. Isso é aceitável para Estoque e Vendas. No Financeiro, a gravação de cada fatura continua **ACID**.

**E se não houver estoque?** O worker de Estoque publica um evento de compensação (ex.: `EstoqueInsuficiente`). Vendas avisa o cliente e o Financeiro cancela a fatura (`status = 'CANCELADA'`).

> O script `vendas/carrinho.redis` demonstra o passo 1 (publicação nas filas) e o consumo com `RPOP`.

### Bônus: transação que falha com saldo insuficiente

`financeiro/02_bonus_transacao_saldo.sql`. A regra "saldo não pode ficar negativo" fica **no próprio banco** (`CHECK (saldo >= 0)`):

| Cenário | O que acontece | Resultado |
|---|---|---|
| 1. Ana (saldo 3000) paga 500 | `BEGIN` → débito → fatura PAGA → `COMMIT` | Saldo 2500, fatura PAGA |
| 2. Bruno (saldo 100) tenta pagar 409,80 | `BEGIN` → débito viola o `CHECK` → **erro** → o PostgreSQL recusa os próximos comandos → `ROLLBACK` | Saldo continua 100, fatura continua ABERTA |

Saída real do cenário 2:

```
ERROR:  new row for relation "contas_cliente" violates check constraint "contas_cliente_saldo_check"
DETAIL:  Failing row contains (2, Bruno Costa, -309.80).
ERROR:  current transaction is aborted, commands ignored until end of transaction block
```

Isso é a **Atomicidade** e a **Consistência** do ACID na prática: ou o débito e a baixa da fatura acontecem juntos, ou nenhum dos dois acontece.

---

## Parte 4: Reflexão

**O que é *Polyglot Persistence* e por que grandes sistemas (ERPs, e-commerces) não usam um único tipo de banco para tudo?**

**Persistência poliglota** é usar **vários tipos de banco de dados no mesmo sistema**, escolhendo para cada parte o SGBD que melhor atende ao seu padrão de acesso e à sua necessidade de consistência. É a frase-chave da Semana 6 aplicada à arquitetura: *"NoSQL não é melhor que SQL, é diferente. Use a ferramenta certa para o problema certo."*

Um ERP não tem um único tipo de dado:

- O **financeiro** precisa de consistência forte, transações ACID e integridade referencial. É o terreno do relacional.
- O **catálogo/estoque** tem atributos que variam de produto para produto. Forçar isso em tabelas gera dezenas de colunas vazias ou tabelas de atributos com JOINs complexos, enquanto o documento resolve isso de forma nativa.
- O **carrinho/sessão** é temporário, muda a todo instante e precisa de resposta em microssegundos. Gravar cada clique no banco transacional criaria um gargalo.
- **Recomendações** ("amigos de amigos") são problemas de relacionamento profundo, em que o grafo evita a cascata de JOINs.

Com um único banco para tudo, sempre alguma parte sai perdendo. Ou o relacional sofre com o schema rígido do catálogo e com a carga do carrinho, ou o NoSQL deixa o financeiro sem as garantias ACID de que ele precisa. Usar o banco certo para cada problema **evita gargalos de performance e simplifica a modelagem**, porque cada contexto é modelado do jeito natural para os seus dados.

O custo dessa escolha é mais complexidade de operação (vários bancos para manter, monitorar e fazer backup) e consistência eventual entre os contextos. Por isso a divisão precisa de **limites claros** (contextos delimitados) e de **integração por eventos**, como descrito na Parte 3.

## Referências

- Material complementar da disciplina: Semana 4 (transações, ACID, `NUMERIC` para dinheiro); Semana 5 (`GROUP BY`/`SUM`); Semana 6 (tipos de NoSQL, CAP, BASE vs ACID, quando usar e quando NÃO usar MongoDB).
- SADALAGE, P. J.; FOWLER, M. *NoSQL Essencial*. São Paulo: Alta Books, 2013.
