# API Examples

## Criar pedido

```json
{
  "customerId": "2dfe3f56-9b4f-4bd0-bf74-20f9d6a33f11",
  "dueDate": "2026-04-20",
  "paymentTerms": "30/70",
  "notes": "Entrega no balcao",
  "items": [
    {
      "catalogItemId": "7ce77935-fd43-4da3-a0de-f871c0cb1d4a",
      "description": "Cartao de visita 4x4",
      "quantity": 1000,
      "unitPrice": 0.35,
      "discountAmount": 0,
      "widthMm": 90,
      "heightMm": 50,
      "notes": "Papel couchê 300g"
    }
  ]
}
```

## Converter orcamento em pedido

```json
{
  "dueDate": "2026-04-20",
  "paymentTerms": "Entrada + 2 parcelas",
  "notes": "Converter mantendo os mesmos itens"
}
```

## Registrar movimentacao de estoque

```json
{
  "type": "OUT",
  "quantity": 20.5,
  "unitCost": 14.90,
  "referenceType": "PRODUCTION_JOB",
  "referenceId": "db7a56db-b8df-4cc1-a3ca-a25573faaf8f",
  "occurredAt": "2026-04-10T14:30:00Z",
  "notes": "Consumo de papel para job 123"
}
```

## Registrar recebimento

```json
{
  "paidAt": "2026-04-25T10:15:00Z",
  "amountPaid": 350.00,
  "paymentMethod": "PIX",
  "notes": "Pagamento confirmado pelo financeiro"
}
```