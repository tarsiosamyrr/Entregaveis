# Priorização de RNFs e atributos de qualidade (ISO/IEC 25010)

| Sistema | Atributo nº 1 (ISO 25010) | Atributo nº 2 | Atributo nº 3 | Métrica que mede a prioridade |
|---|---|---|---|---|
| E-commerce | Eficiência de desempenho (capacidade) | Confiabilidade (disponibilidade) | Manutenibilidade (modularidade) | Escalar 10x em 1 hora sem erro no checkout, com p95 abaixo de 500 ms |
| App Bancário | Segurança (integridade, não repúdio) | Confiabilidade (consistência) | Segurança (rastreabilidade) | Zero divergência de saldo; 100% das movimentações auditadas |
| Jogo Multiplayer | Eficiência de desempenho (comportamento temporal) | Confiabilidade (disponibilidade de partida) | Compatibilidade (multiplataforma) | Latência ponta a ponta abaixo de 100 ms no p95 |

**Justificativa da ordem:** no e-commerce, a perda de venda na Black Friday é o maior custo. No banco, uma única divergência de saldo tem custo regulatório. No jogo, a latência determina se o jogador fica.
