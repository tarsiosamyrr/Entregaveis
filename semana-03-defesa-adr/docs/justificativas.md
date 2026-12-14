# Estudo de caso: escolha de estilos arquiteturais

Três sistemas fictícios, cada um com uma escolha diferente de estilo. A ideia é mostrar que não existe um estilo único para todos os casos.

## 1. E-commerce (loja online com picos de Black Friday)

**Contexto:** loja de múltiplas categorias com equipes separadas para catálogo, pedidos, pagamentos e logística. O tráfego normal é baixo, mas a Black Friday pode multiplicar as visitas por 10 em poucas horas.

**RNFs críticos:**
- Escalabilidade elástica: a capacidade precisa crescer só onde há carga, como em busca e checkout.
- Tolerância a falhas: uma falha no módulo de recomendações não pode derrubar o checkout.
- Consistência eventual: estoque e status do pedido podem ficar defasados por alguns segundos.

**Estilo escolhido: Microsserviços com comunicação orientada a eventos.**

**Justificativa:**
- *Técnica:* o catálogo escala para milhões de leituras por dia, enquanto pedidos escala por escrita. Cada serviço escala no seu ritmo, sem replicar o sistema inteiro.
- *Negócio:* a equipe de catálogo faz deploy sem depender da equipe de pagamentos. Assim, novas funções de vitrine saem sem paralisar a cobrança.
- *Eventos:* `PedidoConfirmado` alimenta estoque, logística e notificações sem acoplamento direto.

**Custo assumido (trade-off):** a complexidade operacional aumenta. Será preciso monitoramento distribuído, rastreamento de requisições e contratos de API versionados. A equipe precisa estar preparada para depurar falhas de rede entre serviços. Sem essa maturidade, o projeto cai em um "monolito distribuído", que é o pior dos dois mundos.

## 2. App Bancário (transferências e saldo)

**Contexto:** aplicativo de conta corrente com transferências, pagamentos e extrato. Qualquer erro de saldo gera perda financeira real e risco regulatório.

**RNFs críticos:**
- Segurança extrema: autenticação forte, criptografia e proteção de dados financeiros.
- Consistência forte (ACID): uma transferência debita e credita ou não faz nada.
- Auditoria: toda movimentação precisa de registro imutável.

**Estilo escolhido: Monolito modular.**

**Justificativa:**
- *Técnica:* uma transação ACID única entre débito, crédito e registro de auditoria é mais simples e mais segura num banco de dados relacional. Distribuí-la exigiria sagas, com compensações e estados intermediários visíveis ao cliente.
- *Negócio:* o controle transacional e a auditoria pesam mais do que a escalabilidade horizontal extrema. O volume de transações, embora alto, cresce com previsibilidade.
- *Modularidade:* os módulos (contas, transferências, cartões, auditoria) têm fronteiras claras no código. Isso permite evoluir por partes sem o custo de rede.

**Custo assumido (trade-off):** o deploy é único, então uma falha afeta o sistema inteiro. O escalonamento acontece pela instância inteira, e não por módulo. A mitigação é manter a arquitetura em camadas com fronteiras de módulo bem definidas, para que, no futuro, um módulo possa ser extraído se necessário.

## 3. Jogo Multiplayer (partidas em tempo real)

**Contexto:** jogo de partidas de 10 jogadores, com ações que precisam aparecer para todos em milissegundos.

**RNFs críticos:**
- Latência ultrabaixa: o atraso entre a ação e a resposta na tela precisa ficar abaixo de 100 ms.
- Tempo real: o estado da partida é atualizado continuamente.
- Sincronização de estado: todos os jogadores precisam ver o mesmo mundo.

**Estilo escolhido: Cliente-Servidor com servidor de partida autoritativo (WebSocket).**

**Justificativa:**
- *Técnica:* o servidor de partida valida cada ação, o que evita trapaças e mantém o estado consistente. A comunicação é persistente via WebSocket, sem o custo de uma requisição HTTP por ação.
- *Negócio:* a experiência competitiva depende da latência. Um jogo que trava perde jogadores em minutos.
- *Separação:* a API de conta e matchmaking, que não exige tempo real, roda separada, e só o servidor de partida precisa de baixa latência.

**Por que não microsserviços?** Chamadas HTTP em cadeia entre serviços somariam latência a cada ação. Por isso, a comunicação entre cliente e servidor de partida é direta. Serviços só entram nas partes sem tempo real.

**Por que não peer-to-peer?** P2P reduz o custo de servidor, mas expõe o estado a trapaças e é instável com conexões domésticas variadas. Só valeria para um jogo casual sem ranking.

**Custo assumido (trade-off):** o servidor de partida precisa de muita capacidade de CPU e memória, com custo fixo por partida ativa. A equipe também precisa lidar com reconexão e sincronização de estado, que são complexas.
