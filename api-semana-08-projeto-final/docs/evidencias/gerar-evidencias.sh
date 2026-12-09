#!/usr/bin/env bash
set -u
BASE_URL="${BASE_URL:-http://localhost:8080}"
ADMIN_EMAIL="${ADMIN_EMAIL:-admin@lojavirtual.com}"
ADMIN_PASSWORD="${ADMIN_PASSWORD:-}"
OUT="$(cd "$(dirname "$0")" && pwd)/saida"
mkdir -p "$OUT"
EMAIL="evidencia.$(date +%s)@teste.com"
SENHA="SenhaForte123"

formatar() { if command -v jq >/dev/null 2>&1; then jq . 2>/dev/null || cat; else cat; fi; }

chamar() {
  local arq="$1" desc="$2" metodo="$3" rota="$4" token="${5:-}" corpo="${6:-}"
  local args=(-s -o /tmp/resp.json -w "%{http_code}" -X "$metodo" "$BASE_URL$rota")
  [ -n "$token" ] && args+=(-H "Authorization: Bearer $token")
  [ -n "$corpo" ] && args+=(-H "Content-Type: application/json" -d "$corpo")
  local status; status=$(curl "${args[@]}")
  {
    echo "### $desc"
    echo "$metodo $BASE_URL$rota"
    [ -n "$token" ] && echo "Authorization: Bearer ${token:0:25}..."
    [ -n "$corpo" ] && echo && echo "$corpo"
    echo
    echo "HTTP $status"
    formatar < /tmp/resp.json
  } > "$OUT/$arq.txt"
  printf '%-45s HTTP %s\n' "$desc" "$status"
}

echo "Gerando evidências contra $BASE_URL ..."
chamar 00-health              "Health (aquecimento)"           GET  /health
chamar 01-register-201        "Cadastro"                       POST /register "" "{\"nome\":\"Aluno Evidencia\",\"email\":\"$EMAIL\",\"senha\":\"$SENHA\",\"idade\":22}"
TOKEN=$(curl -s -X POST "$BASE_URL/login" -H "Content-Type: application/json" -d "{\"email\":\"$EMAIL\",\"senha\":\"$SENHA\"}" | sed -n 's/.*"token":"\([^"]*\)".*/\1/p')
chamar 02-login-200           "Login (retorna token)"          POST /login "" "{\"email\":\"$EMAIL\",\"senha\":\"$SENHA\"}"
chamar 03-perfil-200          "Rota protegida com token"       GET  /perfil "$TOKEN"
chamar 04-produtos-200        "Paginação + filtros + HATEOAS"  GET  "/produtos?page=1&limit=3&sort=preco&order=desc&ativo=true"
chamar 05-sem-token-401       "Rota protegida sem token"       GET  /perfil
chamar 06-perfil-errado-403   "Usuário comum em rota admin"    DELETE /usuarios/1 "$TOKEN"
chamar 07-dados-invalidos-400 "Dados inválidos"                POST /register "" '{"nome":"","email":"invalido","senha":"123","idade":0}'
chamar 08-json-malformado-400 "JSON malformado"                POST /register "" '{ "nome": "x" "email": }'
chamar 09-nao-existe-404      "Produto inexistente"            GET  /produtos/999999
chamar 10-rota-404            "Rota inexistente"               GET  /rota-que-nao-existe
chamar 11-duplicado-409       "E-mail duplicado"               POST /register "" "{\"nome\":\"Repetido\",\"email\":\"$EMAIL\",\"senha\":\"$SENHA\",\"idade\":22}"
chamar 12-estoque-422         "Estoque insuficiente"           POST /pedidos "$TOKEN" '{"itens":[{"produtoId":26,"quantidade":999}]}'
if [ -n "$ADMIN_PASSWORD" ]; then
  ADMIN_TOKEN=$(curl -s -X POST "$BASE_URL/login" -H "Content-Type: application/json" -d "{\"email\":\"$ADMIN_EMAIL\",\"senha\":\"$ADMIN_PASSWORD\"}" | sed -n 's/.*"token":"\([^"]*\)".*/\1/p')
  chamar 13-admin-usuarios-200 "Admin lista usuários"         GET  "/usuarios?page=1&limit=5" "$ADMIN_TOKEN"
fi
echo "Arquivos salvos em: $OUT"
