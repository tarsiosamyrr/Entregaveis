DROP DATABASE IF EXISTS erp_financeiro;
CREATE DATABASE erp_financeiro;
\c erp_financeiro

CREATE TABLE faturas (
    id            SERIAL        PRIMARY KEY,
    numero        VARCHAR(20)   NOT NULL UNIQUE,
    cliente_id    INTEGER       NOT NULL,
    pedido_id     INTEGER       NOT NULL UNIQUE,         
    valor         NUMERIC(12,2) NOT NULL CHECK (valor > 0), 
    data_emissao  DATE          NOT NULL DEFAULT CURRENT_DATE,
    status        VARCHAR(10)   NOT NULL DEFAULT 'ABERTA'
                  CHECK (status IN ('ABERTA', 'PAGA', 'CANCELADA'))
);

BEGIN;
INSERT INTO faturas (numero, cliente_id, pedido_id, valor, data_emissao, status)
VALUES ('FAT-2026-0001', 1, 5001, 1899.00, '2026-11-20', 'PAGA'),
       ('FAT-2026-0002', 2, 5002,  409.80, '2026-11-22', 'ABERTA');
COMMIT;

SELECT * FROM faturas ORDER BY id;

SELECT SUM(valor) AS total_faturado
FROM faturas
WHERE status <> 'CANCELADA';

SELECT status, COUNT(*) AS qtd, SUM(valor) AS total
FROM faturas
GROUP BY status
ORDER BY status;
