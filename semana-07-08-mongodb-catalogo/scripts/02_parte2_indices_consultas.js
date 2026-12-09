db = db.getSiblingDB("ecommerce_db");

db.produtos.createIndex({ preco: 1 }, { name: "idx_preco" });

db.produtos.createIndex(
  { titulo: "text", descricao: "text" },
  { name: "idx_texto_titulo_descricao", default_language: "portuguese" }
);

print("\n== Índices da coleção produtos ==");
db.produtos.getIndexes().forEach(i => print(" - " + i.name));

print("\n== Consulta 1: preço entre 100 e 2000 ($gte / $lte) ==");
db.produtos.find(
  { preco: { $gte: 100, $lte: 2000 } },
  { titulo: 1, preco: 1, _id: 0 }
).sort({ preco: 1 }).forEach(printjson);

print("\n== Consulta 1b: preço maior que 1000 ($gt) ==");
db.produtos.find({ preco: { $gt: 1000 } }, { titulo: 1, preco: 1, _id: 0 }).forEach(printjson);

print("\n== Consulta 2: produtos com a tag 'promoção' ==");
db.produtos.find({ tags: "promoção" }, { titulo: 1, tags: 1, _id: 0 }).forEach(printjson);

print("\n== Consulta extra: fabricante do Brasil (subdocumento) ==");
db.produtos.find({ "fabricante.pais": "Brasil" }, { titulo: 1, fabricante: 1, _id: 0 }).forEach(printjson);

print("\n== Consulta 3: busca textual por 'bluetooth' ==");
db.produtos.find(
  { $text: { $search: "bluetooth" } },
  { titulo: 1, descricao: 1, _id: 0 }
).forEach(printjson);

print("\n== Consulta 3b: busca textual por 'algodão moletom' (qualquer um dos termos) ==");
db.produtos.find(
  { $text: { $search: "algodão moletom" } },
  { titulo: 1, _id: 0 }
).forEach(printjson);

print("\n== Extra: busca parcial com $regex (sem diferenciar caixa) ==");
db.produtos.find({ titulo: { $regex: "note", $options: "i" } }, { titulo: 1, _id: 0 }).forEach(printjson);