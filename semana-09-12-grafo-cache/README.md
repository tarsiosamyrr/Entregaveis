# Entregável Semanas 09 a 12: Grafo de Recomendação e Cache de Carrinho

**Disciplina:** Modelagem de Banco de Dados
**Aluno(a):** _preencher_

Este projeto aplica dois dos 4 tipos de NoSQL vistos na Semana 6:

| Tipo NoSQL | SGBD | Uso neste projeto |
|---|---|---|
| **Grafo** | Neo4j (Cypher) | Recomendações: "amigos de amigos que compraram X" e "quem comprou X também comprou Y" |
| **Chave-Valor** | Redis | Cache do carrinho de compras, com expiração (TTL) |

## Estrutura do repositório

```
semana-09-12-grafo-cache/
├── README.md
├── grafo/
│   ├── 01_criacao_nos_relacionamentos.cypher   # Parte 1: nós e relacionamentos
│   ├── 02_recomendacao_amigos_de_amigos.cypher # Parte 2: amigos de amigos que compraram X
│   └── 03_desafio_interesses_em_comum.cypher   # Parte 3: quem comprou o mesmo também comprou Y
└── cache/
    ├── 01_carrinho_operacoes.redis             # Partes 1 e 2: HSET, HGETALL, EXPIRE...
    └── 02_checkout_invalidacao.redis           # Parte 3 (bônus): DEL no checkout
```

## Como executar

```bash
# Grafo (Neo4j), na ordem
cypher-shell -u neo4j -p <senha> -f grafo/01_criacao_nos_relacionamentos.cypher
cypher-shell -u neo4j -p <senha> -f grafo/02_recomendacao_amigos_de_amigos.cypher
cypher-shell -u neo4j -p <senha> -f grafo/03_desafio_interesses_em_comum.cypher

# Cache (Redis), na ordem
redis-cli < cache/01_carrinho_operacoes.redis
redis-cli < cache/02_checkout_invalidacao.redis
```

> Os arquivos `.redis` não têm linhas de comentário com `#`, porque o `redis-cli` tentaria executá-las como comando. Cada etapa é identificada com `ECHO "..."`, que só imprime o texto no terminal. As explicações detalhadas estão aqui no README.

---

# Parte A: Modelo de Grafo (Neo4j)

## Parte 1: Nós e relacionamentos

No grafo, as **entidades** viram **nós** e os **relacionamentos** viram **arestas**. O relacionamento é guardado como uma ligação física entre os nós, e não como uma FK que precisa de JOIN.

| Elemento | Tipo | Propriedades |
|---|---|---|
| Nó | `Usuario` | `id` (único), `nome`, `cidade` |
| Nó | `Produto` | `id` (único), `nome`, `categoria`, `preco` |
| Aresta | `(:Usuario)-[:AMIGO_DE]->(:Usuario)` | `desde` |
| Aresta | `(:Usuario)-[:COMPROU]->(:Produto)` | `data`, `quantidade` |

As *constraints* `REQUIRE u.id IS UNIQUE` funcionam como a chave primária: impedem dois nós com o mesmo `id`.

**Dados de teste (6 usuários, 5 produtos, 6 amizades, 10 compras):**

```
Amizades:  Ana—Bruno, Ana—Carla, Bruno—Carla, Bruno—Diego, Carla—Eva, Eva—Felipe

Compras:   Ana    → Smartphone
           Bruno  → Fone
           Carla  → Smartphone, Capinha
           Diego  → Fone, Mouse
           Eva    → Fone, Smartphone, Capinha
           Felipe → Fone
```

```mermaid
graph LR
  Ana((Ana)) --- Bruno((Bruno))
  Ana --- Carla((Carla))
  Bruno --- Carla
  Bruno --- Diego((Diego))
  Carla --- Eva((Eva))
  Eva --- Felipe((Felipe))
  Ana -->|COMPROU| Smart[Smartphone]
  Bruno -->|COMPROU| Fone[Fone]
  Carla -->|COMPROU| Smart
  Carla -->|COMPROU| Capa[Capinha]
  Diego -->|COMPROU| Fone
  Diego -->|COMPROU| Mouse[Mouse]
  Eva -->|COMPROU| Fone
  Eva -->|COMPROU| Smart
  Eva -->|COMPROU| Capa
  Felipe -->|COMPROU| Fone
```

**Sobre a direção da seta:** `COMPROU` tem direção de verdade (o usuário compra o produto). Já `AMIGO_DE` é recíproca. Gravamos só uma seta e, nas consultas, usamos o padrão **sem direção** `-[:AMIGO_DE]-`, que lê a amizade nos dois sentidos sem duplicar arestas.

## Parte 2: "Amigos de amigos que compraram o Produto X"

```cypher
MATCH (eu:Usuario {id: 1})-[:AMIGO_DE]-(amigo:Usuario)-[:AMIGO_DE]-(fof:Usuario)
      -[:COMPROU]->(p:Produto {id: 101})
WHERE fof <> eu
  AND NOT (eu)-[:AMIGO_DE]-(fof)
RETURN fof.nome AS amigo_de_amigo, collect(DISTINCT amigo.nome) AS amigo_em_comum, p.nome AS produto
ORDER BY amigo_de_amigo;
```

A consulta faz **3 saltos** (amizade → amizade → compra) a partir da Ana:

| amigo_de_amigo | amigo_em_comum | produto |
|---|---|---|
| Diego | Bruno | Fone Bluetooth |
| Eva | Carla | Fone Bluetooth |

- **Bruno** comprou o fone, mas é amigo **direto** da Ana, por isso fica de fora (`NOT (eu)-[:AMIGO_DE]-(fof)`).
- **Felipe** comprou o fone, mas está a 3 saltos de amizade (amigo de amigo de amigo).

## Parte 3 (desafio): "Quem comprou o mesmo que você também comprou Y"

```cypher
MATCH (eu:Usuario {id: 1})-[:COMPROU]->(comum:Produto)<-[:COMPROU]-(outro:Usuario)
      -[:COMPROU]->(sugestao:Produto)
WHERE outro <> eu AND NOT (eu)-[:COMPROU]->(sugestao)
RETURN sugestao.nome AS produto_sugerido, count(DISTINCT outro) AS usuarios_em_comum
ORDER BY usuarios_em_comum DESC;
```

A Ana comprou o Smartphone. Carla e Eva também compraram, então elas têm **interesse em comum** com a Ana. A consulta sugere o que elas compraram e a Ana ainda não tem:

| produto_sugerido | usuarios_em_comum |
|---|---|
| Capinha Celular | 2 (Carla, Eva) |
| Fone Bluetooth | 1 (Eva) |

O script traz também uma versão genérica, "quem comprou o produto X também comprou...", para a página do produto.

---

# Parte B: Cache do Carrinho (Redis)

## Parte 1: Key Design (padrão de nomenclatura das chaves)

Formato `entidade:escopo:{id}`, com `:` como separador:

| Chave | Quando usar | Estrutura | TTL |
|---|---|---|---|
| `cart:user:{id_usuario}` | Usuário logado | **Hash** | 86400 s (24 h), renovado a cada alteração |
| `cart:session:{id_sessao}` | Visitante sem login | **Hash** | 7200 s (2 h) |

**Dentro do Hash:**

| Campo | Valor |
|---|---|
| `product:{id_produto}` | quantidade (número inteiro) |

Exemplo: `cart:user:1` → `{ product:101 → 2, product:102 → 2 }`

**Por que Hash e não um JSON em String?** Com o Hash dá para alterar **um único item** (`HINCRBY`, `HDEL`) sem ler e regravar o carrinho inteiro. Guardei a quantidade como **inteiro puro** (e não `"qty:1"`) para poder usar `HINCRBY`, que soma direto no Redis.

**O que não vai no cache:** preço e nome do produto. Eles vêm do catálogo no momento do checkout. Assim o carrinho nunca fica com preço desatualizado.

## Parte 2: Operações

| Ação | Comando |
|---|---|
| Adicionar item | `HSET cart:user:1 product:101 1` |
| Aumentar a quantidade de um item | `HINCRBY cart:user:1 product:101 1` |
| Ler o carrinho completo | `HGETALL cart:user:1` |
| Ler um item / contar itens | `HGET cart:user:1 product:101` / `HLEN cart:user:1` |
| Remover item | `HDEL cart:user:1 product:105` |
| Definir expiração (carrinho abandonado) | `EXPIRE cart:user:1 86400` |
| Ver quanto falta para expirar | `TTL cart:user:1` |

**Simulação do abandono:** se o usuário não mexer no carrinho por 24 h, o Redis apaga a chave sozinho. Como um `HSET` **não** renova o prazo, a aplicação repete o `EXPIRE` a cada alteração (expiração deslizante): o prazo conta a partir da última atividade. Para ver a expiração acontecendo na hora, rode `EXPIRE cart:user:1 10`, espere 10 segundos e execute `EXISTS cart:user:1` (retorna `0`).

Saída real do script (testado no `redis-cli` 7.0):

```
--- 3. Ler o carrinho completo (HGETALL) ---
product:101
1
product:102
2
product:105
1
...
--- 8. Conferir quanto tempo falta para expirar (TTL, em segundos) ---
86400
```

## Parte 3 (bônus): Estratégia de invalidação no checkout

1. No checkout, a aplicação lê o carrinho (`HGETALL`) e grava o pedido no **banco principal**, que é a fonte oficial.
2. **Só depois** que o pedido foi confirmado no banco principal, a chave do carrinho é apagada:
   ```
   DEL cart:user:1
   ```
3. `EXISTS cart:user:1` retorna `0`. O próximo acesso encontra o carrinho vazio.

A ordem importa. Se o `DEL` viesse antes e a gravação do pedido falhasse, o cliente perderia o carrinho. Os carrinhos que nunca chegam ao checkout são removidos automaticamente pelo **TTL**, sem precisar de nenhuma rotina de limpeza.

---

## Parte 4: Reflexão

**Por que um banco de grafos (como Neo4j) é mais eficiente para "amigos de amigos" do que um banco relacional com JOINs?**

No relacional, a amizade é uma tabela associativa (N:N), por exemplo `amizade(usuario_id, amigo_id)`. Para chegar em "amigos de amigos que compraram X" é preciso juntar `usuario → amizade → usuario → amizade → usuario → pedido → item_pedido → produto`. Cada salto é **mais um JOIN**, e cada JOIN procura as linhas correspondentes nas tabelas (pelo índice ou varrendo). O custo cresce com o **tamanho das tabelas** e explode a cada nível de profundidade. A consulta também fica longa e difícil de ler.

No grafo, o relacionamento já é uma **ligação direta** entre os nós. A analogia da Semana 6 é a **lista de adjacência**: cada nó sabe quem são seus vizinhos. A consulta parte da Ana e **caminha pelas conexões**, olhando só os vizinhos reais dela, sem varrer tabelas inteiras nem montar JOINs. O custo depende do número de conexões percorridas, e não do total de usuários do sistema. A própria consulta Cypher é o desenho do caminho: `(eu)-[:AMIGO_DE]-()-[:AMIGO_DE]-(fof)-[:COMPROU]->(p)`. É por isso que a tabela de tipos NoSQL do material indica grafos para **redes sociais e recomendações**.

**Por que usar um cache em memória (como Redis) para o carrinho em vez de salvar direto no banco principal?**

- **Velocidade:** o Redis guarda os dados na **memória RAM**. Leituras e escritas levam **microssegundos**, enquanto um banco em disco precisa de I/O, transação e log. O carrinho muda a todo clique ("+1", "remover"), então essa diferença é sentida pelo usuário.
- **Alivia o banco principal:** milhares de carrinhos sendo alterados o tempo todo gerariam um volume enorme de `INSERT`/`UPDATE` no banco transacional. Com o cache, o banco principal só recebe o que importa: o **pedido fechado**.
- **Dado temporário:** a maioria dos carrinhos é abandonada. Com o **TTL**, o Redis descarta esses carrinhos sozinho, sem rotina de limpeza e sem lixo no banco principal.
- **Modelo simples:** o acesso é sempre pela chave (`cart:user:1`), o caso típico de **chave-valor** (cache, sessões) apresentado na Semana 6.

Pelo Teorema CAP, o carrinho pode priorizar **disponibilidade e performance**: se um carrinho se perder, o prejuízo é pequeno. O pedido e o pagamento continuam no banco relacional, que garante **ACID**.

## Referências

- Material complementar da disciplina: Semana 6 (NoSQL: os 4 tipos, Teorema CAP, BASE vs ACID); Semana 4 (índices e custo de JOINs).
- SADALAGE, P. J.; FOWLER, M. *NoSQL Essencial*. São Paulo: Alta Books, 2013.
- Comandos Cypher e Redis conforme a sintaxe indicada no enunciado do entregável.
