# Entregável Semana 15: Modelagem Conceitual, Lógica e Normalização

**Disciplina:** Modelagem de Banco de Dados
**Entrega individual · Aluno(a):** _preencher_
**Projeto:** Loja Virtual, contextos de Vendas e Estoque (continuação do escopo da Semana 14)
**SGBD:** PostgreSQL

## Estrutura do repositório

```
semana-15-modelagem-normalizacao/
├── README.md
├── docs/
│   ├── mer_conceitual.png / .pdf      # MER (notação Peter Chen)
│   ├── modelo_logico.png  / .pdf      # Modelo lógico em 3FN (tabelas, PK, FK)
│   └── *.dot                          # fontes dos diagramas (Graphviz)
└── database/
    ├── 01_ddl.sql                     # CREATE DATABASE + CREATE TABLE com PK/FK
    ├── 02_dml_teste.sql               # INSERTs em tabelas relacionadas + JOINs
    └── 03_teste_integridade.sql       # bônus: erros de FK, PK e UNIQUE
```

## Como executar (PostgreSQL)

```bash
psql -U postgres -f database/01_ddl.sql
psql -U postgres -d loja_virtual -f database/02_dml_teste.sql
psql -U postgres -d loja_virtual -f database/03_teste_integridade.sql   # os ERROS são propositais
```

> Todos os scripts foram executados e testados no PostgreSQL 16.

---

## Parte 1: Modelagem conceitual (MER)

O modelo conceitual responde **"o quê"** o sistema guarda, sem tabelas nem tipos de dados. Entidades são retângulos, atributos são elipses (o sublinhado marca o identificador) e relacionamentos são losangos.

![MER conceitual](docs/mer_conceitual.png)

### Entidades e atributos

| Entidade | Tipo | Atributos (identificador sublinhado) |
|---|---|---|
| **Cliente** | Forte | <u>id</u>, nome, cpf, email, telefone, data_cadastro |
| **Pedido** | Forte | <u>id</u>, data_pedido, status, valor_total (**derivado**: calculado a partir dos itens) |
| **Produto** | Forte | <u>id</u>, nome, descricao, preco, estoque |
| **Categoria** | Forte | <u>id</u>, nome, descricao |

`cpf` e `email` são **chaves candidatas**: são únicos e poderiam ser a PK. Escolhi um `id` numérico como PK, e os dois viram `UNIQUE`.

### Relacionamentos e cardinalidade

| Relacionamento | Verbo | Cardinalidade | Participação |
|---|---|---|---|
| Cliente — Pedido | Cliente **realiza** Pedido | **1:N** | Pedido: total (todo pedido tem cliente). Cliente: parcial (pode não ter pedidos) |
| Pedido — Produto | Pedido **contém** Produto | **N:N** (atributos do relacionamento: quantidade, preco_unitario) | Pedido: total (ao menos 1 item, regra garantida pela aplicação no checkout). Produto: parcial (pode nunca ter sido vendido) |
| Produto — Categoria | Produto **pertence a** Categoria | **N:1** | Produto: total (`categoria_id NOT NULL`). Categoria: parcial (pode estar vazia) |

---

## Parte 2: Modelo lógico, normalização e chaves

O modelo lógico responde **"como"**: tabelas, tipos, PKs e FKs. As regras de mapeamento da Semana 3 foram aplicadas assim:

| Regra | Aplicação |
|---|---|
| Entidade forte → tabela | `cliente`, `pedido`, `produto`, `categoria` |
| 1:N → FK no lado N | `pedido.cliente_id` → `cliente.id`; `produto.categoria_id` → `categoria.id` |
| **N:N → tabela associativa** com PK composta pelas FKs | `item_pedido (pedido_id, produto_id)` |
| Atributo derivado → não é armazenado | `valor_total` é calculado com `SUM(quantidade * preco_unitario)` |

![Modelo lógico](docs/modelo_logico.png)

### Chaves de cada tabela

| Tabela | PK | FKs | Outras constraints |
|---|---|---|---|
| `categoria` | `id` | — | `nome` UNIQUE NOT NULL |
| `cliente` | `id` | — | `cpf` e `email` UNIQUE NOT NULL; `data_cadastro` DEFAULT |
| `produto` | `id` | `categoria_id` → `categoria(id)` | `CHECK (preco >= 0)`, `CHECK (estoque >= 0)` |
| `pedido` | `id` | `cliente_id` → `cliente(id)` | `CHECK status IN (...)`, `DEFAULT 'PENDENTE'` |
| `item_pedido` | **(`pedido_id`, `produto_id`)** composta | `pedido_id` → `pedido(id)` ON DELETE CASCADE; `produto_id` → `produto(id)` | `CHECK (quantidade > 0)` |

### Verificação das formas normais

| Forma normal | Regra | Como o modelo atende |
|---|---|---|
| **1FN** | Atributos atômicos, sem grupos repetitivos | Não existe coluna com lista (ex.: `produtos = 'fone, mouse'`). Cada item do pedido é **uma linha** em `item_pedido`. Cada cliente tem um único telefone principal; vários telefones exigiriam uma tabela própria (atributo multivalorado). |
| **2FN** | 1FN + sem dependência parcial da chave composta | A única chave composta é a de `item_pedido`. `quantidade` e `preco_unitario` dependem do **par** (pedido, produto). O nome e a descrição do produto, que dependeriam só de `produto_id`, ficaram na tabela `produto`. |
| **3FN** | 2FN + sem dependência transitiva | O nome e o e-mail do cliente não ficam em `pedido` (dependeriam de `cliente_id`, não da PK do pedido). O nome da categoria não fica em `produto`. O `valor_total` não é armazenado, porque dependeria de `quantidade` e `preco_unitario`. |

**E o `preco_unitario` em `item_pedido`?** Ele **não** é uma cópia redundante de `produto.preco`. É o preço **no momento da venda**: se o preço do produto mudar amanhã, os pedidos antigos continuam corretos. Esse valor depende do par (pedido, produto), então está na tabela certa.

### Script DDL

O arquivo `database/01_ddl.sql` cria todas as tabelas com `PRIMARY KEY`, `FOREIGN KEY`, `NOT NULL`, `UNIQUE`, `CHECK` e `DEFAULT`. Trecho da tabela associativa:

```sql
CREATE TABLE item_pedido (
    pedido_id       INTEGER        NOT NULL,
    produto_id      INTEGER        NOT NULL,
    quantidade      INTEGER        NOT NULL CHECK (quantidade > 0),
    preco_unitario  NUMERIC(10,2)  NOT NULL CHECK (preco_unitario >= 0),
    CONSTRAINT pk_item_pedido PRIMARY KEY (pedido_id, produto_id),
    CONSTRAINT fk_item_pedido  FOREIGN KEY (pedido_id)  REFERENCES pedido(id) ON DELETE CASCADE,
    CONSTRAINT fk_item_produto FOREIGN KEY (produto_id) REFERENCES produto(id)
);
```

---

## Parte 3: Execução, dados de teste e integridade

### Dados em tabelas relacionadas (`02_dml_teste.sql`)

Os INSERTs são feitos em `categoria` → `produto` e em `cliente` → `pedido` → `item_pedido`, sempre a tabela "pai" antes da "filha". Os JOINs só retornam dados porque as FKs batem:

```
 pedido |   cliente   |  status  |  total
--------+-------------+----------+---------
      1 | Ana Silva   | PAGO     | 2598.80
      2 | Bruno Costa | PENDENTE |  179.70
```

### Bônus: violações de integridade (`03_teste_integridade.sql`)

Saída real no PostgreSQL 16:

| Teste | Comando | Erro retornado |
|---|---|---|
| FK inexistente | produto com `categoria_id = 99` | `violates foreign key constraint "fk_produto_categoria"` / `Key (categoria_id)=(99) is not present in table "categoria"` |
| FK inexistente | pedido com `cliente_id = 500` | `violates foreign key constraint "fk_pedido_cliente"` |
| PK duplicada | categoria com `id = 1` de novo | `duplicate key value violates unique constraint "categoria_pkey"` |
| PK composta duplicada | mesmo produto 2x no mesmo pedido | `duplicate key value violates unique constraint "pk_item_pedido"` |
| UNIQUE | 2 clientes com `ana@email.com` | `duplicate key value violates unique constraint "cliente_email_key"` |
| Registro órfão | `DELETE` de categoria que tem produtos | `Key (id)=(1) is still referenced from table "produto"` |

No final do script, a contagem de linhas continua a mesma (**3 | 4 | 2 | 2 | 3**): nenhum dado inválido entrou no banco.

### Desafio de normalização: da tabela desnormalizada à 3FN

**Antes:** uma única planilha/tabela de vendas, como as que muitas lojas pequenas usam:

| num_pedido | data | cpf_cliente | nome_cliente | email_cliente | cod_produto | nome_produto | categoria | preco | qtd |
|---|---|---|---|---|---|---|---|---|---|
| 1 | 20/11 | 111... | Ana Silva | ana@email.com | 1 | Smartphone | Eletrônicos | 1899.00 | 1 |
| 1 | 20/11 | 111... | Ana Silva | ana@email.com | 2 | Fone Bluetooth | Eletrônicos | 349.90 | 2 |
| 2 | 22/11 | 222... | Bruno Costa | bruno@email.com | 3 | Camiseta | Vestuário | 59.90 | 3 |
| 3 | 25/11 | 111... | Ana Silva | **ana.silva@email.com** | 2 | Fone Bluetooth | Eletrônicos | 349.90 | 1 |

**Anomalias:**

- **Atualização:** o e-mail da Ana está repetido em várias linhas. Quando ela trocou de e-mail, só a última linha foi atualizada, e agora o banco tem **dois e-mails diferentes** para a mesma pessoa (inconsistência).
- **Inserção:** não dá para cadastrar um produto novo sem que ele tenha sido vendido, porque a linha exige `num_pedido`. Também não dá para cadastrar um cliente que ainda não comprou.
- **Exclusão:** se o pedido 2 for excluído, perdemos a única informação de que o Bruno existe e de que a camiseta custa 59,90.

**Normalizando (o mesmo passo a passo da Semana 3):**

1. **1FN:** os valores já são atômicos (uma linha por item vendido).
2. **2FN:** a chave da tabela é (`num_pedido`, `cod_produto`). `nome_produto`, `categoria` e `preco` dependem **só** de `cod_produto` (dependência parcial). Eles vão para **PRODUTO**, e sobra **ITEM_PEDIDO**(`num_pedido`, `cod_produto`, `qtd`, `preco_unitario`).
3. **3FN:** em PEDIDO(`num_pedido`, `data`, `cpf_cliente`, `nome_cliente`, `email_cliente`), o nome e o e-mail dependem de `cpf_cliente`, e não da PK (dependência transitiva). Eles vão para **CLIENTE**. Da mesma forma, o nome da categoria vira a tabela **CATEGORIA**, e PRODUTO guarda só `categoria_id`.

**Depois:** 5 tabelas (`cliente`, `categoria`, `produto`, `pedido`, `item_pedido`). O e-mail da Ana mora **em um único lugar**: atualizou uma vez, vale para todos os pedidos. Produtos e clientes podem ser cadastrados sem venda, e excluir um pedido não apaga o cliente nem o produto. É o princípio **DRY** aplicado ao banco: cada dado mora em um único lugar.

---

## Parte 4: Reflexão

**Por que a normalização (até a 3FN) é crucial para evitar anomalias de inserção, atualização e exclusão?**

A normalização elimina a **redundância**: cada fato é guardado uma única vez, na tabela da entidade a que ele pertence. Sem ela, o mesmo dado aparece em várias linhas e surgem as três anomalias mostradas acima:

- **Atualização:** é preciso alterar todas as cópias. Basta esquecer uma para o banco ficar **inconsistente**.
- **Inserção:** não é possível registrar um fato (um produto, um cliente) sem inventar dados de outro (um pedido).
- **Exclusão:** apagar um registro leva junto informações que deveriam continuar existindo.

A 1FN garante dados atômicos e consultáveis. A 2FN e a 3FN garantem que cada atributo dependa **da chave, da chave inteira e de nada além da chave**. O resultado ocupa menos espaço, mantém os dados consistentes e torna o modelo mais fácil de evoluir. Exceções existem, como guardar um total para performance, mas devem ser **decisões deliberadas**, e não descuido.

**Qual o papel da Chave Primária (PK) e da Chave Estrangeira (FK) na integridade dos dados?**

- A **PK** garante a **integridade de entidade**: cada registro é **único** e identificável (não pode ser `NULL` nem se repetir). O teste 3 mostrou o banco recusando uma categoria com `id` repetido. Sem PK, haveria duplicidade e ambiguidade: "qual das duas Anas fez o pedido?".
- A **FK** garante a **integridade referencial**: um registro só pode apontar para outro que **existe de verdade**. O banco recusa um pedido de um cliente inexistente (teste 2) e impede apagar uma categoria que ainda tem produtos (teste 6). Assim, os relacionamentos **nunca ficam órfãos**.

Juntas, PK e FK transformam as regras do MER em regras que o próprio SGBD fiscaliza. A integridade não depende de a aplicação "lembrar" de validar.

## Referências

- Material complementar da disciplina: Semana 2 (MER, Peter Chen vs Crow's Foot, chaves, cardinalidade, participação); Semana 3 (mapeamento MER → tabelas, 1FN/2FN/3FN, exemplo de normalização do pedido); Semana 4 (tipos `NUMERIC`/`TIMESTAMP`).
- HEUSER, C. A. *Projeto de banco de dados*. 6. ed. Porto Alegre: Bookman, 2009.
- ELMASRI, R.; NAVATHE, S. B. *Sistemas de banco de dados*. 7. ed. São Paulo: Pearson, 2019.
