DO $$
DECLARE r TEXT;
BEGIN
  FOREACH r IN ARRAY ARRAY['admin_loja', 'analista_loja', 'grupo_admin', 'grupo_analista'] LOOP
    IF EXISTS (SELECT 1 FROM pg_roles WHERE rolname = r) THEN
      EXECUTE format('DROP OWNED BY %I', r);
      EXECUTE format('DROP ROLE %I', r);
    END IF;
  END LOOP;
END $$;

CREATE ROLE grupo_admin;     
CREATE ROLE grupo_analista;  

GRANT CONNECT ON DATABASE loja_virtual TO grupo_admin, grupo_analista;
GRANT USAGE ON SCHEMA public TO grupo_admin, grupo_analista;

GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO grupo_admin;

GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO grupo_admin;

GRANT SELECT ON ALL TABLES IN SCHEMA public TO grupo_analista;

ALTER DEFAULT PRIVILEGES IN SCHEMA public
    GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO grupo_admin;
ALTER DEFAULT PRIVILEGES IN SCHEMA public
    GRANT USAGE, SELECT ON SEQUENCES TO grupo_admin;
ALTER DEFAULT PRIVILEGES IN SCHEMA public
    GRANT SELECT ON TABLES TO grupo_analista;

CREATE USER admin_loja    WITH PASSWORD 'Troque_Esta_Senha_Admin#2026'    CONNECTION LIMIT 10;
CREATE USER analista_loja WITH PASSWORD 'Troque_Esta_Senha_Analista#2026' CONNECTION LIMIT 5;

GRANT grupo_admin    TO admin_loja;
GRANT grupo_analista TO analista_loja;

\echo 'Permissões por tabela'
\dp categoria
\dp cliente

\echo 'Analista: SELECT funciona'
SET ROLE analista_loja;
SELECT current_user, COUNT(*) AS total_clientes FROM cliente;

\echo 'Analista: tentativa de DELETE (erro esperado: permission denied)'
DELETE FROM cliente WHERE id = 6;

\echo 'Analista: tentativa de UPDATE (erro esperado: permission denied)'
UPDATE produto SET preco = 0 WHERE id = 1;
RESET ROLE;

\echo 'Admin: INSERT e DELETE funcionam'
SET ROLE admin_loja;
INSERT INTO categoria (nome) VALUES ('Categoria Temporária');
DELETE FROM categoria WHERE nome = 'Categoria Temporária';
SELECT current_user, COUNT(*) AS total_categorias FROM categoria;

\echo 'Admin: DROP TABLE não é permitido (não é dono da tabela)'
DROP TABLE item_pedido;
RESET ROLE;

\echo 'Conferência: o cliente 6 continua existindo'
SELECT id, nome FROM cliente WHERE id = 6;
