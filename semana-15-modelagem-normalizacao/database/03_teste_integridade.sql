\echo '=== Teste 1: FK inexistente — produto em categoria 99 (não existe) ==='
INSERT INTO produto (nome, preco, estoque, categoria_id)
VALUES ('Produto Órfão', 10.00, 1, 99);

\echo '=== Teste 2: FK inexistente — pedido de um cliente 500 (não existe) ==='
INSERT INTO pedido (cliente_id, status) VALUES (500, 'PENDENTE');

\echo '=== Teste 3: PK duplicada — categoria com id 1 de novo ==='
INSERT INTO categoria (id, nome) VALUES (1, 'Categoria Repetida');

\echo '=== Teste 4: PK composta duplicada — mesmo produto 2x no mesmo pedido ==='
INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario)
VALUES (1, 1, 5, 1899.00);

\echo '=== Teste 5: UNIQUE — dois clientes com o mesmo e-mail ==='
INSERT INTO cliente (nome, cpf, email) VALUES ('Ana Clone', '99988877766', 'ana@email.com');

\echo '=== Teste 6: excluir categoria que ainda tem produtos (registro órfão) ==='
DELETE FROM categoria WHERE id = 1;

\echo '=== Conferência: nenhum registro inválido entrou no banco ==='
SELECT (SELECT COUNT(*) FROM categoria)   AS categorias,
       (SELECT COUNT(*) FROM produto)     AS produtos,
       (SELECT COUNT(*) FROM cliente)     AS clientes,
       (SELECT COUNT(*) FROM pedido)      AS pedidos,
       (SELECT COUNT(*) FROM item_pedido) AS itens;