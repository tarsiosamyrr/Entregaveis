# Entregável Semana 16: Implementação Física, Índices, Segurança e Transações

**Disciplina:** Modelagem de Banco de Dados
**Entrega individual · Aluno(a):** _preencher_
**Projeto:** Loja Virtual (Vendas e Estoque). Implementa o modelo lógico da Semana 15.
**SGBD:** PostgreSQL 16

## Estrutura do repositório

Os scripts estão numerados na ordem de execução:

```
semana-16-implementacao/
├── README.md
├── docs/
│   └── roteiro_pitch.md     # roteiro da apresentação individual (3 min)
└── scripts/
    ├── 01_ddl.sql           # banco + tabelas (PK, FK, NOT NULL, UNIQUE, CHECK, DEFAULT)
    ├── 02_dml.sql           # dados de teste (5+ registros por tabela principal)
    ├── 03_indices.sql       # 3 índices + EXPLAIN antes/depois + EXPLAIN ANALYZE
    ├── 04_security.sql      # roles, usuários Admin/Analista, GRANT, teste de permissão negada
    └── 05_transactions.sql  # venda com baixa de estoque: COMMIT, ROLLBACK e SAVEPOINT
```

## Como executar

```bash
psql -U postgres -f scripts/01_ddl.sql
psql -U postgres -d loja_virtual -f scripts/02_dml.sql
psql -U postgres -d loja_virtual -f scripts/03_indices.sql
psql -U postgres -d loja_virtual -f scripts/04_security.sql
psql -U postgres -d loja_virtual -f scripts/05_transactions.sql
```

> Todos os scripts foram executados em sequência no PostgreSQL 16. Os erros que aparecem em `04` (3) e `05` (3) são **propositais**: são as provas de permissão negada e de transação abortada. Não use `ON_ERROR_STOP` ao rodar esses dois arquivos.

---

## Parte 1: Manipulação e validação de dados

### DDL (`01_ddl.sql`)

| Tabela | PK | FK | NOT NULL / UNIQUE / CHECK |
|---|---|---|---|
| `categoria` | `id` SERIAL | — | `nome` NOT NULL UNIQUE |
| `cliente` | `id` SERIAL | — | `cpf` CHAR(11) e `email` NOT NULL UNIQUE; `data_cadastro` DEFAULT |
| `produto` | `id` SERIAL | `categoria_id` → `categoria` | `preco NUMERIC(10,2) CHECK >= 0`, `estoque CHECK >= 0` |
| `pedido` | `id` SERIAL | `cliente_id` → `cliente` | `status CHECK IN (...)` DEFAULT 'PENDENTE' |
| `item_pedido` | (`pedido_id`, `produto_id`) | → `pedido` (ON DELETE CASCADE), → `produto` | `quantidade CHECK > 0` |

As escolhas de tipo seguem a Semana 4: `NUMERIC` para dinheiro (nunca `REAL`), `CHAR(11)` para CPF (tamanho fixo), `TIMESTAMP` para a data do pedido e `TEXT` para descrições.

### DML (`02_dml.sql`)

Todos os INSERTs estão dentro de uma transação (`BEGIN ... COMMIT`):

| Tabela | Registros |
|---|---|
| categoria | 5 |
| cliente | 6 |
| produto | 8 |
| pedido | 7 (com status variados: entregue, enviado, pago, pendente, cancelado) |
| item_pedido | 10 |

---

## Parte 2: Otimização e segurança

### Índices (`03_indices.sql`)

| Índice | Tipo | Consulta que otimiza | Justificativa |
|---|---|---|---|
| `idx_pedido_cliente` on `pedido(cliente_id)` | Simples (B-tree) | "Meus pedidos" / histórico do cliente | `cliente_id` é FK, usado em WHERE e JOIN. O PostgreSQL **não** indexa FKs sozinho. |
| `idx_pedido_status_data` on `pedido(status, data_pedido)` | **Composto** | Relatório "pedidos PAGOS em novembro" | A ordem importa: primeiro a coluna de **igualdade** (`status`), depois a de **intervalo** (`data_pedido`). |
| `idx_item_pedido_produto` on `item_pedido(produto_id)` | Simples (FK) | "Em quais pedidos o produto X foi vendido?" | A PK composta começa por `pedido_id` e não atende buscas só por `produto_id`. |

> **E a busca por e-mail?** `cliente.email` é `UNIQUE`, e o PostgreSQL cria um índice automático para toda constraint UNIQUE (`cliente_email_key`). Criar outro índice nesse campo seria **redundante**.

**Prova com EXPLAIN (saída real):**

```
=== ANTES do índice 1 ===
 Seq Scan on pedido  (cost=10000000000.00..10000000021.00 rows=4 width=60)
   Filter: (cliente_id = 1)

=== DEPOIS do índice 1 ===
 Index Scan using idx_pedido_cliente on pedido  (cost=0.13..8.15 rows=1 width=60)
   Index Cond: (cliente_id = 1)

=== EXPLAIN ANALYZE do relatório (índice composto) ===
 Index Scan using idx_pedido_status_data on pedido (...) (actual time=0.032..0.033 rows=2 loops=1)
   Index Cond: (((status)::text = 'PAGO'::text) AND (data_pedido >= '2026-11-01' ...) AND (data_pedido < '2026-12-01' ...))
 Execution Time: 0.043 ms
```

**Por que `SET enable_seqscan = off`?** A Semana 4 explica que, em **tabelas pequenas, a varredura completa é mais rápida** do que o índice. Com apenas 7 pedidos de teste, o planejador escolheria `Seq Scan` mesmo com o índice criado. Desligar o Seq Scan *só nesta sessão* força o planejador a mostrar o índice funcionando. É por isso que o custo do "antes" aparece como 10000000000, uma penalidade artificial. Com o volume real de produção, o índice é escolhido sem essa configuração.

### Usuários e permissões (`04_security.sql`)

Seguindo a Semana 5, as permissões ficam em **roles de grupo**, e os **usuários** apenas entram no grupo:

| Usuário | Grupo | Permissões |
|---|---|---|
| `admin_loja` | `grupo_admin` | `SELECT, INSERT, UPDATE, DELETE` em todas as tabelas + `USAGE, SELECT` nas sequências (SERIAL) |
| `analista_loja` | `grupo_analista` | apenas `SELECT` |

Também foram configurados `GRANT CONNECT` no banco, `GRANT USAGE` no schema, `ALTER DEFAULT PRIVILEGES` (tabelas futuras recebem as mesmas regras) e `CONNECTION LIMIT` por usuário.

**Demonstração com `SET ROLE` (saída real):**

```
=== Analista: SELECT funciona ===
 current_user  | total_clientes
 analista_loja |              6

=== Analista: tentativa de DELETE (erro esperado: permission denied) ===
ERROR:  permission denied for table cliente

=== Analista: tentativa de UPDATE (erro esperado: permission denied) ===
ERROR:  permission denied for table produto

=== Admin: DROP TABLE não é permitido (não é dono da tabela) ===
ERROR:  must be owner of table item_pedido
```

Nem o Admin consegue apagar a estrutura do banco: ele manipula dados, mas não é dono das tabelas. As senhas do script são exemplos: em produção, devem ser trocadas e nunca deixadas no código.

---

## Parte 3: Testes de transações (`05_transactions.sql`)

Operação crítica: **venda com baixa de estoque**. Inserir o pedido, inserir o item e dar baixa no estoque precisam acontecer **juntos**.

| Cenário | O que faz | Resultado real |
|---|---|---|
| **1. Sucesso** | Felipe compra 2 Fones: `BEGIN` → pedido → item → `UPDATE estoque - 2` → `COMMIT` | Estoque do fone: 40 → **38**; pedidos: 7 → **8** |
| **2. Falha** | Felipe tenta comprar 10 Carregadores (estoque 3): o `UPDATE` viola `CHECK (estoque >= 0)` → transação abortada → `ROLLBACK` | Estoque continua **3**; pedidos continuam **8**. O pedido e o item inseridos *antes* do erro também foram desfeitos |
| **3. ROLLBACK manual** | `BEGIN` → `DELETE FROM item_pedido` (sem WHERE, "por engano") → `SELECT` mostra 0 → `ROLLBACK` | Itens voltam para **11** |
| **4. SAVEPOINT** | Pedido com capinha + carregador. O carregador estoura o estoque e `ROLLBACK TO savepoint` desfaz só ele → `COMMIT` | Pedido gravado só com a capinha; estoque da capinha 200 → **199**, carregador continua **3** |

Saída real do cenário 2:

```
ERROR:  new row for relation "produto" violates check constraint "produto_estoque_check"
DETAIL:  Failing row contains (8, Carregador Turbo 25W, USB-C, 79.90, -7, 5).
ERROR:  current transaction is aborted, commands ignored until end of transaction block
```

Esse é o **ACID** na prática: **Atomicidade** (tudo ou nada), **Consistência** (o estoque nunca fica negativo), **Isolamento** (outras sessões não enxergam a venda pela metade) e **Durabilidade** (o que recebeu `COMMIT` permanece).

> Observação: depois do cenário 2, o próximo pedido recebe o id 10, e não 9. As sequências (SERIAL) não voltam no ROLLBACK. Esse "buraco" na numeração é normal e não afeta a integridade.

*Bônus NoSQL (MongoDB):* não se aplica, porque a escolha do projeto foi PostgreSQL (Semana 14).

---

## Parte 4: Reflexão

**Qual é o impacto de criar índices em excesso?**

Um índice é uma estrutura **extra**, como o índice de um livro. Ele acelera a **leitura** (`WHERE`, `JOIN`, `ORDER BY`), mas tem custo:

- **Escrita mais lenta:** a cada `INSERT`, `UPDATE` ou `DELETE`, o PostgreSQL precisa atualizar **todos** os índices da tabela. Uma tabela de pedidos com dez índices faz dez trabalhos extras a cada venda.
- **Espaço em disco e memória:** cada índice ocupa espaço e disputa memória (cache) com os dados.
- **Índices inúteis ou redundantes:** índices em colunas de baixa seletividade (ex.: um `status` com poucos valores), em tabelas pequenas ou duplicados (`(a)` e `(a, b)`) só geram custo. O planejador nem os usa.
- **Mais manutenção:** mais estatísticas para atualizar (`ANALYZE`) e backups maiores.

Como diz o material: *índices são temperos, nem de menos (consultas lentas), nem demais (escritas lentas)*. Por isso cada índice deste projeto foi criado para uma **consulta frequente específica**, comprovado com `EXPLAIN`.

**Por que o princípio do menor privilégio é fundamental para a segurança?**

Cada usuário deve ter **somente as permissões necessárias** para o seu trabalho, e nada além disso. Assim:

- **Erros humanos têm alcance limitado:** se um analista ou estagiário rodar `DELETE FROM cliente` por engano, o banco recusa (`permission denied`), em vez de apagar a base inteira. Ninguém além do dono consegue dar `DROP TABLE`.
- **Ataques causam menos estrago:** se a senha de um usuário vazar ou a aplicação sofrer um ataque, o invasor herda apenas as permissões daquele usuário. Por isso a aplicação **nunca** deve conectar como `postgres`/root.
- **Auditoria e governança:** papéis claros (`grupo_admin`, `grupo_analista`) facilitam saber quem pode fazer o quê, revisar e revogar acessos, e atender à LGPD.

Segurança faz parte da modelagem física. Um banco rápido e íntegro, mas com todos os usuários como superusuário, está a um comando de um desastre.

## Referências

- Material complementar da disciplina: Semana 4 (tipos de dados, índices, EXPLAIN/EXPLAIN ANALYZE, ACID, BEGIN/COMMIT/ROLLBACK/SAVEPOINT, controle de acesso); Semana 5 (CREATE ROLE vs CREATE USER, roles como grupos, GRANT/REVOKE, DEFAULT PRIVILEGES); Semana 6 (revisão geral).
- SILBERSCHATZ, A.; KORTH, H. F.; SUDARSHAN, S. *Sistemas de banco de dados*. 6. ed. Porto Alegre: AMGH, 2012.
