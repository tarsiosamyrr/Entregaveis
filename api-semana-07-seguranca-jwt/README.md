# Semana 7: Segurança, Autenticação e Documentação de APIs

**Disciplina:** Desenvolvimento de APIs e Backend
**Aluno(a):** _preencher_
**Stack:** Java 17 · Spring Boot 3.3 · Spring Security · JWT (jjwt 0.12) · BCrypt · springdoc-openapi (Swagger UI) · PostgreSQL

Evolução da API da Loja Virtual (Semanas 5 e 6). Agora ela tem **cadastro com senha em hash BCrypt, login com JWT, middleware de autenticação, controle de acesso por perfil (RBAC) e documentação Swagger** com botão de autenticação Bearer.

## Como rodar

```bash
cp .env.example .env     # preencha DB_PASSWORD, JWT_SECRET (>= 32 caracteres), ADMIN_EMAIL e ADMIN_PASSWORD
docker compose up -d     # (opcional) PostgreSQL local
mvn spring-boot:run
```

- **Swagger UI:** http://localhost:8080/api-docs
- **OpenAPI (JSON):** http://localhost:8080/v3/api-docs
- **Testes prontos:** `testes.http` (VS Code + extensão REST Client)

Para gerar uma chave forte: `openssl rand -base64 48`. Se `JWT_SECRET` estiver vazia ou curta, a aplicação **não sobe** e explica o motivo. Assim, ninguém roda em produção com uma chave fraca por engano.

## Mapa de acesso das rotas

| Método | Rota | Acesso | Sucesso | Erros planejados |
|---|---|---|---|---|
| POST | `/register` | Público | 201 | 400, 409 |
| POST | `/login` | Público | 200 | 400, 401 |
| GET | `/perfil` | **Logado** | 200 | 401 |
| GET | `/produtos` (paginação/filtros) | Público | 200 | 400 |
| GET | `/produtos/{id}` | Público | 200 | 404 |
| POST / PUT / DELETE | `/produtos`, `/produtos/{id}` | **ADMIN** | 201 / 200 / 204 | 400, 401, **403**, 404, 409 |
| POST | `/pedidos` | **Logado** | 201 | 400, 401, 404, 422 |
| GET | `/pedidos/{id}` | **Logado** (dono ou admin) | 200 | 401, 403, 404 |
| GET | `/usuarios`, `/usuarios/{id}` | **ADMIN** | 200 | 401, **403**, 404 |
| DELETE | `/usuarios/{id}` | **ADMIN** | 204 | 401, **403**, 404, 409 |

---

## Parte 1: Usuários e senhas com hash

**Modelo `Usuario`** (tabela `usuarios`):

| Coluna | Tipo | Regra |
|---|---|---|
| `id` | BIGSERIAL | PK |
| `nome` | VARCHAR(100) | NOT NULL |
| `email` | VARCHAR(150) | NOT NULL, **UNIQUE** |
| `senha` | VARCHAR(100) | NOT NULL. Guarda **somente o hash BCrypt** |
| `perfil` | VARCHAR(10) | `COMUM` ou `ADMIN` (enum), padrão `COMUM` |
| `idade` | INTEGER | NOT NULL |
| `criado_em` | TIMESTAMP | NOT NULL |

**Rota pública `POST /register`.** A senha passa pelo BCrypt **antes** de ir para o banco:

```java
usuario.setSenha(passwordEncoder.encode(request.senha()));   // "SenhaForte123" -> "$2a$10$Xk3...(60 caracteres)"
usuario.setPerfil(Perfil.COMUM);                              // o perfil NUNCA vem do cliente
```

- O BCrypt gera um **salt aleatório** a cada hash. Duas pessoas com a mesma senha têm hashes diferentes.
- O custo 10 (2¹⁰ rodadas) deixa cada tentativa propositalmente lenta, o que inviabiliza ataques de força bruta em massa.
- **A senha nunca é retornada**: o `UsuarioResponse` não tem nenhum campo de senha, nem do hash.
- Tentar mandar `"perfil": "ADMIN"` no cadastro não funciona: o campo não existe no `RegisterRequest` e é ignorado. O primeiro admin é criado na inicialização a partir das variáveis `ADMIN_EMAIL` e `ADMIN_PASSWORD`.
- A validação da Semana 5 continua valendo: senha com 8 a 72 caracteres, contendo letra e número.

## Parte 2: Login e proteção com JWT

**`POST /login`** busca o usuário pelo e-mail e compara a senha com o hash usando `passwordEncoder.matches(senhaEnviada, hashDoBanco)`. Se o e-mail não existir **ou** a senha estiver errada, a resposta é a mesma, `401 INVALID_CREDENTIALS`, para não revelar quais e-mails estão cadastrados.

Resposta de sucesso:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIyIiwicGVyZmlsIjoiQ09NVU0iLCJlbWFpbCI6ImFuYUBlbWFpbC5jb20iLCJpYXQiOjE3NjUyODQ0MDAsImV4cCI6MTc2NTI4ODAwMH0.assinatura",
  "tipo": "Bearer",
  "expiraEmSegundos": 3600,
  "usuario": { "id": 2, "nome": "Ana Silva", "email": "ana@email.com", "idade": 25, "perfil": "COMUM", "criadoEm": "..." }
}
```

**Payload do token** (assinado com HMAC-SHA256 usando a `JWT_SECRET`):

```json
{ "sub": "2", "perfil": "COMUM", "email": "ana@email.com", "iat": 1765284400, "exp": 1765288000 }
```

O payload leva **o id do usuário (`sub`) e o perfil**, como pede o enunciado, e nenhum dado sensível. Um JWT é **assinado, não criptografado**: qualquer pessoa consegue ler o conteúdo, mas não consegue alterá-lo sem invalidar a assinatura.

**Middleware de autenticação (`JwtAuthenticationFilter`)** roda em toda requisição:

1. lê o header `Authorization: Bearer <token>`;
2. valida a **assinatura** e a **expiração** (`exp`);
3. se o token for válido, registra o usuário (id, e-mail e perfil) no `SecurityContext` e libera o acesso;
4. se o token for inválido ou estiver expirado, anota o motivo, e a rota protegida responde **401** no padrão de erro da Semana 5:

| Situação | Resposta |
|---|---|
| Sem header `Authorization` | 401 `UNAUTHORIZED` |
| Token adulterado ou malformado | 401 `TOKEN_INVALID` |
| Token expirado | 401 `TOKEN_EXPIRED` |

Rotas públicas (como `GET /produtos`) continuam funcionando mesmo com um token velho no header.

## Parte 3: RBAC e documentação

### Middleware de autorização (RBAC)

O **segundo middleware** é a camada de autorização do Spring Security (`authorizeHttpRequests` no `SecurityConfig`), que roda **depois** da autenticação e confere o perfil:

```java
.requestMatchers(HttpMethod.GET, "/produtos", "/produtos/**").permitAll()
.requestMatchers("/produtos", "/produtos/**").hasRole("ADMIN")
.requestMatchers("/usuarios", "/usuarios/**").hasRole("ADMIN")
.requestMatchers("/perfil", "/pedidos", "/pedidos/**").authenticated()
```

Um usuário **COMUM** que chama `DELETE /usuarios/1` recebe:

```json
{
  "status": 403,
  "error": "FORBIDDEN",
  "message": "Acesso negado: esta operação exige o perfil ADMIN.",
  "details": [],
  "timestamp": "...",
  "path": "/usuarios/1"
}
```

**401 vs 403:** 401 significa "não sei quem você é" (sem token ou token inválido). 403 significa "sei quem você é, mas você não pode fazer isso". Os dois erros acontecem nos filtros, antes dos controllers, por isso o `RestAuthenticationEntryPoint` (401) e o `RestAccessDeniedHandler` (403) escrevem a resposta no **mesmo formato `ApiError`** do resto da API.

Também há uma regra de acesso por **dono do recurso**: em `GET /pedidos/{id}`, um usuário comum só vê os próprios pedidos (senão recebe 403), e o admin vê todos.

### Documentação Swagger / OpenAPI

- Disponível em **`/api-docs`** (Swagger UI), gerada pelo **springdoc-openapi** a partir do código.
- Lista **todos os endpoints**, agrupados por tags (Autenticação, Perfil, Produtos, Pedidos, Usuários).
- Mostra os **parâmetros de entrada** (path, query e body, com as regras de validação) e os **schemas de resposta**, incluindo o `ApiError` em cada código de erro (400, 401, 403, 404, 409, 422).
- Tem o **botão "Authorize"** (esquema `bearerAuth`, HTTP Bearer/JWT):
  1. execute `POST /login` no próprio Swagger;
  2. copie o valor de `token`;
  3. clique em **Authorize**, cole o token e confirme;
  4. as rotas com cadeado passam a enviar `Authorization: Bearer <token>` automaticamente.

Com `persistAuthorization=true`, o token continua lá mesmo depois de recarregar a página.

### Segredos fora do código

- `JWT_SECRET`, a senha do banco e a do admin ficam no **`.env`**, que está no `.gitignore`.
- No repositório vai só o **`.env.example`**, com nomes de variáveis e valores de exemplo.
- O `application.properties` só referencia variáveis: `app.jwt.secret=${JWT_SECRET:}`.

---

## Parte 4: Reflexão

**Por que armazenar senhas em texto plano (ou com criptografia reversível) é uma das maiores falhas de segurança de um sistema?**

Porque um vazamento do banco (SQL Injection, backup exposto, funcionário mal-intencionado) entregaria **todas as senhas prontas para uso**. Como as pessoas reutilizam senhas, o estrago vai além do nosso sistema: e-mail, banco e redes sociais dos usuários ficam expostos.

A **criptografia reversível** não resolve, porque quem descriptografa precisa de uma chave, e essa chave fica no mesmo servidor. Quem invade o servidor leva o banco **e** a chave.

O **hash** é de mão única: não existe função para "voltar" do hash para a senha. No login não descriptografamos nada. Aplicamos o BCrypt na senha digitada e comparamos os resultados. Mesmo que o banco vaze, o atacante só tem hashes. Com **salt** (que impede tabelas pré-calculadas e faz senhas iguais gerarem hashes diferentes) e **custo alto** (cada tentativa é lenta), descobrir as senhas por força bruta fica inviável na prática.

**Por que a documentação via Swagger/OpenAPI não é só uma "formalidade"?**

- **É o contrato da API:** o arquivo OpenAPI descreve exatamente cada rota, parâmetro, schema e código de status. Frontend, mobile e outras equipes integram com base nele, sem adivinhar nomes de campos nem formatos de erro. Isso **evita erros de integração**.
- **Sempre atualizada:** é gerada a partir do próprio código, então não fica desatualizada como um documento escrito à parte.
- **Testes rápidos:** com o botão Authorize, qualquer pessoa (inclusive o professor) testa login, rotas protegidas, 401 e 403 direto no navegador, sem configurar o Postman.
- **Ferramenta de segurança:** deixa explícito **quais rotas são públicas e quais exigem token ou perfil** (os cadeados). Uma rota sensível sem proteção fica visível na revisão, e as respostas 401/403 documentadas mostram como a API deve se comportar.
- **Agilidade:** um desenvolvedor novo entende a API em minutos, e dá para gerar clientes automaticamente a partir do OpenAPI.

> Em produção, o JWT **só deve trafegar via HTTPS**. Sem criptografia na rede, o token pode ser interceptado (*man-in-the-middle*) e usado por outra pessoa até expirar. Em `localhost`, HTTP é aceitável.

## Referências

- Material complementar da disciplina: Semana 1 (ecossistema Spring: Spring Security; status codes); Semana 2 (camadas, injeção de dependência, Spring Data JPA, `application.properties`, "nunca deixe senhas reais em repositório público"); Semana 3 (DTOs: controle exato do que sai da API); Semana 4 (JPA e Lombok).
