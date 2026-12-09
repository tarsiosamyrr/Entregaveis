# Roteiro do Pitch: 3 minutos + 2 de perguntas

**Projeto:** Loja Virtual (Vendas e Estoque) em PostgreSQL

| Tempo | Bloco | O que falar / mostrar |
|---|---|---|
| 0:00–0:30 | **Problema** | "Uma loja online precisa vender sem nunca vender o que não tem em estoque, sem perder pedidos e sem deixar qualquer pessoa mexer nos dados." |
| 0:30–1:00 | **Modelo** | Mostrar o modelo lógico: 5 tabelas em 3FN (cliente, categoria, produto, pedido, item_pedido). O N:N entre pedido e produto vira `item_pedido` com PK composta. `NUMERIC` para dinheiro, `CHECK` para preço e estoque. |
| 1:00–1:40 | **Performance** | Rodar o `03_indices.sql`: o EXPLAIN muda de `Seq Scan` para `Index Scan`. Explicar o índice composto `(status, data_pedido)`: igualdade primeiro, intervalo depois. |
| 1:40–2:20 | **Segurança** | Rodar o `04_security.sql`: o analista faz SELECT, mas o DELETE recebe `permission denied`. Citar o princípio do menor privilégio e que a aplicação não usa o `postgres`. |
| 2:20–3:00 | **Transações** | Rodar o `05_transactions.sql`: a venda com estoque suficiente recebe COMMIT; a venda de 10 carregadores com 3 em estoque falha e o ROLLBACK desfaz tudo. Fechar com: "Tudo ou nada: o estoque nunca fica errado." |

## Perguntas prováveis e respostas curtas

- **Por que PostgreSQL e não MongoDB?** O centro do sistema são relacionamentos e uma transação que envolve várias tabelas (venda + estoque), e isso pede ACID e FK.
- **Por que não indexou o e-mail?** Ele já é UNIQUE, e o PostgreSQL cria o índice automaticamente. Outro índice seria redundante.
- **Por que guardar `preco_unitario` no item se o produto já tem preço?** É o preço no momento da venda. Depende do par (pedido, produto), então não quebra a 3FN.
- **Por que não guardar o total do pedido?** Ele é derivado (quantidade × preço), e armazená-lo criaria dependência transitiva e risco de inconsistência. O total é calculado com `SUM`.
- **O que acontece com o id do pedido que deu ROLLBACK?** A sequência não volta, então fica um "buraco" na numeração. É normal e não afeta a integridade.
- **Muitos índices não deixariam tudo mais rápido?** Não. Cada índice torna a escrita mais lenta e ocupa espaço. Só criei índices para consultas frequentes, comprovados com EXPLAIN.
