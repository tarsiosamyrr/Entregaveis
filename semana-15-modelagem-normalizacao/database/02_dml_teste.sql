INSERT INTO categoria (nome, descricao) VALUES
    ('Eletrônicos', 'Celulares, fones e acessórios'),
    ('Vestuário',   'Roupas masculinas e femininas'),
    ('Informática', 'Notebooks e periféricos');

INSERT INTO produto (nome, preco, estoque, categoria_id) VALUES
    ('Smartphone Nova 128GB',    1899.00, 25, 1),
    ('Fone Bluetooth',            349.90, 40, 1),
    ('Camiseta Básica Algodão',    59.90, 120, 2),
    ('Notebook Ultra 14',        4299.00, 5, 3);

INSERT INTO cliente (nome, cpf, email, telefone) VALUES
    ('Ana Silva',   '11122233344', 'ana@email.com',   '81999990001'),
    ('Bruno Costa', '22233344455', 'bruno@email.com', '81999990002');

INSERT INTO pedido (cliente_id, data_pedido, status) VALUES
    (1, '2026-11-20 10:30', 'PAGO'),
    (2, '2026-11-22 15:10', 'PENDENTE');

INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario) VALUES
    (1, 1, 1, 1899.00),
    (1, 2, 2,  349.90),
    (2, 3, 3,   59.90);

\echo '=== Produtos com o nome da categoria (produto.categoria_id -> categoria.id) ==='
SELECT p.id, p.nome AS produto, c.nome AS categoria, p.preco
FROM produto p
JOIN categoria c ON c.id = p.categoria_id
ORDER BY p.id;

\echo '=== Pedidos com cliente, itens e total CALCULADO (não armazenado - 3FN) ==='
SELECT pe.id AS pedido, cl.nome AS cliente, pe.status,
       SUM(ip.quantidade * ip.preco_unitario) AS total
FROM pedido pe
JOIN cliente cl     ON cl.id = pe.cliente_id
JOIN item_pedido ip ON ip.pedido_id = pe.id
GROUP BY pe.id, cl.nome, pe.status
ORDER BY pe.id;
