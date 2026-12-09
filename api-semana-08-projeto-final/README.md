# Loja Virtual API: Projeto Final (Semana 8)

> 🌐 **API em produção:** https://loja-virtual-api.onrender.com  _(troque pela sua URL do Render)_
> 📘 **Swagger em produção:** https://loja-virtual-api.onrender.com/api-docs
> ❤️ **Health check:** https://loja-virtual-api.onrender.com/health

![Demonstração](docs/evidencias/demo.gif)
_(grave um GIF curto do login + rota protegida e salve em `docs/evidencias/demo.gif`)_

**Disciplina:** Desenvolvimento de APIs e Backend
**Aluno(a):** _preencher_

API REST de uma loja virtual que integra tudo o que foi desenvolvido no semestre: **CRUD**, **validação**, **tratamento global de exceções com erro padronizado**, **paginação, filtros e HATEOAS**, **autenticação JWT com senhas em BCrypt**, **RBAC** e **documentação Swagger**. O projeto tem **coleção de testes**, **evidências** e **deploy em nuvem**.

## Stack

| Camada | Tecnologia |
|---|---|
| Linguagem / framework | Java 17 · Spring Boot 3.3 (Web, Validation, Data JPA, Security) |
| Banco | PostgreSQL 16 (Hibernate / JPA) |
| Segurança | JWT (jjwt 0.12, HS256) · BCrypt · RBAC (COMUM/ADMIN) |
| Documentação | springdoc-openapi (Swagger UI em `/api-docs`) |
| Testes | Coleção Postman (21 requisições com asserts) · arquivos `.http` · script de evidências |
| Deploy | Docker multi-stage · Render (Blueprint `render.yaml`) · GitHub Actions (build) |

## Como rodar localmente

```bash
git clone <url-do-repositorio> && cd loja-virtual-api
cp .env.example .env          # preencha DB_PASSWORD, JWT_SECRET (>= 32 caracteres), ADMIN_EMAIL e ADMIN_PASSWORD
docker compose up -d          # PostgreSQL local
mvn spring-boot:run           # API em http://localhost:8080
```

Swagger: http://localhost:8080/api-docs. Na primeira execução são criados o administrador (do `.env`), 5 categorias e 30 produtos de exemplo.

## Estrutura

```
├── src/main/java/com/curso/lojavirtual/
│   ├── controller/   Auth, Perfil, Produto, Pedido, Usuario, Health + PaginacaoLinks
│   ├── service/      regras de negócio e conversão DTO ↔ Entity
│   ├── repository/   Spring Data JPA + Specifications (filtros)
│   ├── model/        Entities: Usuario, Categoria, Produto, Pedido, ItemPedido
│   ├── dto/          Requests validados e Responses (records)
│   ├── exception/    ApiError, exceções customizadas, GlobalExceptionHandler
│   ├── security/     JwtService, JwtAuthenticationFilter, handlers 401/403, SecurityConfig
│   └── config/       OpenApiConfig (Swagger), DataSeeder
├── docs/
│   ├── postman/            coleção + ambientes local e produção
│   ├── api-producao.http   bônus: testes apontando para o deploy
│   ├── evidencias/         prints/GIFs + script gerar-evidencias.sh
│   ├── documentacao/       PDF com banco, rotas e diagramas UML
│   ├── code-review.md      checklist de integração e de segredos
│   └── roteiro-apresentacao.md
├── Dockerfile · render.yaml · docker-compose.yml · .env.example
└── .github/workflows/build.yml
```

## Rotas

| Método | Rota | Acesso | Sucesso | Erros planejados |
|---|---|---|---|---|
| GET | `/health` | Público | 200 | 503 |
| POST | `/register` | Público | 201 | 400, 409 |
| POST | `/login` | Público | 200 | 400, 401 |
| GET | `/perfil` | Logado | 200 | 401 |
| GET | `/produtos?page&limit&sort&order&categoria&ativo&minPrice&maxPrice&search` | Público | 200 | 400 |
| GET | `/produtos/{id}` | Público | 200 | 404 |
| POST / PUT / DELETE | `/produtos`, `/produtos/{id}` | ADMIN | 201 / 200 / 204 | 400, 401, 403, 404, 409 |
| POST | `/pedidos` | Logado | 201 | 400, 401, 404, 422 |
| GET | `/pedidos/{id}` | Dono ou ADMIN | 200 | 401, 403, 404 |
| GET | `/usuarios`, `/usuarios/{id}` | ADMIN | 200 | 401, 403, 404 |
| DELETE | `/usuarios/{id}` | ADMIN | 204 | 401, 403, 404, 409 |

Detalhes de cada rota, o modelo do banco e os diagramas de casos de uso, classes e atividade estão em **[`docs/documentacao/Documentacao_Loja_Virtual.pdf`](docs/documentacao/Documentacao_Loja_Virtual.pdf)**.

---

## Parte 1: Revisão de código e segurança

Tudo das semanas anteriores está integrado nesta versão. O checklist completo está em [`docs/code-review.md`](docs/code-review.md).

| Funcionalidade | Semana | Implementação |
|---|---|---|
| CRUD básico | 3–4 | `ProdutoController` (POST 201, GET 200, PUT 200, DELETE 204) |
| Erros padronizados | 5 | `GlobalExceptionHandler` + `ApiError` + exceções customizadas (409, 422) |
| Paginação e filtros | 6 | `GET /produtos` com `data` + `meta` + links HATEOAS |
| Autenticação JWT e RBAC | 7 | `JwtAuthenticationFilter` + `SecurityConfig` + BCrypt |
| Swagger | 7 | `/api-docs` com botão Authorize |

**Nenhum segredo no repositório:**

- credenciais do banco, `JWT_SECRET` e a senha do admin vêm de **variáveis de ambiente**. O `application.properties` só tem `${...}`;
- localmente, ficam no `.env` (no `.gitignore`). O repositório tem só o `.env.example`;
- no Render, a `JWT_SECRET` é **gerada pela plataforma** (`generateValue: true`), as credenciais do banco são **injetadas** a partir do banco gerenciado e a senha do admin é digitada no painel (`sync: false`);
- se a `JWT_SECRET` estiver ausente ou fraca, a aplicação **não sobe**.

## Parte 2: Testes e evidências

### Coleção Postman ([`docs/postman/`](docs/postman))

Importe `loja-virtual-api.postman_collection.json` e um dos ambientes (`local` ou `producao`), preencha `adminPassword` e clique em **Run collection**. Cada requisição tem **testes automáticos** (status code + formato do JSON). Os tokens são salvos em variáveis e reaproveitados nas requisições seguintes.

| Pasta | Requisições | Status esperados |
|---|---|---|
| 1. Fluxos de sucesso | Health, **Cadastro**, **Login (salva o token)**, **Rota protegida `/perfil`**, Listagem paginada, Login admin, Admin cria produto, Pedido | 200, 201 |
| 2. Erros esperados | **Sem token**, token inválido, senha errada, **perfil errado**, comum criando produto, **dados inválidos**, JSON malformado, sort inválido, **produto inexistente**, rota inexistente, e-mail duplicado, estoque insuficiente | **401**, **403**, **400**, **404**, 409, 422 |
| 3. Limpeza | Desativa o produto criado no teste | 200 |

Os testes de erro também conferem que o corpo segue o padrão `ApiError` (`status`, `error`, `message`, `details`, `timestamp`).

### Evidências ([`docs/evidencias/`](docs/evidencias))

- Prints ou GIFs das requisições e respostas (lista sugerida no README da pasta).
- `gerar-evidencias.sh`: roda os fluxos com `curl` contra o deploy e salva cada requisição com o status e o JSON em `saida/*.txt`.

## Parte 3: Deploy e apresentação

### Deploy no Render (Blueprint)

1. Suba este repositório no GitHub.
2. No Render: **New → Blueprint** → selecione o repositório. O `render.yaml` cria:
   - o **PostgreSQL** gerenciado `loja-virtual-db` (plano free);
   - o **Web Service** `loja-virtual-api` (Docker, plano free, health check em `/health`), já com as variáveis do banco conectadas e a `JWT_SECRET` gerada.
3. Informe `ADMIN_EMAIL` e `ADMIN_PASSWORD` quando o Render pedir.
4. Aguarde o build do `Dockerfile` (multi-stage: Maven → JRE 17) e copie a URL pública para o topo deste README e para o ambiente `producao` do Postman.

**Swagger em produção:** `https://<sua-url>/api-docs`. A propriedade `server.forward-headers-strategy=framework` faz o Spring respeitar o HTTPS do proxy do Render. Assim, o "Try it out" do Swagger chama `https://` corretamente, sem erro de *mixed content*.

> ⚠️ O plano gratuito **hiberna** após ~15 min sem uso, e a primeira requisição pode levar cerca de 1 minuto. Antes da apresentação, chame `/health` para "aquecer" a API e o banco. O PostgreSQL gratuito do Render expira depois de um período (consulte o painel). Para uma demonstração duradoura, considere um banco externo e ajuste as variáveis `DB_*`.

### Bônus: `.http` apontando para a nuvem

[`docs/api-producao.http`](docs/api-producao.http) tem os principais fluxos com `@baseUrl` já apontando para o deploy (VS Code + REST Client). O ambiente `producao` da coleção Postman faz o mesmo.

### Apresentação

Roteiro de 10 minutos em [`docs/roteiro-apresentacao.md`](docs/roteiro-apresentacao.md): problema, arquitetura, banco, demonstração ao vivo no Swagger em produção, erros planejados (sem mostrar 500) e qualidade.

---

## Parte 4: Reflexão

**Qual a diferença entre "funciona na minha máquina" e "está pronto para produção"?**

A máquina do desenvolvedor é um **ambiente perfeito e controlado**: um usuário só (você), banco local sem latência, dados conhecidos, variáveis configuradas "na mão" e nenhum atacante. "Funciona na minha máquina" prova só que o caminho feliz roda **naquelas condições**.

A produção é o oposto:

- **Rede:** latência, timeouts, proxies e HTTPS. O banco gratuito pode estar dormindo. A URL do Swagger precisa respeitar o proxy.
- **Segurança:** a API está exposta à internet. Qualquer pessoa pode mandar JSON quebrado, `limit=9999999`, token falso ou tentar acessar rotas de admin. Segredos não podem estar no código.
- **Concorrência:** vários usuários ao mesmo tempo, inclusive comprando o último item do estoque juntos (por isso a transação com `SELECT ... FOR UPDATE`).
- **Ambiente reproduzível:** outra máquina, outro sistema operacional e outra versão de Java. O Docker e o build no GitHub Actions garantem que o que roda lá é exatamente o que foi testado.
- **Operação:** quando algo dá errado, não há debugger. É preciso **log**, **health check** e mensagens de erro que não vazem informação.

**Por que a tríade Documentação, Testes e Deploy separa um projeto de estudante de um projeto profissional?**

- **Documentação (Swagger):** é o **contrato** da API. Outras pessoas (frontend, outras equipes, o professor) conseguem usar o sistema sem ler o código nem perguntar para o autor. Sem isso, o projeto só existe na cabeça de quem o escreveu.
- **Testes (coleção/QA):** **provam** que o sistema se comporta como prometido, inclusive nos erros (400, 401, 403, 404, 409, 422 com o mesmo JSON). Mostram que a API é **resiliente e previsível**. Como a coleção é reproduzível, qualquer pessoa repete a verificação em segundos e percebe quando uma mudança quebra algo.
- **Deploy (nuvem):** coloca o sistema **nas condições reais**, acessível por uma URL pública. Só no deploy aparecem problemas de configuração, segredos, rede e memória, e só ali o software passa a gerar valor para alguém.

Um projeto de estudante "funciona". Um projeto profissional **comprova que funciona, explica como usar e está disponível para quem precisa**. Essa tríade fecha o ciclo de vida do software (SDLC).

## Referências

- Material complementar da disciplina: Semana 1 (REST, status codes, Maven, camadas, Postman/cURL); Semana 2 (PostgreSQL, JPA, injeção de dependência, "nunca deixe senhas reais em repositório público"); Semana 3 (DTOs e CRUD com `ResponseEntity`); Semana 4 (revisão JPA/DTO/Lombok, PUT e DELETE).
