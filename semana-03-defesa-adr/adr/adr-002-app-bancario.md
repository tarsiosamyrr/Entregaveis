# ADR-002: Monolito modular para o App Bancário

- **Status:** Aceito
- **Data:** [preencher]
- **Decisores:** [Nome do grupo]

## Contexto

O app processa transferências e pagamentos. Um erro de saldo gera perda financeira e risco regulatório. Transferências precisam debitar e creditar atomicamente e deixar trilha de auditoria imutável.

RNFs prioritários: consistência forte (ACID), segurança e auditoria.

## Decisão

Adotamos um **monolito modular**: um único deploy com módulos (contas, transferências, cartões, auditoria) separados por fronteiras de código e de pacote. Cada módulo acessa apenas o próprio esquema de dados.

## Consequências

**Ganhos:**
- Transferências em uma única transação ACID, sem sagas nem compensações visíveis ao cliente.
- Auditoria simples: o registro é gravado na mesma transação da movimentação.
- Menos superfície de ataque, porque não há tráfego interno entre serviços.

**Custos e dívidas assumidas:**
- Uma falha em um módulo pode afetar o sistema inteiro.
- O escalonamento é feito por instância, e não por módulo.
- É preciso disciplina para manter as fronteiras, senão o monolito vira um emaranhado.
- Plano de saída: se um módulo crescer demais, ele pode ser extraído, porque as fronteiras já existem.
