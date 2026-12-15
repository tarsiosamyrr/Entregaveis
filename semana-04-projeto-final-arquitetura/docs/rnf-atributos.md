# RNFs, restrições e atributos de qualidade priorizados (ISO/IEC 25010)

## Requisitos não funcionais e restrições

| ID | Requisito / restrição | Atributo ISO 25010 |
|---|---|---|
| RNF-01 | Início de reprodução em até 2 s no p95 | Eficiência de desempenho |
| RNF-02 | Disponibilidade de 99,9% mensal na reprodução | Confiabilidade |
| RNF-03 | Suportar 10x de pico em lançamentos sem degradar o RNF-01 | Eficiência de desempenho (capacidade) |
| RNF-04 | Dados de assinatura e de pagamento protegidos; cartão nunca armazenado | Segurança |
| RNF-05 | Conteúdo protegido por DRM | Segurança |
| RNF-06 | Custo de infraestrutura abaixo do teto mensal | Restrição (não é atributo ISO) |
| RNF-07 | Equipe de 4 pessoas consegue operar e evoluir o sistema | Manutenibilidade |
| RNF-08 | Clientes Smart TV e web com a mesma API | Compatibilidade |

## Priorização

| Prioridade | Atributo | Métrica | Justificativa |
|---|---|---|---|
| 1 | Eficiência de desempenho | Início de reprodução em até 2 s no p95, mesmo em pico de 10x | É a experiência percebida. Um vídeo que demora a iniciar é abandonado. |
| 2 | Confiabilidade | 99,9% de disponibilidade mensal na reprodução | Uma indisponibilidade em lançamento gera cancelamentos imediatos. |
| 3 | Segurança | Zero dado de cartão armazenado; DRM em 100% dos títulos | Vazamento de dados e de conteúdo gera dano jurídico e de marca. |
| 4 | Manutenibilidade | Uma pessoa do time consegue fazer deploy sem ajuda de outra | Com 4 pessoas, complexidade operacional é o principal risco. |
| 5 | Compatibilidade | Uma API atende web e Smart TV | Evita duplicar esforço do time pequeno. |

**Restrição de orçamento:** ela limita as escolhas de infraestrutura, mas não entra na lista de atributos. Ela é tratada como premissa de todas as decisões.
