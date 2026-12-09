MATCH (n) DETACH DELETE n;

CREATE CONSTRAINT usuario_id_unico IF NOT EXISTS FOR (u:Usuario) REQUIRE u.id IS UNIQUE;
CREATE CONSTRAINT produto_id_unico IF NOT EXISTS FOR (p:Produto) REQUIRE p.id IS UNIQUE;

CREATE (:Usuario {id: 1, nome: 'Ana',    cidade: 'Recife'}),
       (:Usuario {id: 2, nome: 'Bruno',  cidade: 'Olinda'}),
       (:Usuario {id: 3, nome: 'Carla',  cidade: 'Recife'}),
       (:Usuario {id: 4, nome: 'Diego',  cidade: 'Jaboatão'}),
       (:Usuario {id: 5, nome: 'Eva',    cidade: 'Recife'}),
       (:Usuario {id: 6, nome: 'Felipe', cidade: 'Paulista'});

CREATE (:Produto {id: 101, nome: 'Fone Bluetooth',  categoria: 'Áudio',       preco: 349.90}),
       (:Produto {id: 102, nome: 'Smartphone Nova', categoria: 'Celulares',   preco: 1899.00}),
       (:Produto {id: 103, nome: 'Capinha Celular', categoria: 'Acessórios',  preco: 39.90}),
       (:Produto {id: 104, nome: 'Notebook Ultra',  categoria: 'Informática', preco: 4299.00}),
       (:Produto {id: 105, nome: 'Mouse Sem Fio',   categoria: 'Informática', preco: 89.90});

MATCH (a:Usuario {id: 1}), (b:Usuario {id: 2}) CREATE (a)-[:AMIGO_DE {desde: date('2023-02-10')}]->(b);
MATCH (a:Usuario {id: 1}), (b:Usuario {id: 3}) CREATE (a)-[:AMIGO_DE {desde: date('2023-05-21')}]->(b);
MATCH (a:Usuario {id: 2}), (b:Usuario {id: 3}) CREATE (a)-[:AMIGO_DE {desde: date('2024-01-03')}]->(b);
MATCH (a:Usuario {id: 2}), (b:Usuario {id: 4}) CREATE (a)-[:AMIGO_DE {desde: date('2024-03-15')}]->(b);
MATCH (a:Usuario {id: 3}), (b:Usuario {id: 5}) CREATE (a)-[:AMIGO_DE {desde: date('2024-07-30')}]->(b);
MATCH (a:Usuario {id: 5}), (b:Usuario {id: 6}) CREATE (a)-[:AMIGO_DE {desde: date('2025-09-12')}]->(b);

MATCH (u:Usuario {id: 1}), (p:Produto {id: 102}) CREATE (u)-[:COMPROU {data: date('2026-09-01'), quantidade: 1}]->(p);
MATCH (u:Usuario {id: 2}), (p:Produto {id: 101}) CREATE (u)-[:COMPROU {data: date('2026-09-05'), quantidade: 1}]->(p);
MATCH (u:Usuario {id: 3}), (p:Produto {id: 102}) CREATE (u)-[:COMPROU {data: date('2026-09-10'), quantidade: 1}]->(p);
MATCH (u:Usuario {id: 3}), (p:Produto {id: 103}) CREATE (u)-[:COMPROU {data: date('2026-09-10'), quantidade: 2}]->(p);
MATCH (u:Usuario {id: 4}), (p:Produto {id: 101}) CREATE (u)-[:COMPROU {data: date('2026-10-02'), quantidade: 1}]->(p);
MATCH (u:Usuario {id: 4}), (p:Produto {id: 105}) CREATE (u)-[:COMPROU {data: date('2026-10-02'), quantidade: 1}]->(p);
MATCH (u:Usuario {id: 5}), (p:Produto {id: 101}) CREATE (u)-[:COMPROU {data: date('2026-10-15'), quantidade: 1}]->(p);
MATCH (u:Usuario {id: 5}), (p:Produto {id: 102}) CREATE (u)-[:COMPROU {data: date('2026-10-15'), quantidade: 1}]->(p);
MATCH (u:Usuario {id: 5}), (p:Produto {id: 103}) CREATE (u)-[:COMPROU {data: date('2026-10-16'), quantidade: 1}]->(p);
MATCH (u:Usuario {id: 6}), (p:Produto {id: 101}) CREATE (u)-[:COMPROU {data: date('2026-11-01'), quantidade: 1}]->(p);

MATCH (n) RETURN labels(n)[0] AS tipo_no, count(*) AS total;
MATCH ()-[r]->() RETURN type(r) AS tipo_relacionamento, count(*) AS total;