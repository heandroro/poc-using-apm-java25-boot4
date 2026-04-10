# Domain Map

## Agregados principais

- Customer: dados cadastrais, status ativo e enderecos.
- CatalogItem: item comercializavel do tipo produto ou servico.
- Material: insumo com saldo atual, estoque minimo e custo medio.
- Quote: proposta comercial com itens e validade.
- Order: compromisso operacional e comercial com itens e totais.
- ProductionJob: execucao operacional associada ao pedido.
- Receivable: parcela financeira de um pedido.
- User: identidade interna e papeis de acesso.

## Dependencias entre dominios

- Quote referencia Customer e CatalogItem.
- Order referencia Customer, Quote e CatalogItem.
- ProductionJob referencia Order e OrderItem.
- Inventory referencia Material e eventos ligados a Order ou ProductionJob.
- Receivable referencia Order.

## Value objects sugeridos

- Money
- Quantity
- Sku
- EmailAddress
- DocumentNumber
- Address

## Observacoes de modelagem

- `Order` e o centro do fluxo transacional.
- `Material` fica separado de `CatalogItem`, porque estoque e de insumos.
- `Receivable` nao deve conter regra de pedido; apenas a logica financeira de parcela.