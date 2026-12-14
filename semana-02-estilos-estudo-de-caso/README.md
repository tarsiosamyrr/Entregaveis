# Semana 02 – Estilos Arquiteturais e Estudo de Caso

**Grupo:** [Nome do grupo] · **Integrantes:** [preencher] · **Disciplina:** Arquitetura de Software

Entrega teórica/modelagem, sem código.

## Estrutura

```
docs/justificativas.md          Justificativas por sistema (Partes 1 e 2)
slides/apresentacao.pdf         Slides da apresentação oral (Parte 3)
diagramas/c4-jogo-multiplayer.*  Bônus: diagrama C4 de containers do jogo
```

## Parte 1 – Análise dos sistemas

| Sistema | Contexto | RNFs críticos |
|---|---|---|
| E-commerce | Loja com picos de Black Friday | Escalabilidade elástica, tolerância a falhas, consistência eventual |
| App Bancário | Conta corrente com transferências | Segurança extrema, consistência forte (ACID), auditoria |
| Jogo Multiplayer | Partidas de 10 jogadores em tempo real | Latência abaixo de 100 ms, tempo real, sincronização de estado |

## Parte 2 – Decisão e justificativa

| Sistema | Estilo escolhido | Principal motivo |
|---|---|---|
| E-commerce | Microsserviços com eventos | Escalar partes diferentes do sistema e permitir deploy independente entre equipes |
| App Bancário | Monolito modular | Transação ACID única e auditoria mais simples e mais segura |
| Jogo Multiplayer | Cliente-Servidor com servidor autoritativo (WebSocket) | Latência baixa e validação de ações no servidor |

As justificativas completas, com o custo de cada escolha, estão em [`docs/justificativas.md`](docs/justificativas.md).

## Parte 3 – Apresentação e bônus

- Slides: [`slides/apresentacao.pdf`](slides/apresentacao.pdf)
- Bônus: diagrama C4 de containers do jogo multiplayer, em [`diagramas/c4-jogo-multiplayer.png`](diagramas/c4-jogo-multiplayer.png).

![C4 do jogo multiplayer](diagramas/c4-jogo-multiplayer.png)

## Parte 4 – Reflexão

**Por que não existe bala de prata?** Cada estilo resolve um problema e cria outro. Microsserviços resolvem escala e autonomia de equipes, mas aumentam a complexidade operacional. Um monolito é mais simples de começar, mas pode virar um emaranhado se crescer sem fronteiras. Não existe uma arquitetura "perfeita", só uma escolha adequada ao contexto.

**Como o contexto de negócio influencia a escolha?** Orçamento, equipe e tempo de mercado mudam o peso de cada atributo. Uma startup com quatro desenvolvedores dificilmente sustenta microsserviços, mesmo que o sistema precise escalar. Um banco, por sua vez, não pode trocar consistência por velocidade de entrega. A escolha certa é a que alinha a arquitetura ao momento da empresa, e não à moda do mercado.
