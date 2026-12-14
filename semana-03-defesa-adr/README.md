# Semana 03 – Defesa Arquitetural e Trade-offs (Parte 2)

**Grupo:** [Nome do grupo] · **Integrantes:** [preencher] · **Disciplina:** Arquitetura de Software

Repositório da Semana 2, com a pasta `/adr` e a priorização de atributos acrescentadas.

## Estrutura

```
docs/justificativas.md            Justificativas da Semana 2 (contexto de cada sistema)
docs/atributos-priorizados.md     RNFs priorizados com atributos ISO/IEC 25010 (Parte 1)
adr/adr-001-ecommerce.md          ADR do E-commerce
adr/adr-002-app-bancario.md       ADR do App Bancário
adr/adr-003-jogo-multiplayer.md   ADR do Jogo Multiplayer
diagramas/c4-ecommerce.*          C4 de containers do E-commerce (usado na apresentação)
diagramas/c4-jogo-multiplayer.*   C4 de containers do Jogo (bônus da Semana 2)
slides/defesa.pdf                 Slides da defesa para a "diretoria"
```

## Parte 1 – Refinamento dos requisitos

RNFs priorizados e atributo ISO/IEC 25010 de cada sistema estão em [`docs/atributos-priorizados.md`](docs/atributos-priorizados.md).

## Parte 2 – Decisões em ADR

Os três ADRs estão na pasta [`adr/`](adr/). Cada um traz contexto, decisão, status e consequências (ganhos e custos). Resumo:

| ADR | Sistema | Decisão | Status |
|---|---|---|---|
| [001](adr/adr-001-ecommerce.md) | E-commerce | Microsserviços com eventos | Aceito |
| [002](adr/adr-002-app-bancario.md) | App Bancário | Monolito modular | Aceito |
| [003](adr/adr-003-jogo-multiplayer.md) | Jogo Multiplayer | Cliente-servidor autoritativo (WebSocket) | Aceito |

## Parte 3 – Apresentação e simulação de crise

- Slides: [`slides/defesa.pdf`](slides/defesa.pdf). Incluem o C4 de containers do e-commerce e o slide de crise.
- **Simulação de crise (bônus):** o slide 6 responde "O que acontece se esse sistema crescer 10x em 1 mês?" para o e-commerce.

## Parte 4 – Reflexão

**Por que o ADR é tão importante quanto o diagrama?** O diagrama mostra o "como" do sistema. O ADR registra o "porquê", com as alternativas descartadas e o custo aceito. Daqui a dois anos, quando alguém perguntar por que há uma fila entre pedidos e estoque, o ADR responde. Sem ele, a equipe refaz a discussão ou desfaz uma decisão sem saber as consequências.

**Como defender uma escolha técnica para quem só se importa com dinheiro e prazo?** Traduzindo a decisão em impacto de negócio. Em vez de "usamos Kafka", dizemos "escolhemos eventos para que o checkout continue vendendo mesmo se o estoque cair, e pagamos com um time de plataforma de dois engenheiros". Também mostramos o custo assumido, porque um stakeholder que vê o trade-off confia mais na decisão. Exemplo: "Escolhemos arquitetura orientada a eventos para o e-commerce, porque ela evita pagar servidores ociosos fora da Black Friday."
