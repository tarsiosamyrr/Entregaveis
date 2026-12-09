---
title: "Loja Virtual: Documentação do Projeto"
subtitle: "Banco de Dados · API REST · Diagramas UML"
---

**Disciplinas:** Modelagem de Banco de Dados · Desenvolvimento de APIs e Backend
**Aluno(a):** _preencher_  ·  **Data:** dezembro de 2026

Este documento junta a documentação do **banco de dados** (entregáveis das Semanas 14 a 16 de Banco de Dados) com a **API REST** que usa esse banco (entregáveis das Semanas 5 a 8 de APIs). Ele traz as rotas da API e os diagramas de **casos de uso**, **classes** e **atividade**.

# 1. Visão geral

A **Loja Virtual** é uma loja online de eletrônicos e roupas. O escopo cobre **Vendas** (clientes, pedidos e itens) e **Estoque** (catálogo de produtos, categorias e quantidade disponível).

| Item | Escolha |
|---|---|
| Banco de dados | **PostgreSQL**, relacional, com transações ACID e chaves estrangeiras |
| Backend | **Java 17 + Spring Boot 3.3**, em camadas: Controller → Service → Repository → Entity |
| Persistência | Spring Data JPA / Hibernate |
| Segurança | Senhas com hash BCrypt, autenticação JWT e perfis COMUM/ADMIN (RBAC) |
| Documentação da API | Swagger UI (springdoc-openapi) em `/api-docs` |
| Deploy | Docker no Render (API + PostgreSQL gerenciado) |

**Por que PostgreSQL?** O centro do sistema são os relacionamentos entre clientes, pedidos e produtos. A operação principal, registrar uma venda e dar baixa no estoque, precisa ser **atômica**. Transações ACID, chaves estrangeiras e constraints `CHECK` garantem isso dentro do próprio banco (justificativa completa no entregável da Semana 14 de Banco de Dados).

# 2. Banco de dados

## 2.1 Modelo do projeto de Banco de Dados (Semanas 14–16)

O modelo lógico em 3FN definido nos entregáveis de Banco de Dados tem 5 tabelas: `cliente`, `categoria`, `produto`, `pedido` e a associativa `item_pedido`, com PK composta.

![Modelo lógico do projeto de Banco de Dados (Semana 15)](diagramas/modelo-logico-banco.png){width=100%}

## 2.2 Modelo físico usado pela API

A API usa o mesmo modelo, com os ajustes que a aplicação exige. As tabelas são geradas pelo Hibernate a partir das Entities.

![Diagrama entidade-relacionamento do banco da API](diagramas/er-api.png){width=52%}

| Projeto de BD | API | O que mudou e por quê |
|---|---|---|
| `cliente` | `usuarios` | Ganhou `senha` (hash BCrypt) e `perfil` (COMUM/ADMIN) para autenticação e RBAC. O nome no plural segue a convenção REST dos recursos (`/usuarios`) |
| `categoria` | `categorias` | Ganhou `slug` (ex.: `eletronicos`), usado no filtro `?categoria=` da URL |
| `produto` | `produtos` | Ganhou `ativo`, para "desativar" um produto que já tem vendas em vez de excluir |
| `pedido` | `pedidos` | Igual: FK para o usuário, data e status (`PENDENTE`, `PAGO`, `ENVIADO`, `ENTREGUE`, `CANCELADO`) |
| `item_pedido` (PK composta) | `itens_pedido` (id + `UNIQUE(pedido_id, produto_id)`) | No JPA é mais simples usar um id próprio. O `UNIQUE` mantém a mesma regra da PK composta: um produto aparece uma única vez por pedido |

Continua valendo:

- **3FN:** o total do pedido **não é armazenado**. É calculado (`quantidade × preco_unitario`) no momento da resposta.
- **Preço no item:** `preco_unitario` guarda o preço **na hora da venda**. Ele depende do par (pedido, produto), então não quebra a 3FN.
- **Tipos:** `NUMERIC(10,2)` para dinheiro (`BigDecimal` no Java) e `TIMESTAMP` para datas.
- **Integridade:** e-mail único; FKs entre as tabelas; produto com pedidos não pode ser excluído (409) e usuário com pedidos também não (409).

## 2.3 Transações e concorrência

A criação de um pedido (`POST /pedidos`) é **uma transação** (`@Transactional`), assim como o `BEGIN ... COMMIT / ROLLBACK` do script `05_transactions.sql` da Semana 16 de Banco de Dados:

1. cada produto é lido com **`SELECT ... FOR UPDATE`** (`@Lock(PESSIMISTIC_WRITE)`), e duas compras simultâneas não conseguem vender a mesma unidade;
2. o estoque de cada item é baixado;
3. se **qualquer** item falhar (estoque insuficiente, produto inativo ou inexistente), uma exceção é lançada e **todas** as baixas são desfeitas (rollback).

## 2.4 Variáveis de ambiente (nenhuma credencial no código)

| Variável | Uso |
|---|---|
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` | Conexão com o PostgreSQL |
| `JWT_SECRET` | Chave de assinatura dos tokens (≥ 32 caracteres) |
| `JWT_EXPIRATION_MINUTES` | Validade do token (padrão 60) |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Primeiro administrador, criado na inicialização |

Localmente, essas variáveis ficam no arquivo `.env` (que está no `.gitignore`). Na nuvem, ficam nas variáveis de ambiente do Render.

# 3. Rotas da API

URL local: `http://localhost:8080` · Documentação interativa: **`/api-docs`** (Swagger UI) · Contrato OpenAPI: `/v3/api-docs`.

## 3.1 Tabela de rotas

| Método | Rota | Descrição | Acesso | Sucesso | Erros planejados |
|---|---|---|---|---|---|
| GET | `/health` | Situação da API e do banco | Público | 200 | 503 |
| POST | `/register` | Cadastro (perfil sempre COMUM) | Público | 201 | 400, 409 |
| POST | `/login` | Autenticação, devolve o JWT | Público | 200 | 400, 401 |
| GET | `/perfil` | Dados do usuário do token | Logado | 200 | 401 |
| GET | `/produtos` | Lista paginada, com filtros e ordenação | Público | 200 | 400 |
| GET | `/produtos/{id}` | Detalhe do produto | Público | 200 | 404 |
| POST | `/produtos` | Cadastra produto | ADMIN | 201 | 400, 401, 403, 404 |
| PUT | `/produtos/{id}` | Atualiza produto | ADMIN | 200 | 400, 401, 403, 404 |
| DELETE | `/produtos/{id}` | Remove produto | ADMIN | 204 | 401, 403, 404, 409 |
| POST | `/pedidos` | Cria pedido do usuário logado e baixa o estoque | Logado | 201 | 400, 401, 404, 422 |
| GET | `/pedidos/{id}` | Detalhe do pedido | Dono ou ADMIN | 200 | 401, 403, 404 |
| GET | `/usuarios` | Lista paginada de usuários | ADMIN | 200 | 400, 401, 403 |
| GET | `/usuarios/{id}` | Detalhe do usuário | ADMIN | 200 | 401, 403, 404 |
| DELETE | `/usuarios/{id}` | Exclui usuário | ADMIN | 204 | 400, 401, 403, 404, 409 |

Rotas **logadas** exigem o header `Authorization: Bearer <token>`. As rotas **ADMIN** exigem, além disso, um token com `perfil = ADMIN`.

## 3.2 Corpos das requisições

| Rota | Corpo (JSON) | Validações |
|---|---|---|
| `POST /register` | `{ "nome", "email", "senha", "idade" }` | nome 3–100; e-mail válido e único; senha 8–72 com letra e número; idade 1–130 |
| `POST /login` | `{ "email", "senha" }` | obrigatórios |
| `POST`/`PUT /produtos` | `{ "nome", "descricao", "preco", "estoque", "categoriaId", "ativo" }` | preço ≥ 0 (2 casas); estoque ≥ 0; categoria existente |
| `POST /pedidos` | `{ "itens": [ { "produtoId", "quantidade" } ] }` | pelo menos 1 item; quantidade 1–1000; sem produto repetido |

## 3.3 Parâmetros de `GET /produtos`

| Parâmetro | Padrão | Descrição |
|---|---|---|
| `page` / `limit` | 1 / 10 | Página (começa em 1) e itens por página. **`limit` máximo: 100** |
| `sort` / `order` | `id` / `asc` | `sort` em `id`, `nome`, `preco`, `estoque`, `criadoEm`. `order` em `asc` ou `desc` |
| `categoria` | — | Slug: `eletronicos`, `informatica`, `audio`, `vestuario`, `acessorios` |
| `ativo` | — | `true` / `false` |
| `minPrice` / `maxPrice` | — | Intervalo de preço (inclusivo) |
| `search` | — | Busca parcial em nome e descrição |

Resposta: `{ "data": [...], "meta": { "totalItems", "itemsPerPage", "currentPage", "totalPages", "first", "prev", "next", "last" } }`. Os campos `first`, `prev`, `next` e `last` são links prontos (HATEOAS).

## 3.4 Padrão único de erro

```json
{
  "status": 422,
  "error": "INSUFFICIENT_STOCK",
  "message": "Estoque insuficiente para concluir o pedido.",
  "details": [ { "field": "itens[0].quantidade", "message": "Produto 'Carregador Turbo 25W': solicitado 50, disponível 3." } ],
  "timestamp": "2026-12-09T13:00:00Z",
  "path": "/pedidos"
}
```

| Status | Códigos de erro |
|---|---|
| 400 | `VALIDATION_ERROR`, `MALFORMED_JSON`, `INVALID_PARAMETER`, `INVALID_REQUEST`, `MISSING_PARAMETER` |
| 401 | `UNAUTHORIZED`, `TOKEN_INVALID`, `TOKEN_EXPIRED`, `INVALID_CREDENTIALS` |
| 403 | `FORBIDDEN` |
| 404 | `RESOURCE_NOT_FOUND`, `ROUTE_NOT_FOUND` |
| 405 / 415 | `METHOD_NOT_ALLOWED` / `UNSUPPORTED_MEDIA_TYPE` |
| 409 | `USER_ALREADY_EXISTS`, `PRODUCT_IN_USE`, `USER_HAS_ORDERS`, `DATA_CONFLICT` |
| 422 | `INSUFFICIENT_STOCK`, `PRODUCT_UNAVAILABLE` |
| 500 | `INTERNAL_ERROR` (mensagem genérica com código `ref`. O detalhe fica só no log do servidor) |

# 4. Diagrama de casos de uso

Três atores, em hierarquia: o **Usuário COMUM** pode fazer tudo o que o **Visitante** faz, e o **Administrador** pode fazer tudo o que o comum faz. Todos os casos de uso protegidos **incluem** a validação do token JWT, e "Fazer pedido" inclui a baixa de estoque em transação.

![Diagrama de casos de uso](diagramas/caso-de-uso.png){width=100%}

| Caso de uso | Ator | Rota |
|---|---|---|
| Cadastrar-se, Fazer login | Visitante | `POST /register`, `POST /login` |
| Consultar catálogo, Ver produto | Visitante | `GET /produtos`, `GET /produtos/{id}` |
| Ver meu perfil | Comum | `GET /perfil` |
| Fazer pedido, Consultar meu pedido | Comum | `POST /pedidos`, `GET /pedidos/{id}` |
| Gerenciar produtos | Admin | `POST`/`PUT`/`DELETE /produtos` |
| Listar/consultar/excluir usuários | Admin | `GET`/`DELETE /usuarios` |
| Consultar pedido de qualquer usuário | Admin | `GET /pedidos/{id}` |

# 5. Diagramas de classes

## 5.1 Modelo de domínio (Entities)

As classes de domínio viram tabelas pelo JPA. As multiplicidades correspondem às cardinalidades do MER: um usuário realiza 0..* pedidos, um pedido é composto por 1..* itens (composição: o item não existe sem o pedido), e cada item refere-se a exatamente 1 produto, que pertence a 1 categoria.

![Diagrama de classes de domínio](diagramas/classes-dominio.png){width=100%}

## 5.2 Camadas da aplicação (funcionalidade de pedidos)

Mostra a arquitetura em camadas na funcionalidade principal. O filtro JWT autentica a requisição. O Controller só recebe e devolve DTOs. O Service aplica as regras e é o único que conhece DTO e Entity. Os Repositories acessam o banco. As exceções de negócio herdam de `ApiException` e são traduzidas pelo `GlobalExceptionHandler` para o `ApiError`.

![Diagrama de classes das camadas](diagramas/classes-camadas.png){width=100%}

# 6. Diagramas de atividade

## 6.1 Realizar pedido (`POST /pedidos`)

Fluxo completo de uma compra: autenticação, validação, transação, verificação de estoque item a item e rollback em qualquer falha.

![Diagrama de atividade: realizar pedido](diagramas/atividade-pedido.png){width=78%}

## 6.2 Login (`POST /login`)

![Diagrama de atividade: login](diagramas/atividade-login.png){width=55%}

# 7. Rastreabilidade dos entregáveis

| Entregável | Onde aparece neste projeto |
|---|---|
| BD Semana 14: escopo e decisão tecnológica | Seção 1 (PostgreSQL) e entidades da seção 2 |
| BD Semana 15: MER, normalização, PK/FK | Seções 2.1 e 2.2 (modelo lógico e o físico derivado dele) |
| BD Semana 16: índices, usuários, transações | Seção 2.3 (transação e lock na compra) |
| API Semana 5: validação e exceções | Seções 3.2 e 3.4 |
| API Semana 6: paginação e filtros | Seção 3.3 |
| API Semana 7: JWT, RBAC e Swagger | Seção 3.1 (coluna Acesso) e casos de uso |
| API Semana 8: projeto final | Todas as rotas, publicadas em nuvem com Swagger |
