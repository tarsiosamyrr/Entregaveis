# Roteiro do pitch: 10 minutos

**Antes de começar (5 minutos antes):** abra `https://SEU-APP.onrender.com/health` para **acordar** a API e o banco do plano gratuito. Deixe abertos: Swagger em produção, Postman com a coleção e o ambiente `producao`, e o README no GitHub.

| Tempo | Bloco | O que mostrar |
|---|---|---|
| 0:00–1:00 | **Problema e solução** | Loja virtual: catálogo, cadastro, login e compra com baixa de estoque. Mostrar o README com o link do deploy no topo |
| 1:00–2:30 | **Arquitetura** | Diagrama de camadas (Controller → Service → Repository → PostgreSQL), DTOs, filtro JWT e `GlobalExceptionHandler`. Stack: Spring Boot, JPA, Spring Security, Render + Docker |
| 2:30–3:30 | **Banco de dados** | Modelo lógico em 3FN (do projeto de BD) → tabelas da API. Transação e `SELECT ... FOR UPDATE` na compra |
| 3:30–6:30 | **Demonstração ao vivo no Swagger (produção)** | 1) `GET /produtos` com paginação, filtro e `meta.next`; 2) `POST /register` (201, sem senha); 3) `POST /login` → copiar token; 4) **Authorize**; 5) `GET /perfil` (200); 6) `POST /pedidos` (201) |
| 6:30–8:00 | **Erros planejados** | Sem token → **401**; usuário comum em `DELETE /usuarios/1` → **403**; cadastro inválido → **400** com `details`; `GET /produtos/999999` → **404**; pedido de 999 unidades → **422**. Mostrar que todos seguem o mesmo JSON |
| 8:00–9:00 | **Qualidade** | Postman Collection Runner com todos os testes verdes; selo de build do GitHub Actions; `.env` fora do Git |
| 9:00–10:00 | **Fechamento** | Diferença entre "funciona na minha máquina" e "pronto para produção" (a reflexão do README). Próximos passos: refresh token, testes automatizados JUnit, rate limiting |

**Dica:** não demonstre erro 500. Mostre só os erros planejados (400, 401, 403, 404, 409, 422). Eles provam que a API falha de forma elegante.
