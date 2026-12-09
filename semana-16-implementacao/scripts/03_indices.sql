
SET enable_seqscan = off;  
SET jit = off;             

DROP INDEX IF EXISTS idx_pedido_cliente;
DROP INDEX IF EXISTS idx_pedido_status_data;
DROP INDEX IF EXISTS idx_item_pedido_produto;

\echo 'ANTES do índice 1: histórico de pedidos do cliente 1'
EXPLAIN SELECT id, data_pedido, status FROM pedido WHERE cliente_id = 1;

CREATE INDEX idx_pedido_cliente ON pedido (cliente_id);

\echo 'DEPOIS do índice 1'
EXPLAIN SELECT id, data_pedido, status FROM pedido WHERE cliente_id = 1;

\echo 'ANTES do índice 2: relatório de pedidos PAGOS em novembro/2026'
EXPLAIN SELECT id, cliente_id, data_pedido FROM pedido
WHERE status = 'PAGO'
  AND data_pedido >= '2026-11-01' AND data_pedido < '2026-12-01';

CREATE INDEX idx_pedido_status_data ON pedido (status, data_pedido);

\echo 'DEPOIS do índice 2'
EXPLAIN SELECT id, cliente_id, data_pedido FROM pedido
WHERE status = 'PAGO'
  AND data_pedido >= '2026-11-01' AND data_pedido < '2026-12-01';

CREATE INDEX idx_item_pedido_produto ON item_pedido (produto_id);

\echo 'Índice 3 em uso: vendas do produto 2'
EXPLAIN SELECT pedido_id, quantidade FROM item_pedido WHERE produto_id = 2;

ANALYZE pedido;
ANALYZE item_pedido;

\echo 'EXPLAIN ANALYZE do relatório (índice composto)'
EXPLAIN ANALYZE SELECT id, cliente_id, data_pedido FROM pedido
WHERE status = 'PAGO'
  AND data_pedido >= '2026-11-01' AND data_pedido < '2026-12-01';

RESET enable_seqscan;
RESET jit;

\di
