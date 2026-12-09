db = db.getSiblingDB("ecommerce_db");

db.produtos.drop();

db.createCollection("produtos");

db.produtos.insertMany([
  {
    titulo: "Camiseta Básica Algodão",
    descricao: "Camiseta 100% algodão, confortável para o dia a dia",
    preco: 59.90,
    categoria: "Vestuário",
    tags: ["vestuário", "algodão", "promoção"],
    fabricante: { nome: "Malhas Brasil", pais: "Brasil" },
    variacoes: [
      { tamanho: "P", cor: "Branco", estoque: 12 },
      { tamanho: "M", cor: "Azul",   estoque: 8 },
      { tamanho: "G", cor: "Preto",  estoque: 0 }
    ],
    especificacoes: { tecido: "algodão", gola: "redonda" },
    data_cadastro: ISODate("2026-10-01T10:00:00Z")
  },
  {
    titulo: "Smartphone Galaxy Nova 128GB",
    descricao: "Smartphone com tela AMOLED de 6.5 polegadas e câmera de 50MP",
    preco: 1899.00,
    categoria: "Eletrônicos",
    tags: ["eletrônicos", "smartphone", "lançamento"],
    fabricante: { nome: "TechNova", pais: "Coreia do Sul" },
    variacoes: [
      { cor: "Preto", armazenamento: "128GB", estoque: 15 },
      { cor: "Azul",  armazenamento: "128GB", estoque: 4 }
    ],
    especificacoes: { tela: "6.5 AMOLED", bateria: "5000mAh", camera: "50MP", ram: "8GB" },
    data_cadastro: ISODate("2026-10-05T14:30:00Z")
  },
  {
    titulo: "Fone de Ouvido Bluetooth",
    descricao: "Fone sem fio com cancelamento de ruído e 30h de bateria",
    preco: 349.90,
    categoria: "Eletrônicos",
    tags: ["eletrônicos", "áudio", "promoção"],
    fabricante: { nome: "SomMax", pais: "China" },
    variacoes: [
      { cor: "Preto",  estoque: 30 },
      { cor: "Branco", estoque: 10 }
    ],
    especificacoes: { conexao: "Bluetooth 5.3", bateria: "30h", cancelamento_ruido: true },
    data_cadastro: ISODate("2026-10-10T09:15:00Z")
  },
  {
    titulo: "Moletom Canguru Azul",
    descricao: "Moletom flanelado com capuz e bolso canguru",
    preco: 159.90,
    categoria: "Vestuário",
    tags: ["vestuário", "inverno"],
    fabricante: { nome: "Malhas Brasil", pais: "Brasil" },
    variacoes: [
      { tamanho: "M", cor: "Azul",  estoque: 0 },
      { tamanho: "G", cor: "Azul",  estoque: 6 },
      { tamanho: "M", cor: "Cinza", estoque: 9 }
    ],
    especificacoes: { tecido: "moletom flanelado", capuz: true },
    data_cadastro: ISODate("2026-10-12T16:45:00Z")
  },
  {
    titulo: "Notebook Ultra 14",
    descricao: "Notebook leve com processador de 8 núcleos e SSD de 512GB",
    preco: 4299.00,
    categoria: "Eletrônicos",
    tags: ["eletrônicos", "notebook"],
    fabricante: { nome: "TechNova", pais: "Coreia do Sul" },
    variacoes: [
      { cor: "Prata", memoria: "16GB", estoque: 5 }
    ],
    especificacoes: { tela: "14 polegadas", processador: "8 núcleos", ssd: "512GB", peso_kg: 1.3 },
    data_cadastro: ISODate("2026-10-20T11:00:00Z")
  }
]);

print("Total de produtos inseridos: " + db.produtos.countDocuments());
db.produtos.find({}, { titulo: 1, preco: 1, tags: 1, fabricante: 1, _id: 0 }).forEach(printjson);
