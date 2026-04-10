# Registrar Recebimento

Diagrama de sequencia do registro de recebimento de uma parcela.

```mermaid
sequenceDiagram
    actor Financeiro
    participant Controller as ReceivableController
    participant UseCase as RegisterReceivablePaymentUseCase
    participant Repo as ReceivableRepository

    Financeiro->>Controller: PATCH /api/receivables/{id}/register-payment
    Controller->>UseCase: execute(receivableId, payload)
    UseCase->>Repo: findById(receivableId)
    Repo-->>UseCase: Receivable
    UseCase->>UseCase: applyPayment(amountPaid, paidAt, paymentMethod)
    UseCase->>Repo: save(receivable)
    Repo-->>UseCase: persisted receivable
    UseCase-->>Controller: receivable response
    Controller-->>Financeiro: 200 OK
```

## Regra central

Pagamento parcial nao encerra a parcela; apenas muda o estado para `PARTIALLY_PAID` ate a quitacao total.