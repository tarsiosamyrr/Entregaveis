db = db.getSiblingDB("ecommerce_db");

print("== Desafio 1: variação tamanho M e cor Azul ($elemMatch) ==");
db.produtos.find(
  { variacoes: { $elemMatch: { tamanho: "M", cor: "Azul" } } },
  { titulo: 1, variacoes: 1, _id: 0 }
).forEach(printjson);

print("\n== Desafio 2: M + Azul com estoque > 0 ($elemMatch) ==");
db.produtos.find(
  { variacoes: { $elemMatch: { tamanho: "M", cor: "Azul", estoque: { $gt: 0 } } } },
  { titulo: 1, _id: 0 }
).forEach(printjson);

print("\n== Mesma ideia SEM $elemMatch (resultado incorreto) ==");
db.produtos.find(
  { "variacoes.tamanho": "M", "variacoes.cor": "Azul", "variacoes.estoque": { $gt: 0 } },
  { titulo: 1, _id: 0 }
).forEach(printjson);

print("\n== Bônus: explain da consulta por preço ==");
const plano = db.produtos.find({ preco: { $gt: 1000 } }).explain("executionStats");
const est = plano.executionStats;

print("nReturned (documentos retornados) ....... " + est.nReturned);
print("totalKeysExamined (chaves do índice) ..... " + est.totalKeysExamined);
print("totalDocsExamined (documentos lidos) ..... " + est.totalDocsExamined);
print("\nPlano vencedor (procure IXSCAN e indexName: 'idx_preco'):");
printjson(plano.queryPlanner.winningPlan);

print("\n== Mesma consulta forçando COLLSCAN, para comparar ==");
const semIndice = db.produtos.find({ preco: { $gt: 1000 } }).hint({ $natural: 1 }).explain("executionStats");
print("totalKeysExamined ..... " + semIndice.executionStats.totalKeysExamined);
print("totalDocsExamined ..... " + semIndice.executionStats.totalDocsExamined);
