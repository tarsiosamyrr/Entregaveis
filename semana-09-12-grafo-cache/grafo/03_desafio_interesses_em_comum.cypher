
MATCH (eu:Usuario {id: 1})-[:COMPROU]->(comum:Produto)<-[:COMPROU]-(outro:Usuario)
      -[:COMPROU]->(sugestao:Produto)
WHERE outro <> eu
  AND NOT (eu)-[:COMPROU]->(sugestao)
RETURN sugestao.nome                AS produto_sugerido,
       count(DISTINCT outro)        AS usuarios_em_comum,
       collect(DISTINCT outro.nome) AS quem_comprou,
       collect(DISTINCT comum.nome) AS porque_voce_comprou
ORDER BY usuarios_em_comum DESC, produto_sugerido;

MATCH (x:Produto {id: 102})<-[:COMPROU]-(u:Usuario)-[:COMPROU]->(y:Produto)
WHERE y <> x
RETURN y.nome AS quem_comprou_smartphone_tambem_comprou,
       count(DISTINCT u) AS compradores
ORDER BY compradores DESC, y.nome;