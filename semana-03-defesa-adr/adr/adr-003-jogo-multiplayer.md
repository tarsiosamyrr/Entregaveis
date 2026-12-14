# ADR-003: Cliente-servidor autoritativo com WebSocket para o Jogo Multiplayer

- **Status:** Aceito
- **Data:** [preencher]
- **Decisores:** [Nome do grupo]

## Contexto

Partidas de 10 jogadores exigem que cada ação apareça para todos em menos de 100 ms. Trapaças e divergência de estado destroem a experiência competitiva.

RNFs prioritários: latência ultrabaixa, tempo real e sincronização de estado.

## Decisão

Adotamos **cliente-servidor com servidor de partida autoritativo**, com comunicação persistente por **WebSocket**. O servidor valida cada ação. A API de conta e matchmaking roda separada, sem exigir tempo real.

## Consequências

**Ganhos:**
- O servidor é a fonte única da verdade, o que impede trapaças e mantém o estado consistente.
- A latência fica baixa, sem o custo de uma requisição HTTP por ação.
- Só o servidor de partida precisa de baixa latência, então o restante do sistema fica simples.

**Custos e dívidas assumidas:**
- Custo fixo alto de CPU e memória por partida ativa.
- Reconexão e reconciliação de estado são complexas e precisam de testes específicos.
- A dependência de um servidor autoritativo exige monitoramento constante de latência.
