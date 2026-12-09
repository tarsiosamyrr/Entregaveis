\echo 'Estado inicial do estoque'
SELECT id, nome, estoque FROM produto WHERE id IN (2, 8) ORDER BY id;
SELECT COUNT(*) AS total_pedidos FROM pedido;

\echo 'Cenário 1: venda com estoque suficiente -> COMMIT'
BEGIN;

INSERT INTO pedido (cliente_id, status) VALUES (6, 'PAGO');

INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario)
SELECT currval('pedido_id_seq'), id, 2, preco FROM produto WHERE id = 2;

UPDATE produto SET estoque = estoque - 2 WHERE id = 2;

COMMIT;

SELECT id, nome, estoque FROM produto WHERE id = 2;  
SELECT COUNT(*) AS total_pedidos FROM pedido;         

\echo 'Cenário 2: estoque insuficiente -> erro + ROLLBACK'
BEGIN;

INSERT INTO pedido (cliente_id, status) VALUES (6, 'PAGO');

INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario)
SELECT currval('pedido_id_seq'), id, 10, preco FROM produto WHERE id = 8;

UPDATE produto SET estoque = estoque - 10 WHERE id = 8;   

SELECT 'este comando é recusado' AS teste;                 

ROLLBACK;

\echo 'Conferência: dados voltaram ao estado original (atomicidade)'
SELECT id, nome, estoque FROM produto WHERE id = 8;  
SELECT COUNT(*) AS total_pedidos FROM pedido;          

\echo 'Cenário 3: DELETE por engano desfeito com ROLLBACK'
BEGIN;
DELETE FROM item_pedido;                                  
SELECT COUNT(*) AS itens_dentro_da_transacao FROM item_pedido;  
ROLLBACK;
SELECT COUNT(*) AS itens_depois_do_rollback FROM item_pedido;  

\echo 'Cenário 4: SAVEPOINT (desfaz só o item com problema)'
BEGIN;
INSERT INTO pedido (cliente_id, status) VALUES (3, 'PAGO');

INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario)
SELECT currval('pedido_id_seq'), id, 1, preco FROM produto WHERE id = 7;
UPDATE produto SET estoque = estoque - 1 WHERE id = 7;

SAVEPOINT antes_do_carregador;

INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco_unitario)
SELECT currval('pedido_id_seq'), id, 5, preco FROM produto WHERE id = 8;
UPDATE produto SET estoque = estoque - 5 WHERE id = 8;    

ROLLBACK TO antes_do_carregador; 
COMMIT;                            

SELECT pe.id AS pedido, p.nome, ip.quantidade
FROM pedido pe
JOIN item_pedido ip ON ip.pedido_id = pe.id
JOIN produto p      ON p.id = ip.produto_id
WHERE pe.id = (SELECT MAX(id) FROM pedido);              
SELECT id, nome, estoque FROM produto WHERE id IN (7, 8) ORDER BY id;   