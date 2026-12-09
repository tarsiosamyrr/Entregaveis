# Entregável Semanas 07 e 08: Modelagem NoSQL com MongoDB

**Disciplina:** Modelagem de Banco de Dados
**Tema escolhido:** catálogo de produtos de um e-commerce
**Aluno(a):** _preencher_

Este projeto modela um catálogo de e-commerce no MongoDB, um banco NoSQL **orientado a documentos** (JSON/BSON guardados em *collections*). Ele aplica arrays, subdocumentos, índices e consultas.

## Estrutura do repositório

```
semana-07-08-mongodb-catalogo/
├── README.md
└── scripts/
    ├── 01_parte1_insercao.js            # Parte 1: banco, coleção e insertMany
    ├── 02_parte2_indices_consultas.js   # Parte 2: índices e 3+ consultas
    └── 03_parte3_desafio_elemmatch.js   # Parte 3: $elemMatch + bônus explain()
```

## Como executar

Com o MongoDB rodando, execute os arquivos **na ordem**:

```bash
mongosh --file scripts/01_parte1_insercao.js
mongosh --file scripts/02_parte2_indices_consultas.js
mongosh --file scripts/03_parte3_desafio_elemmatch.js
```

Também dá para rodar dentro do `mongosh` com `load("scripts/01_parte1_insercao.js")`.

> No shell interativo, o banco é selecionado com `use ecommerce_db`. Dentro dos arquivos `.js` usei o equivalente `db = db.getSiblingDB("ecommerce_db")`, que funciona tanto com `--file` quanto com `load()`.

## Analogia SQL → MongoDB (Semana 6)

| SQL | MongoDB |
|---|---|
| Database | Database (`ecommerce_db`) |
| Tabela | Collection (`produtos`) |
| Linha | Document |
| Coluna | Field |
| JOIN | Embedding / `$lookup` |
| PK | `_id` (gerado automaticamente como `ObjectId`) |

## Parte 1: Manipulação e inserção de dados

- Banco `ecommerce_db` e coleção principal `produtos` (`db.createCollection("produtos")`).
- **5 documentos** inseridos com `insertMany()` (o mínimo pedido era 3).
- Todo documento possui:
  - **array** `tags` (ex.: `["eletrônicos", "áudio", "promoção"]`);
  - **subdocumento** `fabricante` (ex.: `{ nome: "SomMax", pais: "China" }`);
  - **array de subdocumentos** `variacoes` (ex.: `{ tamanho: "M", cor: "Azul", estoque: 8 }`), usado na Parte 3.
- O campo `especificacoes` muda de produto para produto. A camiseta tem `tecido` e `gola`, enquanto o smartphone tem `tela`, `bateria`, `camera` e `ram`. Esse é o **schema flexível** do modelo de documentos: no relacional seriam necessárias tabelas extras de atributos.

Exemplo de documento:

```javascript
{
  titulo: "Fone de Ouvido Bluetooth",
  preco: 349.90,
  tags: ["eletrônicos", "áudio", "promoção"],           // array
  fabricante: { nome: "SomMax", pais: "China" },         // subdocumento
  variacoes: [ { cor: "Preto", estoque: 30 },            // array de subdocumentos
               { cor: "Branco", estoque: 10 } ],
  especificacoes: { conexao: "Bluetooth 5.3", bateria: "30h", cancelamento_ruido: true }
}
```

## Parte 2: Índices e consultas

| Índice | Comando | Motivo |
|---|---|---|
| Simples | `db.produtos.createIndex({ preco: 1 })` | O preço é muito usado em filtros e ordenação ("menor preço"). |
| Texto | `db.produtos.createIndex({ titulo: "text", descricao: "text" })` | Busca textual. Só existe **um** índice de texto por coleção, então ele já combina título e descrição. |

| # | Tipo de consulta | Comando | Resultado esperado |
|---|---|---|---|
| 1 | Operadores de comparação | `find({ preco: { $gte: 100, $lte: 2000 } })` e `find({ preco: { $gt: 1000 } })` | Moletom, Fone e Smartphone / Smartphone e Notebook |
| 2 | Valor dentro de array | `find({ tags: "promoção" })` | Camiseta e Fone |
| 3 | Índice de texto | `find({ $text: { $search: "bluetooth" } })` | Fone de Ouvido Bluetooth |
| Extra | Subdocumento | `find({ "fabricante.pais": "Brasil" })` | Camiseta e Moletom |
| Extra | Regex sem diferenciar caixa | `find({ titulo: { $regex: "note", $options: "i" } })` | Notebook |

## Parte 3: Desafio com `$elemMatch`

```javascript
db.produtos.find({ variacoes: { $elemMatch: { tamanho: "M", cor: "Azul" } } })
```

O `$elemMatch` exige que **todas as condições estejam no mesmo elemento** do array. O script mostra a diferença na prática:

- `{ $elemMatch: { tamanho: "M", cor: "Azul", estoque: { $gt: 0 } } }` retorna **só a Camiseta**.
- `{ "variacoes.tamanho": "M", "variacoes.cor": "Azul", "variacoes.estoque": { $gt: 0 } }` retorna **também o Moletom**. Isso está errado: a variação M/Azul do moletom tem estoque 0, e o `estoque > 0` veio de outra variação.

### Bônus: `.explain("executionStats")`

```javascript
db.produtos.find({ preco: { $gt: 1000 } }).explain("executionStats")
```

| Métrica | Com índice `idx_preco` | Forçando `COLLSCAN` (`hint({ $natural: 1 })`) |
|---|---|---|
| Estágio do plano | `IXSCAN` (indexName: `idx_preco`) | `COLLSCAN` |
| `totalKeysExamined` | ≈ 2 (só as chaves no intervalo) | 0 |
| `totalDocsExamined` | 2 | 5 (coleção inteira) |
| `nReturned` | 2 | 2 |

`totalKeysExamined > 0` com estágio `IXSCAN` comprova que o banco usou o índice criado na Parte 2. Como na Semana 6, o `explain()` é o "EXPLAIN ANALYZE do MongoDB".

## Cuidados de modelagem adotados

- **Arrays limitados:** `tags` e `variacoes` têm poucos itens e não crescem sem limite. Uma lista de avaliações de um produto muito vendido cresceria para sempre. Ela iria para uma coleção separada (referencing), por causa do limite de **16 MB por documento**.
- **Um único índice de texto** por coleção, com os dois campos de busca juntos.
- **Case-sensitive:** filtros comuns diferenciam maiúsculas de minúsculas. Para busca parcial sem diferenciar caixa usei `$regex` com a opção `i`.

## Parte 4: Reflexão

**No MongoDB, qual é a principal diferença de arquitetura entre *Embedding* e *Referencing*? Em que cenário de um e-commerce cada um deve ser usado?**

A diferença está em **onde o dado relacionado mora**.

- **Embedding (incorporar):** o dado relacionado fica **dentro** do próprio documento, como subdocumento ou array. Uma única leitura traz tudo, sem precisar de JOIN ou `$lookup`. Na analogia da Semana 6, é como a **composição de objetos**. Em contrapartida, se o mesmo dado estiver copiado em vários documentos, a atualização precisa ser feita em todos eles. Além disso, o documento não pode passar de 16 MB.
- **Referencing (referenciar):** o documento guarda apenas o `_id` de um documento de **outra coleção**, como uma FK. O dado fica em um lugar só, sem duplicação. Para juntar as informações é preciso uma segunda consulta ou um `$lookup`, que é menos eficiente que o JOIN do relacional.

**Quando usar cada um (regra da Semana 6):**

| Cenário | Estratégia | Exemplo no e-commerce |
|---|---|---|
| 1:1, ou 1:N com poucos itens | Embedding | `fabricante`, `variacoes` e `especificacoes` dentro do produto |
| Dados **lidos juntos** e que **mudam pouco** | Embedding | Itens de um pedido (produto, quantidade e preço no momento da compra) dentro do pedido |
| 1:N com muitos itens (cresce sem limite) | Referencing | Avaliações de um produto popular em uma coleção `avaliacoes` com `produto_id` |
| N:N | Referencing | Produtos ↔ categorias, quando um produto pode estar em várias categorias e cada categoria tem milhares de produtos |
| Dados que **mudam com frequência** ou são **acessados separadamente** | Referencing | Dados do cliente (e-mail, endereço) em `clientes`, com o pedido guardando apenas `cliente_id` |

**Resumo:** o embedding é ideal para dados lidos juntos e que não mudam muito, porque é rápido e exige uma única leitura. O referencing evita duplicação em relacionamentos muitos-para-muitos e em dados que mudam com frequência. A regra de ouro do material: *use embedding quando o documento for a unidade natural de acesso*.

## Referências

- Material complementar da disciplina: Semana 6, Parte 14 (Introdução ao NoSQL e MongoDB: CRUD, operadores, índices, `explain()`, embedding vs referencing).
- SADALAGE, P. J.; FOWLER, M. *NoSQL Essencial*. São Paulo: Alta Books, 2013.
