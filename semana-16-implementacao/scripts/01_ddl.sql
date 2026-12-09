DROP DATABASE IF EXISTS loja_virtual;
CREATE DATABASE loja_virtual;
\c loja_virtual

CREATE TABLE categoria (
    id          SERIAL       PRIMARY KEY,
    nome        VARCHAR(60)  NOT NULL UNIQUE,
    descricao   TEXT
);

CREATE TABLE cliente (
    id             SERIAL        PRIMARY KEY,
    nome           VARCHAR(100)  NOT NULL,
    cpf            CHAR(11)      NOT NULL UNIQUE,
    email          VARCHAR(100)  NOT NULL UNIQUE,
    telefone       VARCHAR(15),
    data_cadastro  DATE          NOT NULL DEFAULT CURRENT_DATE
);

CREATE TABLE produto (
    id            SERIAL         PRIMARY KEY,
    nome          VARCHAR(120)   NOT NULL,
    descricao     TEXT,
    preco         NUMERIC(10,2)  NOT NULL CHECK (preco >= 0),
    estoque       INTEGER        NOT NULL DEFAULT 0 CHECK (estoque >= 0),
    categoria_id  INTEGER        NOT NULL,
    CONSTRAINT fk_produto_categoria
        FOREIGN KEY (categoria_id) REFERENCES categoria(id)
);

CREATE TABLE pedido (
    id           SERIAL       PRIMARY KEY,
    cliente_id   INTEGER      NOT NULL,
    data_pedido  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status       VARCHAR(15)  NOT NULL DEFAULT 'PENDENTE'
                 CHECK (status IN ('PENDENTE', 'PAGO', 'ENVIADO', 'ENTREGUE', 'CANCELADO')),
    CONSTRAINT fk_pedido_cliente
        FOREIGN KEY (cliente_id) REFERENCES cliente(id)
);

CREATE TABLE item_pedido (
    pedido_id       INTEGER        NOT NULL,
    produto_id      INTEGER        NOT NULL,
    quantidade      INTEGER        NOT NULL CHECK (quantidade > 0),
    preco_unitario  NUMERIC(10,2)  NOT NULL CHECK (preco_unitario >= 0),
    CONSTRAINT pk_item_pedido PRIMARY KEY (pedido_id, produto_id),
    CONSTRAINT fk_item_pedido
        FOREIGN KEY (pedido_id)  REFERENCES pedido(id) ON DELETE CASCADE,
    CONSTRAINT fk_item_produto
        FOREIGN KEY (produto_id) REFERENCES produto(id)
);

\dt
