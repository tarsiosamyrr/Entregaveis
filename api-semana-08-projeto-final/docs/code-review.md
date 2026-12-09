# Code Review: checklist de integração (Semana 8)

| # | Item verificado | Onde | OK |
|---|---|---|---|
| 1 | CRUD de produtos (POST, GET, PUT, DELETE) com status corretos (201, 200, 204) | `ProdutoController` | ☐ |
| 2 | DTOs separados das Entities. Nenhuma Entity é devolvida na API | `dto/`, `service/` | ☐ |
| 3 | Validação de entrada com Bean Validation e `@Valid` em todos os `@RequestBody` | `dto/*Request` | ☐ |
| 4 | Tratamento global: 400, 404 (recurso e rota), 405, 409, 422 e 500 no padrão `ApiError` | `GlobalExceptionHandler` | ☐ |
| 5 | Exceções customizadas com status HTTP corretos | `exception/` | ☐ |
| 6 | Erro 500 sem stack trace para o cliente e com log completo no servidor | `handleUnexpected` + `logging.file.name` | ☐ |
| 7 | Paginação (`page`, `limit` ≤ 100), ordenação com lista branca, filtros e intervalo de preço | `ProdutoService.listar` | ☐ |
| 8 | Metadados `data` + `meta` com links `first/prev/next/last` | `PaginacaoLinks` | ☐ |
| 9 | Senhas com hash BCrypt. Nenhuma resposta contém senha | `AuthService`, `UsuarioResponse` | ☐ |
| 10 | JWT com id e perfil no payload, expiração e validação de assinatura | `JwtService` | ☐ |
| 11 | 401 (sem token, token inválido ou expirado) e 403 (perfil errado) no padrão `ApiError` | `RestAuthenticationEntryPoint`, `RestAccessDeniedHandler` | ☐ |
| 12 | Cadastro público nunca cria ADMIN | `AuthService.registrar` | ☐ |
| 13 | Swagger em `/api-docs` com botão Authorize (Bearer) | `OpenApiConfig` | ☐ |
| 14 | Compra em transação com lock de estoque | `PedidoService.criar` | ☐ |

## Segredos fora do repositório

| Verificação | Como conferir | OK |
|---|---|---|
| `.env` não está versionado | `git ls-files \| grep -x .env` não retorna nada | ☐ |
| `.env` está no `.gitignore` | `cat .gitignore` | ☐ |
| Nenhuma senha, chave ou URL de banco no código | `git grep -nE "password=.+\|JWT_SECRET=.+\|jdbc:postgresql://[^$]"` mostra só `.env.example` e `application.properties` com `${...}` | ☐ |
| `application.properties` só usa variáveis (`${DB_PASSWORD:}`, `${JWT_SECRET:}`) | Leitura do arquivo | ☐ |
| No Render, `JWT_SECRET` é gerada pela plataforma e `ADMIN_PASSWORD` é informada no painel (`sync: false`) | `render.yaml` | ☐ |
| Histórico limpo (nenhum `.env` commitado no passado) | `git log --all --full-history -- .env` sem resultados | ☐ |

> Se algum segredo já foi commitado, apagar o arquivo não basta: ele continua no histórico. Troque a senha ou chave (gere uma nova `JWT_SECRET` e uma nova senha do banco) e só então limpe o histórico.
