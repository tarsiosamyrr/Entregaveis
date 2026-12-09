# Semana 5: Construção de APIs Robustas (Validação, Exceções e Erros)

**Disciplina:** Desenvolvimento de APIs e Backend
**Aluno(a):** _preencher_
**Stack:** Java 17 · Spring Boot 3.3 · Spring Data JPA · Bean Validation · PostgreSQL · Lombok

API da **Loja Virtual** (o mesmo domínio do projeto de Banco de Dados), com validação de entrada, tratamento global de exceções, um padrão único de erro em JSON e exceções customizadas de regra de negócio.

## Como rodar

```bash
cp .env.example .env            # preencha a senha do banco
docker compose up -d            # (opcional) sobe um PostgreSQL local
mvn spring-boot:run
```

A API sobe em `http://localhost:8080`. Na primeira execução, o `DataSeeder` cria 5 categorias e 30 produtos de exemplo. As tabelas são criadas pelo Hibernate (`ddl-auto=update`).

Todos os cenários de teste estão em **`testes.http`**: abra no VS Code (extensão REST Client) ou no IntelliJ e clique em "Send Request". Os mesmos testes podem ser feitos no Postman ou no Insomnia.

## Estrutura (arquitetura em camadas)

```
src/main/java/com/curso/lojavirtual/
├── controller/   UsuarioController, ProdutoController, PedidoController, DiagnosticoController
├── service/      regras de negócio + conversão DTO ↔ Entity
├── repository/   Spring Data JPA
├── model/        Entities: Usuario, Categoria, Produto, Pedido, ItemPedido
├── dto/          Requests (com anotações de validação) e Responses (records)
├── exception/    ApiError, ApiException, exceções customizadas e GlobalExceptionHandler
└── config/       DataSeeder (dados de exemplo)
```

## Rotas

| Método | Rota | Descrição | Sucesso |
|---|---|---|---|
| POST | `/usuarios` | Cadastra um usuário | 201 |
| GET | `/usuarios/{id}` | Busca um usuário | 200 |
| POST | `/produtos` | Cadastra um produto | 201 |
| GET | `/produtos/{id}` | Busca um produto | 200 |
| PUT | `/produtos/{id}` | Atualiza um produto | 200 |
| DELETE | `/produtos/{id}` | Remove um produto | 204 |
| POST | `/pedidos` | Cria um pedido e dá baixa no estoque | 201 |
| GET | `/pedidos/{id}` | Busca um pedido | 200 |
| GET | `/diagnostico/erro-interno` | **Só para demonstração**: simula uma falha interna | 500 |

---

## Parte 1: Validação de dados de entrada

A validação usa **Bean Validation** (Jakarta Validation / Hibernate Validator), a "biblioteca de validação" do ecossistema Spring. Assim não é preciso escrever uma cadeia de `if/else`:

```java
public record UsuarioRequest(
    @NotBlank(message = "O nome é obrigatório.")
    @Size(min = 3, max = 100, message = "O nome deve ter entre 3 e 100 caracteres.")
    String nome,

    @NotBlank(message = "O e-mail é obrigatório.")
    @Email(regexp = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$", message = "O formato do e-mail está incorreto.")
    String email,

    @NotNull(message = "A idade é obrigatória.")
    @Positive(message = "A idade deve ser maior que 0.")
    Integer idade
) {}
```

No controller, a anotação **`@Valid`** valida o DTO **antes** de o método rodar:

```java
@PostMapping
public ResponseEntity<UsuarioResponse> criar(@Valid @RequestBody UsuarioRequest request) { ... }
```

**A requisição é barrada antes do banco.** Se a validação falha, o Spring lança `MethodArgumentNotValidException` e o método do controller nem é executado. O Service, o Repository e o PostgreSQL não são chamados.

Outras validações aplicadas: preço ≥ 0 com até 2 casas decimais, estoque ≥ 0, quantidade do item entre 1 e 1000, e pedido com pelo menos 1 item (com validação em cascata dos itens, `List<@Valid ItemPedidoRequest>`).

## Parte 2: Tratamento global e padronização

### Padrão único de erro (`ApiError`)

Toda resposta de erro da API, de qualquer rota e de qualquer tipo, tem o mesmo formato:

```json
{
  "status": 400,
  "error": "VALIDATION_ERROR",
  "message": "Os dados fornecidos são inválidos.",
  "details": [
    { "field": "email", "message": "O formato do e-mail está incorreto." },
    { "field": "idade", "message": "A idade deve ser maior que 0." }
  ],
  "timestamp": "2026-12-09T13:00:00Z",
  "path": "/usuarios"
}
```

| Campo | Para que serve |
|---|---|
| `status` | O mesmo código HTTP da resposta |
| `error` | Código **fixo**, em maiúsculas, que o frontend pode usar em um `switch` |
| `message` | Texto legível para o usuário |
| `details` | Lista de erros por campo (vazia quando não se aplica) |
| `timestamp` | Momento do erro (ISO-8601, UTC) |
| `path` | Rota que gerou o erro |

### Global Exception Handler (`@RestControllerAdvice`)

A classe `GlobalExceptionHandler` intercepta as exceções de **todos** os controllers e as traduz para o `ApiError`:

| Situação | Exceção capturada | Status | `error` |
|---|---|---|---|
| Campos inválidos | `MethodArgumentNotValidException` | 400 | `VALIDATION_ERROR` |
| Tipo errado em um campo (`"idade": "vinte"`) | `HttpMessageNotReadableException` (causa `InvalidFormatException`) | 400 | `VALIDATION_ERROR` |
| **JSON com erro de sintaxe** | `HttpMessageNotReadableException` | 400 | `MALFORMED_JSON` |
| Parâmetro de URL com tipo errado (`/produtos/abc`) | `MethodArgumentTypeMismatchException` | 400 | `INVALID_PARAMETER` |
| **Rota inexistente** | `NoResourceFoundException` | 404 | `ROUTE_NOT_FOUND` |
| Recurso inexistente (`/produtos/999`) | `RecursoNaoEncontradoException` | 404 | `RESOURCE_NOT_FOUND` |
| Método HTTP errado | `HttpRequestMethodNotSupportedException` | 405 | `METHOD_NOT_ALLOWED` |
| Content-Type diferente de JSON | `HttpMediaTypeNotSupportedException` | 415 | `UNSUPPORTED_MEDIA_TYPE` |
| Violação de constraint no banco | `DataIntegrityViolationException` | 409 | `DATA_CONFLICT` |
| **Qualquer erro inesperado** | `Exception` | 500 | `INTERNAL_ERROR` |

Nenhum desses erros derruba a aplicação: a exceção é capturada, vira uma resposta HTTP e o servidor continua atendendo as próximas requisições. Como defesa extra, o `application.properties` desliga stack trace e mensagens internas na página de erro padrão do Spring (`server.error.include-stacktrace=never`).

**Erro 500 sem expor o banco.** A rota de demonstração lança uma exceção com a mensagem *"Falha ao executar SELECT * FROM usuarios em db-prod-01:5432..."*. O cliente recebe apenas:

```json
{
  "status": 500,
  "error": "INTERNAL_ERROR",
  "message": "Erro interno no servidor. Tente novamente mais tarde. (ref: 3f9a1c2b)",
  "details": [],
  "timestamp": "...",
  "path": "/diagnostico/erro-interno"
}
```

## Parte 3: Exceções customizadas

Todas herdam de `ApiException`, que já carrega o **status HTTP** e o **código do erro**. Por isso, um único método do handler trata todas elas:

```java
@ExceptionHandler(ApiException.class)
public ResponseEntity<ApiError> handleApi(ApiException ex, HttpServletRequest req) {
    return build(ex.getStatus(), ex.getCode(), ex.getMessage(), ex.getDetails(), req);
}
```

| Exceção | Quando é lançada | Status | `error` |
|---|---|---|---|
| `UsuarioJaExisteException` | Cadastro com e-mail já usado (sem diferenciar maiúsculas) | **409 Conflict** | `USER_ALREADY_EXISTS` |
| `EstoqueInsuficienteException` | Pedido com quantidade maior que o estoque (o equivalente ao "saldo insuficiente" na loja) | **422 Unprocessable Entity** | `INSUFFICIENT_STOCK` |
| `ProdutoIndisponivelException` | Pedido de produto inativo | 422 | `PRODUCT_UNAVAILABLE` |
| `ProdutoEmUsoException` | Excluir um produto que já está em pedidos | 409 | `PRODUCT_IN_USE` |
| `RecursoNaoEncontradoException` | id inexistente | 404 | `RESOURCE_NOT_FOUND` |
| `RequisicaoInvalidaException` | Produto repetido no mesmo pedido | 400 | `INVALID_REQUEST` |

Exemplo de **422** (`POST /pedidos` pedindo 50 unidades de um produto com 3 em estoque):

```json
{
  "status": 422,
  "error": "INSUFFICIENT_STOCK",
  "message": "Estoque insuficiente para concluir o pedido.",
  "details": [ { "field": "itens[0].quantidade", "message": "Produto 'Carregador Turbo 25W': solicitado 50, disponível 3." } ],
  "timestamp": "...",
  "path": "/pedidos"
}
```

O método `PedidoService.criar` é `@Transactional`. Quando a exceção é lançada, **todas** as baixas de estoque já feitas no mesmo pedido são desfeitas (rollback), como nas transações ACID vistas em Banco de Dados. O produto também é lido com `SELECT ... FOR UPDATE` (`@Lock(PESSIMISTIC_WRITE)`), para impedir que duas compras simultâneas vendam a mesma unidade.

**Por que 422 e não 400?** O JSON está correto e bem formado (não é erro de validação). O que impede a operação é a regra de negócio, por isso 422.

### Bônus: log interno de erros 500

Todo erro 500 é registrado com `log.error(...)` (SLF4J/Logback, o equivalente Java ao `console.error`/Winston). O registro inclui método, rota, mensagem, **stack trace completo** e um código de referência curto. Ele aparece no console e também é gravado em `logs/loja-virtual-api.log`:

```
ERROR c.c.l.exception.GlobalExceptionHandler : [ERRO 500] ref=3f9a1c2b GET /diagnostico/erro-interno -> Falha ao executar SELECT * FROM usuarios em db-prod-01:5432 (connection refused)
java.lang.IllegalStateException: Falha ao executar SELECT * FROM usuarios ...
    at com.curso.lojavirtual.controller.DiagnosticoController.simularErroInterno(DiagnosticoController.java:22)
    ...
```

O mesmo código `ref` aparece na resposta para o cliente. Se um usuário reclamar, a equipe de infraestrutura encontra o erro exato no log, sem que nenhum detalhe interno tenha sido exposto.

---

## Parte 4: Reflexão

**Por que expor o *stack trace* diretamente para o usuário final é uma falha de segurança gravíssima?**

O stack trace é um **mapa do servidor entregue ao atacante**. Ele revela:

- a **estrutura de pastas e pacotes** (`com.curso.lojavirtual.service.PedidoService`), mostrando como o sistema é organizado;
- as **bibliotecas e frameworks, com as versões** (Spring, Hibernate, driver do PostgreSQL, Jackson). O atacante procura vulnerabilidades conhecidas (CVEs) dessas versões exatas;
- **detalhes do banco**: nomes de tabelas e colunas, trechos de SQL, host e porta do banco (`db-prod-01:5432`), o que facilita ataques como SQL Injection;
- **a lógica interna**: quais validações existem e em que ordem, o que ajuda a montar entradas que contornam essas regras.

Além disso, uma mensagem técnica não ajuda em nada o usuário comum. Por isso a API devolve só uma mensagem genérica com um código de referência e guarda os detalhes **no log interno**, onde apenas a equipe tem acesso.

**Como um padrão consistente de mensagens de erro ajuda o frontend?**

Com um contrato previsível, o frontend trata as falhas **de forma automatizada, sem achismo**:

- Um **único interceptador** de respostas (no axios ou no fetch) serve para a API inteira: lê `status` e `error` e decide o que fazer. Por exemplo, `VALIDATION_ERROR` destaca os campos do formulário, `USER_ALREADY_EXISTS` mostra "e-mail já cadastrado" e `INTERNAL_ERROR` mostra "tente novamente".
- O array **`details` com `field`** permite colocar cada mensagem embaixo do campo certo do formulário, sem interpretar texto.
- O frontend não precisa adivinhar se o erro veio em `msg`, `erro` ou `mensagem`, nem tratar respostas 200 que são erros disfarçados. **Status HTTP corretos** (4xx/5xx) e um **formato fixo** permitem escrever, testar e reutilizar o tratamento de erros uma única vez.
- O código `ref` dos erros 500 ajuda no suporte: o usuário informa o código e o backend encontra o erro no log.

## Referências

- Material complementar da disciplina: Semana 1 (REST, status codes 2xx/4xx/5xx, arquitetura em camadas); Semana 2 (Spring Data JPA, PostgreSQL, injeção de dependência, `@RequestBody`/`@PathVariable`); Semana 3 (DTOs Request/Response, `ResponseEntity`, `Optional`); Semana 4 (JPA, DTO, Lombok, PUT/DELETE com validação de existência).
