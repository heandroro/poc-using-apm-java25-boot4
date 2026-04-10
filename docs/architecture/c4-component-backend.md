# C4 Component Backend

Visao C4 nivel 3 do backend, refletindo a arquitetura hexagonal.

```mermaid
flowchart LR
    subgraph in[Adapter In]
        customerController[CustomerController]
        quoteController[QuoteController]
        orderController[OrderController]
        productionController[ProductionController]
        financeController[FinanceController]
    end

    subgraph app[Application]
        customerUseCases[Customer Use Cases]
        quoteUseCases[Quote Use Cases]
        orderUseCases[Order Use Cases]
        inventoryUseCases[Inventory Use Cases]
        productionUseCases[Production Use Cases]
        financeUseCases[Finance Use Cases]
    end

    subgraph domain[Domain]
        customerAggregate[Customer Aggregate]
        quoteAggregate[Quote Aggregate]
        orderAggregate[Order Aggregate]
        materialAggregate[Material Aggregate]
        productionAggregate[ProductionJob Aggregate]
        receivableAggregate[Receivable Aggregate]
        ports[Repository Ports]
    end

    subgraph out[Adapter Out]
        jpaAdapters[JPA Repository Adapters]
        mappers[MapStruct Mappers]
    end

    subgraph infra[Infrastructure]
        security[Spring Security]
        flyway[Flyway]
        logging[Logging and Metrics]
    end

    customerController --> customerUseCases
    quoteController --> quoteUseCases
    orderController --> orderUseCases
    productionController --> productionUseCases
    financeController --> financeUseCases

    customerUseCases --> customerAggregate
    quoteUseCases --> quoteAggregate
    orderUseCases --> orderAggregate
    orderUseCases --> materialAggregate
    productionUseCases --> productionAggregate
    financeUseCases --> receivableAggregate

    customerUseCases --> ports
    quoteUseCases --> ports
    orderUseCases --> ports
    inventoryUseCases --> ports
    productionUseCases --> ports
    financeUseCases --> ports

    ports --> jpaAdapters
    jpaAdapters --> mappers
    customerController --> security
    quoteController --> security
    orderController --> security
    jpaAdapters --> flyway
    jpaAdapters --> logging
```

## Direcao de dependencia

Dependencias devem apontar para dentro: adapters dependem de application, application depende de domain, e implementacoes tecnicas ficam fora das portas do dominio.