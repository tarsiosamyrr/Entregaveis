# Semana 04 – Projeto Final: Documentação Arquitetural e Peer Review

**Grupo:** [Nome do grupo] · **Integrantes:** [preencher] · **Disciplina:** Arquitetura de Software

> **Atenção:** o texto oficial do sistema, enviado pelo professor, não estava disponível ao gerar esta entrega. O cenário usado é um **placeholder de streaming** em [`docs/descricao-sistema.md`](docs/descricao-sistema.md). Substitua pelo cenário oficial e revise RNFs, atributos e diagramas antes de entregar.

## Estrutura

```
docs/descricao-sistema.md         Cenário do sistema (substituir pelo texto oficial)
docs/rnf-atributos.md             RNFs, restrições e atributos priorizados (Parte 1)
docs/peer-review-rubrica.md       Rubrica e modelo de feedback (Parte 3)
diagramas/componentes.*           Diagrama de componentes UML (Parte 2)
diagramas/implantacao.*           Diagrama de implantação UML (Parte 2)
apresentacao/roteiro-pitch.md     Roteiro do pitch de 10 a 15 minutos (Parte 3)
```

## Parte 1 – Cenário e requisitos

Requisitos, restrições e atributos priorizados estão em [`docs/rnf-atributos.md`](docs/rnf-atributos.md). Os três primeiros são:

1. **Eficiência de desempenho:** início de reprodução em até 2 segundos no p95, mesmo em pico de 10x.
2. **Confiabilidade:** 99,9% de disponibilidade mensal.
3. **Segurança:** nenhum dado de cartão armazenado, e DRM em todos os títulos.

## Parte 2 – Documentação arquitetural

**Diagrama de componentes** ([`diagramas/componentes.png`](diagramas/componentes.png)): mostra os serviços (Catálogo, Reprodução, Assinaturas, Pagamentos, Transcodificação, Recomendação), a borda (CDN e API Gateway) e a comunicação entre eles, síncrona (REST) e assíncrona (fila de eventos).

**Diagrama de implantação** ([`diagramas/implantacao.png`](diagramas/implantacao.png)): mostra onde cada componente roda. Os serviços ficam em um cluster de contêineres em três zonas de disponibilidade. O banco é gerenciado, com primário e standby em outra zona. Vídeos ficam em armazenamento de objetos, servidos pela CDN.

**Consistência entre os dois diagramas:** cada componente lógico tem um nó ou artefato correspondente. Por exemplo, o Serviço de Reprodução é o artefato "Reprodução e DRM" no cluster, e o Banco relacional é o nó PostgreSQL (RDS).

**Decisão principal:** arquitetura de microsserviços em contêineres gerenciados (EKS), com serviços gerenciados para banco, cache, fila e armazenamento. Com equipe de quatro pessoas, a gestão de infraestrutura fica com a nuvem, e o time foca no produto.

**Trade-offs:** o custo de serviços gerenciados é maior que o de servidores próprios, mas reduz a equipe necessária para operar. A CDN reduz a carga do cluster, mas adiciona um fornecedor externo. O banco com standby em outra zona aumenta o custo de escrita e de armazenamento em troca de disponibilidade.

**Pontos únicos de falha identificados:** o API Gateway e o banco relacional. Mitigação: o gateway roda com 2 a 10 réplicas atrás do load balancer, e o banco tem standby em outra zona.

## Parte 3 – Apresentação e peer review

- Roteiro do pitch: [`apresentacao/roteiro-pitch.md`](apresentacao/roteiro-pitch.md)
- Rubrica de avaliação entre grupos: [`docs/peer-review-rubrica.md`](docs/peer-review-rubrica.md)

## Parte 4 – Reflexão

**Qual a importância do diagrama de implantação para DevOps?** Ele traduz o software para o mundo físico e para a nuvem. É ele que diz à equipe de infraestrutura quantas réplicas criar, em quais zonas, quais serviços gerenciados contratar e onde colocar o monitoramento. Sem esse diagrama, a equipe descobre os pontos únicos de falha em produção.

**Por que o peer review é uma ferramenta poderosa de aprendizado?** Avaliar o projeto de outro grupo exige identificar padrões e anti-padrões que podem estar no próprio projeto. Quem aponta um SPOF em outro grupo passa a procurar esse problema no seu próprio desenho. A rubrica também ensina a dar feedback técnico e construtivo, habilidade que o mercado cobra tanto quanto desenhar diagramas.
