# Glossario

## Termos de negocio

- Cliente: pessoa fisica ou juridica que solicita orcamentos e pedidos.
- Item de catalogo: produto padronizado ou servico comercializado pela grafica.
- Insumo: material consumido na producao, como papel, tinta e acabamento.
- Orcamento: proposta comercial com prazo de validade e itens precificados.
- Pedido: compromisso operacional aprovado para producao e entrega.
- Job de producao: agrupamento operacional de itens do pedido em execucao.
- Conta a receber: parcela financeira vinculada a um pedido.

## Termos tecnicos

- Agregado: fronteira de consistencia do dominio.
- Caso de uso: operacao da camada application que orquestra o fluxo.
- Adapter: componente que conecta a aplicacao ao mundo externo.
- Porta: contrato usado para entrada ou saida na arquitetura hexagonal.
- DTO: objeto de transferencia usado na API ou application.
- VO: value object imutavel para representar conceitos como dinheiro e quantidade.

## Estados principais

- QuoteStatus: `DRAFT`, `SENT`, `APPROVED`, `REJECTED`, `EXPIRED`
- OrderStatus: `DRAFT`, `APPROVED`, `IN_PRODUCTION`, `READY`, `DELIVERED`, `CANCELLED`
- ProductionStatus: `PENDING`, `STARTED`, `PAUSED`, `FINISHED`, `CANCELLED`
- ReceivableStatus: `PENDING`, `PARTIALLY_PAID`, `PAID`, `OVERDUE`, `CANCELLED`