# ADR-001: Microsserviços com eventos para o E-commerce

- **Status:** Aceito
- **Data:** [preencher]
- **Decisores:** [Nome do grupo]

## Contexto

A loja tem tráfego baixo na maior parte do ano, mas a Black Friday pode multiplicar as visitas por 10 em poucas horas. Catálogo e pedidos têm perfis de carga opostos: o catálogo é lido milhões de vezes, e o pedido é escrito com garantia de consistência. Três equipes trabalham em paralelo, e uma mudança de vitrine não pode esperar a aprovação da equipe de pagamentos.

RNFs prioritários: escalabilidade elástica, tolerância a falhas e autonomia de deploy.

## Decisão

Adotamos **microsserviços** com comunicação por **eventos** (Kafka) para os fluxos assíncronos. A comunicação síncrona fica restrita ao que precisa de resposta imediata, como a autorização de pagamento.

## Consequências

**Ganhos:**
- O catálogo escala de forma independente do checkout, o que reduz o custo na Black Friday.
- Cada equipe faz deploy sem depender das outras.
- Uma falha no serviço de recomendações não derruba o checkout.

**Custos e dívidas assumidas:**
- Maior complexidade de monitoramento. Será preciso rastreamento distribuído e métricas por serviço.
- Consistência eventual entre estoque e pedido. Um pedido pode ficar "aguardando estoque" por alguns segundos.
- Necessidade de versionar contratos de eventos e de API.
- Exige um time de plataforma, o que pesa no orçamento. Mitigação: começar com quatro serviços, e não com dez.
