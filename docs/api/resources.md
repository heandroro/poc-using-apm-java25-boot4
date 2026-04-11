# API Resources

## Convencoes

- Base path: `/api`
- Payloads em JSON
- Erros padronizados com `ProblemDetail`
- DTOs de request e response como records
- Filtros e paginação adicionados na evolucao da V1

## Recursos

### Customers

- `POST /api/customers`
- `GET /api/customers`
- `GET /api/customers/{id}`
- `PUT /api/customers/{id}`
- `PATCH /api/customers/{id}/activate`
- `PATCH /api/customers/{id}/deactivate`
- `POST /api/customers/{id}/addresses`
- `GET /api/customers/{id}/addresses`
- `PUT /api/customers/{id}/addresses/{addressId}`
- `DELETE /api/customers/{id}/addresses/{addressId}`

### Catalog Items

- `POST /api/catalog-items`
- `GET /api/catalog-items`
- `GET /api/catalog-items/{id}`
- `PUT /api/catalog-items/{id}`
- `PATCH /api/catalog-items/{id}/activate`
- `PATCH /api/catalog-items/{id}/deactivate`
- `POST /api/catalog-items/{id}/materials`
- `GET /api/catalog-items/{id}/materials`

### Materials

- `POST /api/materials`
- `GET /api/materials`
- `GET /api/materials/{id}`
- `PUT /api/materials/{id}`
- `POST /api/materials/{id}/movements`
- `GET /api/materials/{id}/movements`

### Quotes

- `POST /api/quotes`
- `GET /api/quotes`
- `GET /api/quotes/{id}`
- `PUT /api/quotes/{id}`
- `PATCH /api/quotes/{id}/send`
- `PATCH /api/quotes/{id}/approve`
- `PATCH /api/quotes/{id}/expire`
- `PATCH /api/quotes/{id}/reject`
- `POST /api/quotes/{id}/convert-to-order`

### Orders

- `POST /api/orders`
- `GET /api/orders`
- `GET /api/orders/{id}`
- `PATCH /api/orders/{id}/approve`
- `PATCH /api/orders/{id}/cancel`
- `PATCH /api/orders/{id}/mark-ready`
- `PATCH /api/orders/{id}/deliver`

Observacao: pedidos podem ser originados pela conversao de um orcamento aprovado via `POST /api/quotes/{id}/convert-to-order` ou pela criacao direta em `POST /api/orders`.

### Production Jobs

- `POST /api/production-jobs`
- `GET /api/production-jobs`
- `GET /api/production-jobs/{id}`
- `PATCH /api/production-jobs/{id}/start`
- `PATCH /api/production-jobs/{id}/pause`
- `PATCH /api/production-jobs/{id}/finish`
- `POST /api/production-jobs/{id}/progress`

### Receivables

- `POST /api/receivables`
- `GET /api/receivables`
- `GET /api/receivables/{id}`
- `PATCH /api/receivables/{id}/register-payment`
- `PATCH /api/receivables/{id}/cancel`

### Users

- `POST /api/users`
- `GET /api/users`
- `GET /api/users/{id}`
- `PUT /api/users/{id}`
- `PATCH /api/users/{id}/activate`
- `PATCH /api/users/{id}/deactivate`
- `POST /api/users/{id}/roles/{roleCode}`
- `DELETE /api/users/{id}/roles/{roleCode}`