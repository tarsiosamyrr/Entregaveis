# Evidências de funcionamento

Coloque nesta pasta os **prints ou GIFs** das requisições e respostas (status code + JSON). Sugestão de nomes, na ordem da apresentação:

| Arquivo | O que deve aparecer |
|---|---|
| `01-swagger-producao.png` | Swagger UI aberto na URL pública do Render |
| `02-register-201.png` | `POST /register` → **201**, resposta sem senha |
| `03-login-200.png` | `POST /login` → **200** com `token` |
| `04-authorize-swagger.png` | Botão **Authorize** com o token colado |
| `05-perfil-200.png` | `GET /perfil` com token → **200** |
| `06-sem-token-401.png` | `GET /perfil` sem token → **401** `UNAUTHORIZED` |
| `07-perfil-errado-403.png` | Usuário comum em `DELETE /usuarios/1` → **403** `FORBIDDEN` |
| `08-dados-invalidos-400.png` | `POST /register` inválido → **400** `VALIDATION_ERROR` com `details` |
| `09-nao-existe-404.png` | `GET /produtos/999999` → **404** `RESOURCE_NOT_FOUND` |
| `10-paginacao-200.png` | `GET /produtos?...` → **200** com `data` + `meta` e links |
| `11-postman-runner.png` | Postman **Collection Runner** com todos os testes passando |
| `demo.gif` | GIF curto do fluxo login → rota protegida (vai no topo do README) |

## Evidências em texto (automáticas)

O script `gerar-evidencias.sh` executa os fluxos principais com `curl` e salva requisição, status e JSON de cada um em `saida/*.txt`:

```bash
BASE_URL=https://SEU-APP.onrender.com ADMIN_PASSWORD='senha-do-admin' ./gerar-evidencias.sh
```

Saída esperada no terminal:

```
Health (aquecimento)                          HTTP 200
Cadastro                                      HTTP 201
Login (retorna token)                         HTTP 200
Rota protegida com token                      HTTP 200
Paginação + filtros + HATEOAS                 HTTP 200
Rota protegida sem token                      HTTP 401
Usuário comum em rota admin                   HTTP 403
Dados inválidos                               HTTP 400
JSON malformado                               HTTP 400
Produto inexistente                           HTTP 404
Rota inexistente                              HTTP 404
E-mail duplicado                              HTTP 409
Estoque insuficiente                          HTTP 422
Admin lista usuários                          HTTP 200
```

## Relatório do Postman pela linha de comando (opcional)

```bash
npx newman run ../postman/loja-virtual-api.postman_collection.json \
  -e ../postman/producao.postman_environment.json \
  --env-var adminPassword='senha-do-admin' \
  -r cli,htmlextra --reporter-htmlextra-export relatorio-testes.html
```
