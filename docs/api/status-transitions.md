# Status Transitions

## Quotes

- `DRAFT -> SENT`
- `SENT -> APPROVED`
- `SENT -> EXPIRED`
- `SENT -> REJECTED`

## Orders

- `DRAFT -> APPROVED`
- `DRAFT -> CANCELLED`
- `APPROVED -> IN_PRODUCTION`
- `APPROVED -> CANCELLED`
- `IN_PRODUCTION -> READY`
- `READY -> DELIVERED`

Observacao: pedidos continuam nascendo em `DRAFT` tanto na criacao direta quanto na conversao de um orcamento aprovado.

## Production Jobs

- `PENDING -> STARTED`
- `STARTED -> PAUSED`
- `PAUSED -> STARTED`
- `STARTED -> FINISHED`

Observacao: o apontamento de progresso passou a exigir job em `STARTED`; a finalizacao e uma transicao explicita separada.

## Receivables

- `PENDING -> PARTIALLY_PAID`
- `PENDING -> PAID`
- `PENDING -> OVERDUE`
- `PARTIALLY_PAID -> PAID`
- `PARTIALLY_PAID -> OVERDUE`
- `PENDING -> CANCELLED`

## Observacoes

- As transicoes devem ser validadas no dominio.
- Controllers nao devem conter a maquina de estados.
- Mudancas de estado relevantes devem gerar eventos de auditoria futuramente.
- Estados adicionais ainda nao expostos na API ficam documentados apenas como reserva de evolucao do dominio.