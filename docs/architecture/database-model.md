# Database Model

## Estrategia geral

- Banco relacional PostgreSQL
- Chaves primarias em UUID
- Auditoria minima com `created_at` e `updated_at`
- Constraints para garantir integridade de estados, valores e quantidades
- Indices em chaves estrangeiras e colunas de busca operacional

## Entidades principais

- `users`, `roles`, `user_roles`
- `customers`, `customer_addresses`
- `catalog_items`
- `materials`, `inventory_movements`
- `quotes`, `quote_items`
- `orders`, `order_items`
- `production_jobs`, `production_job_items`
- `receivables`

## Relacionamentos

```mermaid
erDiagram
    USERS ||--o{ USER_ROLES : has
    ROLES ||--o{ USER_ROLES : grants
    CUSTOMERS ||--o{ CUSTOMER_ADDRESSES : owns
    CUSTOMERS ||--o{ QUOTES : requests
    CUSTOMERS ||--o{ ORDERS : places
    QUOTES ||--o{ QUOTE_ITEMS : contains
    QUOTES o|--|| ORDERS : becomes
    ORDERS ||--o{ ORDER_ITEMS : contains
    ORDERS ||--o{ PRODUCTION_JOBS : generates
    PRODUCTION_JOBS ||--o{ PRODUCTION_JOB_ITEMS : tracks
    ORDERS ||--o{ RECEIVABLES : bills
    MATERIALS ||--o{ INVENTORY_MOVEMENTS : records
    CATALOG_ITEMS ||--o{ QUOTE_ITEMS : may_reference
    CATALOG_ITEMS ||--o{ ORDER_ITEMS : may_reference
```

## Decisoes de schema

- `quote_id` em `orders` e unico para evitar conversao duplicada.
- `catalog_item_id` em `quote_items` e `order_items` pode ser nulo para item livre.
- `inventory_movements` preserva historico e rastreabilidade.
- `receivables` usa chave natural complementar por pedido e numero da parcela.

## Regras de integridade sugeridas

- Quantidades maiores que zero.
- Valores monetarios nao negativos.
- Documento unico quando informado.
- Exclusao restrita em tabelas historicas.