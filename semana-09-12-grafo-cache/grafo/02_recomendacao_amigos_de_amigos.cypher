MATCH (eu:Usuario {id: 1})-[:AMIGO_DE]-(amigo:Usuario)-[:AMIGO_DE]-(fof:Usuario)
      -[:COMPROU]->(p:Produto {id: 101})
WHERE fof <> eu                      
  AND NOT (eu)-[:AMIGO_DE]-(fof)     
RETURN fof.nome                     AS amigo_de_amigo,
       collect(DISTINCT amigo.nome) AS amigo_em_comum,
       p.nome                       AS produto
ORDER BY amigo_de_amigo;

MATCH (eu:Usuario {id: 1})-[:AMIGO_DE]-(:Usuario)-[:AMIGO_DE]-(fof:Usuario)
      -[:COMPROU]->(p:Produto {id: 101})
WHERE fof <> eu
  AND NOT (eu)-[:AMIGO_DE]-(fof)
  AND NOT (eu)-[:COMPROU]->(p)      
RETURN p.nome AS recomendar_para_ana,
       count(DISTINCT fof) AS amigos_de_amigos_que_compraram;