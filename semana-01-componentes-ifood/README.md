# Semana 01 – Modelagem Visual de Componentes (iFood: fluxo de pedido)

**Grupo:** [Nome do grupo] · **Integrantes:** [preencher] · **Disciplina:** Arquitetura de Software

Entrega 100% visual (sem código). Diagrama exportado em `diagramas/componentes-pedido.png` e `.pdf`.

## Parte 1 – Escopo e componentes

**Sistema escolhido:** iFood. **Escopo:** apenas o fluxo de pedido de comida, do clique em "Fazer pedido" até a confirmação e o início da entrega. Ficam fora: avaliações, programa de fidelidade e cadastro de restaurantes.

| Componente | Responsabilidade |
|---|---|
| App Cliente | Interface mobile em que o usuário escolhe itens, confirma o pedido e acompanha o status. |
| App Restaurante | Painel em que o estabelecimento recebe e aceita o pedido. |
| App Entregador | Recebe a corrida, confirma a coleta e a entrega. |
| Load Balancer | Distribui as requisições entre as instâncias do API Gateway. |
| API Gateway | Ponto único de entrada da API: roteia, valida o token JWT e aplica limite de requisições. |
| Serviço de Identidade | Autentica usuários e emite os tokens. |
| Serviço de Catálogo | Mantém restaurantes e cardápios, com preços e disponibilidade. |
| Serviço de Pedidos | Cria o pedido, confere preço e itens e controla o estado do pedido. |
| Serviço de Pagamentos | Autoriza a cobrança junto ao gateway de pagamento externo. |
| Serviço de Entregas | Despacha a corrida para um entregador e acompanha a entrega. |
| Serviço de Notificações | Envia push e atualizações de status a partir dos eventos. |
| Broker de Eventos (Kafka) | Transporta eventos como `PedidoConfirmado` entre os serviços. |
| Cache Redis | Guarda o cardápio mais consultado para reduzir carga no banco. |
| Banco de Pedidos (PostgreSQL) | Armazena pedidos e itens com transações. |
| Gateway de Pagamento (externo) | Processa o cartão. O sistema não guarda dados de cartão. |
| Serviço de Push (externo) | APNs e FCM, que entregam as notificações aos celulares. |

## Parte 2 – Diagrama de componentes UML

O diagrama segue a notação UML de componentes, em que cada caixa tem o ícone de componente. Convenções:

- **Setas de dependência** saem do consumidor e apontam para o provedor. Exemplo: `Serviço de Pedidos → Serviço de Pagamentos`.
- **Rótulos nas setas** informam o protocolo ou o evento (REST, SQL, evento publicado ou consumido).
- **Clusters tracejados** agrupam componentes por camada.
- **Cor laranja** marca componentes de infraestrutura, da Parte 3.
- **Cor vermelha** marca o ponto único de falha (bônus), e **verde** mostra a solução proposta.

![Diagrama de componentes](diagramas/componentes-pedido.png)

## Parte 3 – Infraestrutura, fluxo do usuário e bônus

**Componentes de infraestrutura adicionados:** Load Balancer na frente do API Gateway e Cache Redis para consultas de cardápio.

**Fluxo de um pedido:** o usuário toca em "Fazer pedido" no App Cliente. O app envia uma requisição HTTPS ao Load Balancer, que a encaminha para uma instância do API Gateway. O Gateway valida o token no Serviço de Identidade e roteia a criação do pedido ao Serviço de Pedidos. O Serviço de Pedidos confere preços e disponibilidade no Serviço de Catálogo, que lê o cardápio do Cache Redis quando possível. Em seguida, pede a autorização do pagamento ao Serviço de Pagamentos, de forma síncrona, pois o pedido só avança se a cobrança for aprovada. Com o pedido confirmado, o Serviço de Pedidos grava o registro no Banco de Pedidos e publica o evento `PedidoConfirmado` no Broker. O Serviço de Entregas consome esse evento e despacha um entregador. O Serviço de Notificações também consome o evento e envia o push ao cliente e ao restaurante.

**Bônus – ponto único de falha:** o Banco de Pedidos é um SPOF. Se o PostgreSQL primário cair, nenhum pedido novo é gravado, mesmo com todos os serviços de pé. A solução visual é a réplica standby (componente verde), que assume quando o primário falha. Com a réplica, o failover passa a ser automático, mas a escrita continua concentrada no primário.

## Parte 4 – Reflexão

**Por que desenhar a arquitetura antes de codificar?** A arquitetura funciona como a planta de uma casa. Ela mostra onde ficam as paredes antes da obra, então evita retrabalho caro depois. Também deixa explícitas as dependências, para que ninguém descubra no meio do projeto que o Serviço de Pedidos depende de três outros serviços. Por fim, antecipa problemas de escala, como o banco que virou SPOF, quando ainda custa pouco corrigir.

**Como o diagrama de componentes ajuda na comunicação?** Para a equipe técnica, ele define fronteiras, responsabilidades e contratos entre serviços. Para investidores e gerentes, ele responde a perguntas de negócio: o que acontece se o pagamento cair, onde o sistema pode travar em um pico de pedidos e quanto custa cada parte. O mesmo desenho serve às duas audiências, com níveis de detalhe diferentes.
