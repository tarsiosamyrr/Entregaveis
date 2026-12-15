# Rubrica de peer review (avaliação entre grupos)

Avalie cada critério de 1 a 5 e escreva pelo menos um **ponto forte** e uma **oportunidade de melhoria** com base no vocabulário da disciplina (atributo, componente, nó, trade-off, SPOF, ADR).

| Critério | Peso | O que observar | Nota (1–5) |
|---|---|---|---|
| Atributos de qualidade | 20% | Prioridades justificadas com ISO 25010 e métrica mensurável (ex.: "p95 abaixo de 200 ms") | |
| Diagrama de componentes | 20% | Responsabilidades claras, setas com direção correta e protocolo nos rótulos | |
| Diagrama de implantação | 20% | Nós e artefatos reais (servidores, bancos, CDN, load balancer, contêineres) | |
| Consistência entre os diagramas | 15% | Cada componente aparece em algum nó ou artefato, e vice-versa | |
| Justificativa e trade-offs | 15% | Cada escolha tem custo declarado, e a restrição de orçamento e equipe é considerada | |
| Riscos e pontos únicos de falha | 10% | SPOF identificado e mitigado, como o API Gateway ou o banco | |

## Modelo de feedback (um por grupo avaliado)

**Grupo avaliado:** ____________  **Avaliador:** ____________

**Pontos fortes:**
- A escolha de [estilo] atende ao atributo [X], porque [razão concreta].

**Oportunidades de melhoria:**
- O diagrama não mostra [componente/nó]. Isso pode gerar [risco concreto], como [consequência].
- Sugestão: [ação específica e viável para uma equipe pequena].

**Nota final:** ____ / 5

## Exemplo de feedback profissional

> A escolha de microsserviços atende ao requisito de escalabilidade, porém o diagrama não mostra como será feito o API Gateway. Sem ele, o acoplamento entre clientes e serviços pode crescer sem controle. Sugiro representar o gateway como componente próprio, com a política de limite de taxa.
