# Status Transitions

## Quotes

- `DRAFT -> SENT`
- `SENT -> APPROVED`
- `SENT -> REJECTED`

## Orders

- Na V1 implementada, pedidos nascem em `DRAFT` quando um orcamento aprovado e convertido.
- Transicoes adicionais de pedido permanecem previstas para evolucao futura do dominio.

## Production Jobs

- `PENDING -> STARTED` quando o primeiro apontamento e registrado
- `STARTED -> FINISHED` quando todos os itens do job atingem a quantidade planejada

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