# Converter Orcamento Em Pedido

Diagrama de sequencia do fluxo de conversao de um orcamento aprovado em pedido.

```mermaid
sequenceDiagram
    actor Atendimento
    participant Controller as QuoteController
    participant UseCase as ConvertQuoteToOrderUseCase
    participant QuoteRepo as QuoteRepository
    participant OrderFactory as OrderAggregate
    participant OrderRepo as OrderRepository

    Atendimento->>Controller: POST /api/quotes/{id}/convert-to-order
    Controller->>UseCase: execute(quoteId, payload)
    UseCase->>QuoteRepo: findApprovedById(quoteId)
    QuoteRepo-->>UseCase: Quote
    UseCase->>OrderFactory: createFromApprovedQuote(quote)
    OrderFactory-->>UseCase: Order
    UseCase->>OrderRepo: save(order)
    OrderRepo-->>UseCase: persisted order
    UseCase-->>Controller: order response
    Controller-->>Atendimento: 201 Created
```

## Regra central

Este fluxo so e valido para orcamentos no estado `APPROVED` e que ainda nao tenham gerado pedido.