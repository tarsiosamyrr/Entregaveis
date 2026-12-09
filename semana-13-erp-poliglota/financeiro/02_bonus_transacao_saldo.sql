DROP TABLE IF EXISTS contas_cliente;

CREATE TABLE contas_cliente (
    cliente_id  INTEGER       PRIMARY KEY,
    nome        VARCHAR(100)  NOT NULL,
    saldo       NUMERIC(12,2) NOT NULL CHECK (saldo >= 0)
);

INSERT INTO contas_cliente (cliente_id, nome, saldo) VALUES
    (1, 'Ana Silva',   3000.00),
    (2, 'Bruno Costa',  100.00);

\echo '=== Estado inicial ==='
SELECT * FROM contas_cliente ORDER BY cliente_id;
SELECT id, numero, cliente_id, valor, status FROM faturas ORDER BY id;

\echo '=== Cenário 1: saldo suficiente -> COMMIT ==='
BEGIN;
INSERT INTO faturas (numero, cliente_id, pedido_id, valor, status)
VALUES ('FAT-2026-0003', 1, 5003, 500.00, 'ABERTA');

UPDATE contas_cliente SET saldo = saldo - 500.00 WHERE cliente_id = 1;
UPDATE faturas SET status = 'PAGA' WHERE numero = 'FAT-2026-0003';
COMMIT;

SELECT * FROM contas_cliente WHERE cliente_id = 1;  
SELECT numero, status FROM faturas WHERE numero = 'FAT-2026-0003'; 

\echo '=== Cenário 2: saldo insuficiente -> erro + ROLLBACK ==='
BEGIN;
UPDATE contas_cliente SET saldo = saldo - 409.80 WHERE cliente_id = 2;  
UPDATE faturas SET status = 'PAGA' WHERE numero = 'FAT-2026-0002';       
ROLLBACK;

\echo '=== Conferência: nada mudou para o Bruno (atomicidade) ==='
SELECT * FROM contas_cliente WHERE cliente_id = 2;                     
SELECT numero, status FROM faturas WHERE numero = 'FAT-2026-0002';  
