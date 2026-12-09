# Entregável Semana 14: Escopo Inicial e Decisão Tecnológica do Projeto

**Disciplina:** Modelagem de Banco de Dados
**Projeto:** Loja Virtual, sistema de Vendas e Estoque
**Decisão tecnológica:** PostgreSQL (relacional)

## Parte 1: Formação e definição do escopo

### Integrantes do grupo

| Nome | Matrícula | Papel no projeto |
|---|---|---|
| _Integrante 1_ | _000000_ | Modelagem e documentação |
| _Integrante 2_ | _000000_ | Scripts SQL (DDL/DML) |
| _Integrante 3_ | _000000_ | Consultas, testes e segurança |

> Preencher conforme o mínimo e o máximo de integrantes definidos pelo professor.

### Tema

**Loja Virtual:** sistema de banco de dados para uma loja online de pequeno porte que vende eletrônicos e roupas.

**Escopo:** para evitar o *scope creep*, esta primeira versão cobre apenas **Vendas** (clientes, pedidos e itens) e **Estoque** (produtos, categorias e quantidade disponível).

**Fora do escopo nesta etapa:** pagamento online, frete e entregas, cupons de desconto, avaliações de produtos e notas fiscais.

### Requisitos funcionais (o que o sistema deve fazer)

| ID | Requisito |
|---|---|
| RF01 | Cadastrar clientes com nome, CPF, e-mail e telefone, sem permitir CPF ou e-mail repetidos. |
| RF02 | Cadastrar categorias e produtos, informando nome, preço, quantidade em estoque e categoria. |
| RF03 | Registrar pedidos de um cliente com um ou mais produtos, guardando a quantidade e o preço de cada item no momento da compra. |
| RF04 | Dar baixa automática no estoque quando um pedido for confirmado, impedindo venda acima da quantidade disponível. |
| RF05 | Atualizar o status do pedido (pendente, pago, enviado, entregue, cancelado). |
| RF06 | Consultar o histórico de pedidos de um cliente e o valor total de cada pedido. |
| RF07 | Emitir relatório de vendas por período e por status. |

### Requisitos não funcionais

| ID | Requisito |
|---|---|
| RNF01 | **Consistência:** os dados de pedidos e estoque devem ser altamente consistentes. Uma venda e a baixa do estoque acontecem juntas ou não acontecem (transações ACID). |
| RNF02 | **Desempenho:** consultas de histórico do cliente e relatórios por período devem responder em menos de 1 segundo com até 100 mil pedidos (uso de índices). |
| RNF03 | **Segurança:** a aplicação não usa o superusuário. Cada perfil (administrador, analista) recebe só as permissões necessárias (princípio do menor privilégio). |
| RNF04 | **Disponibilidade dos dados:** backup diário automatizado com cópia fora do servidor (regra 3-2-1). |

---

## Parte 2: Entidades e decisão tecnológica

### Entidades principais

| Entidade | Descrição | Identificador | Principais atributos |
|---|---|---|---|
| **Cliente** | Pessoa que compra na loja | `id` (CPF e e-mail também são únicos) | nome, cpf, email, telefone, data_cadastro |
| **Categoria** | Agrupamento de produtos (Eletrônicos, Vestuário...) | `id` | nome |
| **Produto** | Item vendido pela loja | `id` | nome, descrição, preço, estoque |
| **Pedido** | Compra realizada por um cliente | `id` | data_pedido, status |
| **ItemPedido** | Cada produto dentro de um pedido (resolve o N:N) | (`pedido_id`, `produto_id`) | quantidade, preco_unitario |

### Como elas se relacionam

| Relacionamento | Cardinalidade | Leitura |
|---|---|---|
| Cliente **realiza** Pedido | 1 : N | Um cliente pode ter vários pedidos. Todo pedido pertence a um único cliente. |
| Pedido **contém** Produto | N : N → resolvido por **ItemPedido** | Um pedido tem vários produtos e um produto aparece em vários pedidos. |
| Categoria **agrupa** Produto | 1 : N | Uma categoria tem vários produtos. Cada produto pertence a uma categoria. |

### Decisão tecnológica: **PostgreSQL**

| Critério | PostgreSQL | MongoDB |
|---|---|---|
| Transação que envolve várias tabelas (venda + baixa de estoque) | ACID completo, nativo | Possível, porém não é o ponto forte |
| Relacionamentos (cliente ↔ pedido ↔ produto) | JOIN nativo, FK garante integridade | `$lookup`, menos eficiente; sem FK |
| Formato dos dados | Estrutura estável e conhecida | Ideal quando o formato varia muito |
| Relatórios (vendas por período) | SQL com `GROUP BY`, `SUM`, views | Menos natural |

**Justificativa:** escolhemos o **PostgreSQL** porque o centro do sistema são os **relacionamentos** entre clientes, pedidos e produtos, e porque a operação principal, registrar uma venda e dar baixa no estoque, precisa ser **atômica**. Se o pedido for gravado e a baixa falhar, o estoque fica errado e a loja pode vender um produto que não tem. As **transações ACID**, as **chaves estrangeiras** (que impedem um pedido de um cliente inexistente) e as **constraints `CHECK`** (preço e estoque nunca negativos) resolvem isso dentro do próprio banco. Além disso, os dados têm estrutura estável e os relatórios de vendas são naturais em SQL. O MongoDB seria a escolha certa se o foco fosse um catálogo com especificações técnicas muito diferentes entre os produtos. Isso fica como evolução futura: um modelo **híbrido**, com o catálogo detalhado em MongoDB.

---

## Parte 3: Tarefa de casa

### Diagrama Entidade-Relacionamento (DER)

![DER](docs/der.png)

*Fonte editável em `docs/der.dot` (Graphviz). Também disponível em `docs/der.pdf`.*

Versão em Mermaid, que o GitHub renderiza automaticamente:

```mermaid
erDiagram
    CLIENTE   ||--o{ PEDIDO      : realiza
    PEDIDO    ||--|{ ITEM_PEDIDO : possui
    PRODUTO   ||--o{ ITEM_PEDIDO : "aparece em"
    CATEGORIA ||--o{ PRODUTO     : agrupa

    CLIENTE {
        int id PK
        string nome
        string cpf UK
        string email UK
        string telefone
    }
    PEDIDO {
        int id PK
        int cliente_id FK
        timestamp data_pedido
        string status
    }
    ITEM_PEDIDO {
        int pedido_id PK, FK
        int produto_id PK, FK
        int quantidade
        decimal preco_unitario
    }
    PRODUTO {
        int id PK
        string nome
        decimal preco
        int estoque
        int categoria_id FK
    }
    CATEGORIA {
        int id PK
        string nome UK
    }
```

### Script inicial (`database/init.sql`)

Cria o banco `loja_virtual`, a tabela de apoio `categoria` e a **primeira tabela principal**, `produto`:

```bash
psql -U postgres -f database/init.sql
```

### Bônus: regra de negócio no banco

```sql
CONSTRAINT ck_produto_preco_nao_negativo   CHECK (preco >= 0),
CONSTRAINT ck_produto_estoque_nao_negativo CHECK (estoque >= 0)
```

O script termina tentando inserir um produto com preço `-10.00`. Resultado real no PostgreSQL 16:

```
ERROR:  new row for relation "produto" violates check constraint "ck_produto_preco_nao_negativo"
DETAIL:  Failing row contains (3, Produto com preço inválido, -10.00, 1, 1).
```

### Organização do repositório

```
semana-14-escopo-decisao/
├── README.md          # escopo, requisitos, entidades, decisão e reflexão
├── docs/              # DER (png, pdf e fonte .dot)
├── database/
│   └── init.sql       # criação do banco + tabela principal + CHECK
└── src/               # reservado para a aplicação (próximas etapas)
```

---

## Parte 4: Reflexão

**Por que a escolha do SGBD (relacional vs. NoSQL) deve ser feita com base nos requisitos de acesso aos dados, e não na preferência da equipe? Qual o impacto de uma escolha errada no início do projeto?**

O SGBD é a fundação do sistema. Ele define como os dados são guardados, como se relacionam e quais garantias existem. Cada tipo de banco foi feito para um padrão de acesso. O relacional é forte em **relacionamentos, integridade e transações**. O de documentos é forte em **schema flexível**, quando o documento é a unidade natural de acesso. Chave-valor serve a **cache e sessões**, e grafo a **conexões**. Como diz o material da Semana 6, *"NoSQL não é melhor que SQL, é diferente"*. Por isso a escolha tem que partir das perguntas certas: Os dados têm formato estável ou variável? As consultas cruzam muitas entidades? Há operações que precisam ser "tudo ou nada"? Qual o volume esperado? "A equipe gosta mais" ou "é mais moderno" não responde nenhuma delas.

O impacto de uma escolha errada aparece **lá na frente**, quando mudar fica muito caro:

- **Gargalos de performance:** um sistema cheio de relacionamentos em MongoDB vive de `$lookup` e de dados duplicados. Um catálogo muito variável no relacional vira dezenas de tabelas de atributos e JOINs pesados.
- **Dificuldade de modelagem e bugs de integridade:** sem FK e sem transação onde elas eram necessárias, a aplicação precisa "lembrar" de validar tudo, e surgem pedidos órfãos, estoque negativo e saldos inconsistentes.
- **Custos desnecessários de infraestrutura:** mais servidores e mais memória para compensar um modelo inadequado, ou a contratação de gente e ferramentas para remendar.
- **Retrabalho caro:** migrar de SGBD com o sistema em produção significa reescrever o modelo, os scripts, as consultas e parte da aplicação, além de migrar os dados com o sistema no ar. A Semana 1 já alertava: modelar mal gera "retrabalho caro depois do sistema pronto".

Decidir com base em requisitos é o que diferencia uma decisão de arquitetura de um achismo.

## Referências

- Material complementar da disciplina: Semana 1 (levantamento de requisitos, consequências de modelar mal); Semana 2 (MER, cardinalidade, notação Crow's Foot); Semana 4 (ACID, CHECK); Semana 6 (MongoDB vs PostgreSQL, quando NÃO usar MongoDB).
- HEUSER, C. A. *Projeto de banco de dados*. 6. ed. Porto Alegre: Bookman, 2009.
