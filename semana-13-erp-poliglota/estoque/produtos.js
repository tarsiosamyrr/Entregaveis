db = db.getSiblingDB("erp_estoque");
db.produtos.drop();
db.createCollection("produtos");

db.produtos.insertMany([
  {
    sku: "CEL-001",
    nome: "Smartphone Nova 128GB",
    categoria: "Celulares",
    preco: 1899.00,
    quantidade: 25,
    especificacoes: {             
      tela: "6.5 polegadas AMOLED",
      bateria: "5000mAh",
      camera_principal: "50MP",
      memoria_ram: "8GB",
      armazenamento: "128GB",
      processador: "Octa-core 2.4GHz",
      sistema: "Android 15",
      dual_chip: true,
      cores: ["Preto", "Azul", "Verde"]
    }
  },
  {
    sku: "CAM-010",
    nome: "Camiseta Básica Algodão",
    categoria: "Vestuário",
    preco: 59.90,
    quantidade: 120,
    especificacoes: {              
      tamanho: ["P", "M", "G", "GG"],
      cor: "Azul",
      tecido: "100% algodão"
    }
  },
  {
    sku: "CAP-020",
    nome: "Capinha de Silicone",
    categoria: "Acessórios",
    preco: 39.90,
    quantidade: 300,
    especificacoes: { cor: "Transparente", compativel_com: "CEL-001" }  
  }
]);

db.produtos.createIndex({ sku: 1 }, { unique: true });

print("== Todos os produtos (cada um com especificações diferentes) ==");
db.produtos.find({}, { _id: 0, sku: 1, nome: 1, especificacoes: 1 }).forEach(printjson);

print("\n== Busca por atributo que só o celular possui ==");
db.produtos.find({ "especificacoes.memoria_ram": "8GB" }, { _id: 0, nome: 1 }).forEach(printjson);

print("\n== Busca por atributo que só a camiseta possui (valor dentro de array) ==");
db.produtos.find({ "especificacoes.tamanho": "M" }, { _id: 0, nome: 1 }).forEach(printjson);

print("\n== Baixa de 2 unidades do CEL-001 ==");
printjson(db.produtos.updateOne(
  { sku: "CEL-001", quantidade: { $gte: 2 } },
  { $inc: { quantidade: -2 } }
));
printjson(db.produtos.findOne({ sku: "CEL-001" }, { _id: 0, sku: 1, quantidade: 1 }));