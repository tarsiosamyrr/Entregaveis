# Semana 6: APIs REST com Paginação, Filtros e Metadados

**Disciplina:** Desenvolvimento de APIs e Backend
**Aluno(a):** _preencher_
**Stack:** Java 17 · Spring Boot 3.3 · Spring Data JPA (Specifications + Pageable) · PostgreSQL · Lombok

Evolução da API da Loja Virtual da Semana 5. A listagem de produtos agora tem **paginação, ordenação dinâmica, filtros, filtro de intervalo de preço e metadados com links de navegação (HATEOAS)**. A validação e o tratamento global de erros da Semana 5 continuam valendo.

## Como rodar

```bash
cp .env.example .env            # preencha a senha do banco
docker compose up -d            # (opcional) PostgreSQL local
mvn spring-boot:run
```

Na primeira execução o banco recebe **30 produtos em 5 categorias** (dois deles inativos), o suficiente para testar várias páginas. Todos os cenários estão em **`testes.http`**.

## O endpoint

```
GET /produtos?page=1&limit=10&sort=preco&order=desc&categoria=eletronicos&ativo=true&minPrice=100&maxPrice=500&search=fone
```

| Parâmetro | Padrão | Regra |
|---|---|---|
| `page` | 1 | Página atual, começando em 1. `page < 1` → 400 |
| `limit` | 10 | Itens por página. `limit < 1` → 400. **`limit > 100` é reduzido para 100** |
| `sort` | `id` | Só aceita `id`, `nome`, `preco`, `estoque`, `criadoEm`. Qualquer outro campo → 400 |
| `order` | `asc` | `asc` ou `desc`. Outro valor → 400 |
| `categoria` | — | Slug da categoria: `eletronicos`, `informatica`, `audio`, `vestuario`, `acessorios` |
| `ativo` | — | `true` / `false` (texto inválido → 400) |
| `minPrice` / `maxPrice` | — | Intervalo de preço, inclusivo. Negativo ou `min > max` → 400 |
| `search` | — | Busca parcial em nome e descrição, sem diferenciar maiúsculas |

Seguindo as convenções REST, o recurso está no **plural** (`/produtos`) e filtros e paginação vão na **query string**, nunca no body de um GET.

---

## Parte 1: Paginação básica

O controller recebe `page` e `limit` com `@RequestParam` (Semana 2) e o service monta um `PageRequest`:

```java
Pageable pageable = PageRequest.of(page - 1, limit, ordenacao);   // o Spring Data conta a partir de 0
return produtoRepository.findAll(spec, pageable).map(ProdutoService::toResponse);
```

O banco devolve **só a fatia pedida**. Com `show-sql` ligado, dá para ver o SQL que o Hibernate gera:

```sql
select ... from produtos p ... where ... order by p.preco desc, p.id asc offset ? rows fetch first ? rows only
select count(p.id) from produtos p ... where ...
```

A primeira consulta traz no máximo `limit` linhas (`LIMIT/OFFSET`). A segunda conta o total, que é usado nos metadados.

## Parte 2: Ordenação, filtros e metadados

**Ordenação dinâmica:** `?sort=preco&order=desc`. O nome do campo passa por uma **lista branca** (`Map` de campos permitidos). Assim, ninguém consegue ordenar por um campo interno ou forçar algo inesperado no `ORDER BY`. Sempre há um desempate por `id`, para que um produto nunca apareça em duas páginas.

**Filtros:** `?categoria=eletronicos&ativo=true`. Cada filtro é uma `Specification` (classe `ProdutoSpecifications`), um pedaço do `WHERE`. Só os filtros enviados são aplicados:

```java
Specification<Produto> spec = ProdutoSpecifications.todos();
if (categoria != null) spec = spec.and(ProdutoSpecifications.categoria(categoria));
if (ativo != null)     spec = spec.and(ProdutoSpecifications.ativo(ativo));
...
```

**Envelope padrão `data` + `meta`.** Exemplo de `GET /produtos?categoria=eletronicos&ativo=true&sort=preco&order=desc&limit=4`:

```json
{
  "data": [
    { "id": 6, "nome": "TV 50 4K", "preco": 2799.00, "estoque": 6, "ativo": true, "categoria": "Eletrônicos", "categoriaSlug": "eletronicos", "descricao": "..." },
    { "id": 2, "nome": "Smartphone Nova 256GB", "preco": 2299.00, ... },
    { "id": 1, "nome": "Smartphone Nova 128GB", "preco": 1899.00, ... },
    { "id": 4, "nome": "Tablet Pad 10", "preco": 1499.00, ... }
  ],
  "meta": {
    "totalItems": 6,
    "itemsPerPage": 4,
    "currentPage": 1,
    "totalPages": 2,
    "first": "/produtos?categoria=eletronicos&ativo=true&sort=preco&order=desc&page=1&limit=4",
    "prev": null,
    "next": "/produtos?categoria=eletronicos&ativo=true&sort=preco&order=desc&page=2&limit=4",
    "last": "/produtos?categoria=eletronicos&ativo=true&sort=preco&order=desc&page=2&limit=4"
  }
}
```

## Parte 3: Filtro de intervalo e HATEOAS

**Filtro de intervalo:** `?minPrice=100&maxPrice=500` vira `preco >= 100 AND preco <= 500`. Os dois parâmetros são independentes: dá para mandar só o mínimo ou só o máximo. Com `ativo=true`, retorna **9 produtos**, de *Power Bank (149,90)* a *SSD 1TB (459,90)*. Se o mínimo for maior que o máximo, a API responde 400:

```json
{
  "status": 400,
  "error": "INVALID_PARAMETER",
  "message": "Parâmetro de consulta inválido.",
  "details": [ { "field": "minPrice", "message": "O preço mínimo não pode ser maior que o máximo." } ],
  "timestamp": "...",
  "path": "/produtos"
}
```

**Bônus (HATEOAS):** o objeto `meta` traz `first`, `prev`, `next` e `last` prontos (classe `PaginacaoLinks`):

- os links **preservam todos os filtros e a ordenação** da requisição atual; só `page` e `limit` mudam;
- `prev` é `null` na primeira página e `next` é `null` na última;
- o `limit` dos links é o **efetivo**. Se o cliente pediu 9999999, os links já saem com `limit=100`.

O frontend só precisa fazer `fetch(meta.next)`, sem concatenar URL na mão.

### Proteções

| Ataque ou erro | Comportamento |
|---|---|
| `?limit=9999999` | Reduzido para 100 (`meta.itemsPerPage: 100`) |
| `?page=0`, `?limit=-5` | 400 `INVALID_PARAMETER` |
| `?sort=senha` | 400: o campo não está na lista branca |
| `?search=%` | Os caracteres `%` e `_` são escapados no `LIKE` (busca literal) |
| `?page=50` (além do fim) | 200 com `data: []` e `next: null`. Não é erro |

---

## Parte 4: Reflexão

**Por que uma API nunca deve retornar todos os registros de uma vez (`SELECT *` sem `LIMIT`)?**

Porque o custo cresce junto com a tabela, e uma tabela de produção sempre cresce:

- **Memória (OOM):** o servidor precisa carregar **todas** as linhas na memória, transformá-las em objetos Java e depois em JSON. Com 1 milhão de produtos são gigabytes. A aplicação estoura a memória (*OutOfMemoryError*) e cai para todos os usuários, não só para quem fez a consulta.
- **Banco sobrecarregado:** a consulta lê a tabela inteira, consome I/O e CPU e deixa as outras consultas lentas.
- **Rede travada:** um JSON de centenas de MB leva muito tempo para trafegar, consome a banda do servidor e o plano de dados do celular do usuário.
- **Frontend travado:** o navegador não consegue renderizar milhares de itens de uma vez.
- **Segurança:** uma rota sem limite é um convite a ataque de negação de serviço. Basta repetir a requisição algumas vezes. Por isso a API também limita o `limit` a 100.

Paginar faz o custo de cada requisição ser **constante** (no máximo 100 itens), não importa o tamanho do banco.

**Como um padrão consistente de metadados melhora a vida do desenvolvedor frontend?**

- **Componentes genéricos:** como toda listagem responde `{ data, meta }` com os mesmos nomes (`totalItems`, `currentPage`, `totalPages`...), o frontend escreve **um único componente** de paginação (ou uma tabela, ou um scroll infinito) e reutiliza em todas as telas.
- **Navegação sem lógica:** `meta.next` e `meta.prev` já vêm prontos. O botão "Próxima" fica desabilitado quando `next === null`, sem calcular páginas nem remontar filtros.
- **Informação para a interface:** `totalItems` permite mostrar "Mostrando 1–10 de 150" e `totalPages` desenha a numeração.
- **Previsibilidade:** nomes de parâmetros comuns no mercado (`page`, `limit`, `sort`, `order`, `search`) diminuem a curva de aprendizado de quem consome a API, e o contrato não muda de uma rota para outra.

## Referências

- Material complementar da disciplina: Semana 1 (REST, recursos no plural, verbos e status); Semana 2 (`@RequestParam` para filtrar, paginar e ordenar; Spring Data JPA); Semana 3 (DTOs de resposta); Semana 4 (JPA e `JpaRepository`).
