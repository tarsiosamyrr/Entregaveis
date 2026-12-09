DROP DATABASE IF EXISTS loja_virtual;
CREATE DATABASE loja_virtual;
\c loja_virtual

CREATE TABLE categoria (
    id    SERIAL       PRIMARY KEY,
    nome  VARCHAR(60)  NOT NULL UNIQUE
);

CREATE TABLE produto (
    id            SERIAL         PRIMARY KEY,
    nome          VARCHAR(120)   NOT NULL,
    preco         NUMERIC(10,2)  NOT NULL,
    estoque       INTEGER        NOT NULL DEFAULT 0,
    categoria_id  INTEGER        NOT NULL REFERENCES categoria(id),
    CONSTRAINT ck_produto_preco_nao_negativo   CHECK (preco >= 0),
    CONSTRAINT ck_produto_estoque_nao_negativo CHECK (estoque >= 0)
);

INSERT INTO categoria (nome) VALUES ('Eletrônicos'), ('Vestuário');
INSERT INTO produto (nome, preco, estoque, categoria_id) VALUES
    ('Smartphone Nova 128GB', 1899.00, 25, 1),
    ('Camiseta Básica Algodão', 59.90, 120, 2);

SELECT p.id, p.nome, p.preco, p.estoque, c.nome AS categoria
FROM produto p JOIN categoria c ON c.id = p.categoria_id;

\echo '=== Teste: inserir produto com preço negativo (erro esperado) ==='
INSERT INTO produto (nome, preco, estoque, categoria_id)
VALUES ('Produto com preço inválido', -10.00, 1, 1);