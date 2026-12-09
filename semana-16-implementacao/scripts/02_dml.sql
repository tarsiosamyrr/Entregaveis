BEGIN;

INSERT INTO categoria (nome, descricao) VALUES
    ('Celulares',   'Smartphones e celulares'),
    ('Áudio',       'Fones e caixas de som'),
    ('Informática', 'Notebooks e periféricos'),
    ('Vestuário',   'Roupas masculinas e femininas'),
    ('Acessórios',  'Capinhas, carregadores e cabos');

INSERT INTO cliente (nome, cpf, email, telefone, data_cadastro) VALUES
    ('Ana Silva',      '11122233344', 'ana@email.com',      '81999990001', '2026-01-15'),
    ('Bruno Costa',    '22233344455', 'bruno@email.com',    '81999990002', '2026-02-03'),
    ('Carla Souza',    '33344455566', 'carla@email.com',    '81999990003', '2026-03-20'),
    ('Diego Martins',  '44455566677', 'diego@email.com',    NULL,          '2026-05-11'),
    ('Eva Rodrigues',  '55566677788', 'eva@email.com',      '81999990005', '2026-07-08'),
    ('Felipe Andrade', '66677788899', 'felipe@email.com',   '81999990006', '2026-09-30');

INSERT INTO produto (nome, descricao, preco, estoque, categoria_id) VALUES
    ('Smartphone Nova 128GB',   'Tela AMOLED 6.5, 8GB RAM',          1899.00, 25, 1),
    ('Fone Bluetooth',          'Cancelamento de ruído, 30h',          349.90, 40, 2),
    ('Notebook Ultra 14',       '8 núcleos, SSD 512GB',               4299.00,  5, 3),
    ('Mouse Sem Fio',           'Sensor óptico 1600 DPI',               89.90, 60, 3),
    ('Camiseta Básica Algodão', '100% algodão, várias cores',           59.90, 120, 4),
    ('Moletom Canguru',         'Flanelado com capuz',                 159.90, 30, 4),
    ('Capinha de Silicone',     'Compatível com Smartphone Nova',       39.90, 200, 5),
    ('Carregador Turbo 25W',    'USB-C',                                79.90,  3, 5);

INSERT INTO pedido (cliente_id, data_pedido, status) VALUES
    (1, '2026-10-02 10:15', 'ENTREGUE'),
    (2, '2026-10-18 14:40', 'ENTREGUE'),
    (1, '2026-11-05 09:05', 'ENVIADO'),
    (3, '2026-11-20 19:30', 'PAGO'),
    (5, '2026-11-28 11:00', 'PAGO'),
    (4, '2026-12-01 16:20', 'PENDENTE'),
    (2, '2026-12-03 08:45', 'CANCELADO');

INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario) VALUES
    (1, 1, 1, 1899.00),
    (1, 7, 2,   39.90),
    (2, 2, 1,  349.90),
    (3, 5, 3,   59.90),
    (3, 6, 1,  159.90),
    (4, 3, 1, 4299.00),
    (4, 4, 1,   89.90),
    (5, 2, 2,  349.90),
    (6, 8, 1,   79.90),
    (7, 1, 1, 1849.00);  

COMMIT;

SELECT 'categoria' AS tabela, COUNT(*) FROM categoria
UNION ALL SELECT 'cliente',     COUNT(*) FROM cliente
UNION ALL SELECT 'produto',     COUNT(*) FROM produto
UNION ALL SELECT 'pedido',      COUNT(*) FROM pedido
UNION ALL SELECT 'item_pedido', COUNT(*) FROM item_pedido;

SELECT pe.id, cl.nome AS cliente, pe.data_pedido::DATE AS data, pe.status,
       SUM(ip.quantidade * ip.preco_unitario) AS total
FROM pedido pe
JOIN cliente cl     ON cl.id = pe.cliente_id
JOIN item_pedido ip ON ip.pedido_id = pe.id
GROUP BY pe.id, cl.nome, pe.data_pedido, pe.status
ORDER BY pe.id;
