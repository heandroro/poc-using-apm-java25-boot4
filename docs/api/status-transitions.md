# Status Transitions

## Quotes

- `DRAFT -> SENT`
- `SENT -> APPROVED`
- `SENT -> REJECTED`
- `SENT -> EXPIRED`

## Orders

- `DRAFT -> APPROVED`
- `APPROVED -> IN_PRODUCTION`
- `IN_PRODUCTION -> READY`
- `READY -> DELIVERED`
- `DRAFT -> CANCELLED`
- `APPROVED -> CANCELLED`

## Production Jobs

- `PENDING -> STARTED`
- `STARTED -> PAUSED`
- `PAUSED -> STARTED`
- `STARTED -> FINISHED`
- `PENDING -> CANCELLED`
- `STARTED -> CANCELLED`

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