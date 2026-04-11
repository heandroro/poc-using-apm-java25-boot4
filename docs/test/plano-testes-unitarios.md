# Plano de Testes Unitários — Cobertura ≥ 90%

> **Projeto:** Gráfica Backend  
> **Versão:** 0.2.5  
> **Framework de Teste:** JUnit 6 + Mockito 5 + AssertJ  
> **Cobertura:** JaCoCo ≥ 90% linhas e 90% branches  
> **Nomenclatura:** `should_[resultado]_when_[condição]`  
> **Padrão:** BDDMockito (given/when/then) + `@Nested` para agrupamento  

---

## 1. Inventário de Classes e Cobertura Existente

### Testes unitários existentes (3 classes)

| Classe de Teste | Classe Alvo | Cenários | Status |
|----------------|------------|----------|--------|
| `MoneyTest` | `Money` | 4 testes (add, subtract, negative, subtraction overflow) | ✅ Existente |
| `CreateCustomerUseCaseTest` | `CreateCustomerUseCase` | 2 testes (happy path, duplicate doc) | ✅ Existente |
| `ConvertQuoteToOrderUseCaseTest` | `ConvertQuoteToOrderUseCase` | 2 testes (happy path, already converted) | ✅ Existente |

### Classes sem testes unitários (necessitam criação)

| Camada | Quantidade | Observação |
|--------|-----------|------------|
| Domain — Entidades/Aggregates | 8 classes | Lógica de negócio rica, alta prioridade |
| Domain — Value Objects | 7 classes | Validações e invariantes |
| Domain — Enums com lógica | 1 enum | `InventoryMovementType.apply()` |
| Application — Use Cases | ~55 classes | Orquestração, validações de negócio |
| **Total estimado de classes de teste** | **~71 novas** | — |

---

## 2. Estratégia por Camada

### 2.1 Pirâmide de Prioridade

```
┌─────────────────┐
│   Adapters       │ → Testados via integração (já existem)
├─────────────────┤
│   Application    │ → Use Cases com mocks de repositórios
├─────────────────┤
│   Domain         │ → Testes puros, sem mocks, maior prioridade
└─────────────────┘
```

### 2.2 Dependências extras necessárias no `pom.xml`

```xml
<!-- JaCoCo (plugin) -->
<plugin>
  <groupId>org.jacoco</groupId>
  <artifactId>jacoco-maven-plugin</artifactId>
  <version>0.8.12</version>
  <executions>
    <execution><goals><goal>prepare-agent</goal></goals></execution>
    <execution>
      <id>check</id>
      <goals><goal>check</goal></goals>
      <configuration>
        <rules>
          <rule>
            <element>BUNDLE</element>
            <limits>
              <limit><counter>LINE</counter><value>COVEREDRATIO</value><minimum>0.90</minimum></limit>
              <limit><counter>BRANCH</counter><value>COVEREDRATIO</value><minimum>0.90</minimum></limit>
            </limits>
          </rule>
        </rules>
      </configuration>
    </execution>
  </executions>
</plugin>
```

### 2.3 Exclusões JaCoCo (classes sem lógica testável)

```xml
<excludes>
  <!-- Application entry point -->
  <exclude>**/GraficaApplication.class</exclude>
  <!-- Spring infrastructure (testada via integração) -->
  <exclude>**/infrastructure/config/**</exclude>
  <!-- Adapter OUT — persistence (testada via integração) -->
  <exclude>**/adapter/out/**</exclude>
  <!-- Adapter IN — controllers (testada via integração) -->
  <exclude>**/adapter/in/**</exclude>
  <!-- DTOs records (sem lógica) -->
  <exclude>**/dto/*Command.class</exclude>
  <!-- Enums sem lógica -->
  <exclude>**/CustomerType.class</exclude>
  <exclude>**/QuoteStatus.class</exclude>
  <exclude>**/OrderStatus.class</exclude>
  <exclude>**/ReceivableStatus.class</exclude>
  <exclude>**/ProductionJobStatus.class</exclude>
  <exclude>**/ProductionJobItemStatus.class</exclude>
  <exclude>**/CatalogItemType.class</exclude>
  <exclude>**/RoleCode.class</exclude>
</excludes>
```

---

## 3. Plano Detalhado — Camada Domain

### 3.1 `MoneyTest` (existente — ampliar)

**Arquivo:** `domain/shared/MoneyTest.java`  
**Classe alvo:** `Money`  

| # | Cenário | Método Alvo |
|---|---------|-------------|
| 1 | ✅ `should_add_amounts_when_values_are_valid` | `add()` |
| 2 | ✅ `should_subtract_amounts_when_result_is_not_negative` | `subtract()` |
| 3 | ✅ `should_throw_exception_when_amount_is_negative` | constructor |
| 4 | ✅ `should_throw_exception_when_subtraction_results_in_negative_amount` | `subtract()` |
| 5 | 🆕 `should_create_zero_money_when_calling_zero_factory` | `zero()` |
| 6 | 🆕 `should_create_money_from_string_when_calling_of_factory` | `of()` |
| 7 | 🆕 `should_return_true_when_amount_is_positive` | `isPositive()` |
| 8 | 🆕 `should_return_false_when_amount_is_zero` | `isPositive()` |
| 9 | 🆕 `should_throw_exception_when_amount_is_null` | constructor |
| 10 | 🆕 `should_scale_to_two_decimals_when_creating_money` | constructor |

### 3.2 `DocumentNumberTest` (novo)

**Arquivo:** `domain/shared/DocumentNumberTest.java`  
**Classe alvo:** `DocumentNumber`  

| # | Cenário |
|---|---------|
| 1 | `should_normalize_cpf_when_value_contains_formatting` |
| 2 | `should_normalize_cnpj_when_value_contains_formatting` |
| 3 | `should_accept_cpf_when_value_has_11_digits` |
| 4 | `should_accept_cnpj_when_value_has_14_digits` |
| 5 | `should_throw_exception_when_value_is_null` |
| 6 | `should_throw_exception_when_digit_count_is_invalid` |

### 3.3 `CustomerTest` (novo)

**Arquivo:** `domain/customer/model/CustomerTest.java`  
**Classe alvo:** `Customer`  

| # | Cenário | Método |
|---|---------|--------|
| 1 | `should_create_active_customer_when_valid_data` | `create()` |
| 2 | `should_restore_customer_when_all_fields_provided` | `restore()` |
| 3 | `should_update_customer_when_valid_data` | `update()` |
| 4 | `should_deactivate_customer_when_currently_active` | `deactivate()` |
| 5 | `should_throw_exception_when_deactivating_inactive_customer` | `deactivate()` |
| 6 | `should_activate_customer_when_currently_inactive` | `activate()` |
| 7 | `should_throw_exception_when_activating_active_customer` | `activate()` |
| 8 | `should_throw_exception_when_name_is_blank` | constructor |
| 9 | `should_normalize_trade_name_when_value_has_whitespace` | constructor |
| 10 | `should_return_empty_optional_when_trade_name_is_null` | `tradeName()` |
| 11 | `should_return_empty_optional_when_document_number_is_null` | `documentNumber()` |

### 3.4 `CustomerAddressTest` (novo)

**Arquivo:** `domain/customer/model/CustomerAddressTest.java`  
**Classe alvo:** `CustomerAddress`  

| # | Cenário |
|---|---------|
| 1 | `should_create_address_when_all_required_fields_provided` |
| 2 | `should_normalize_complement_when_value_is_blank` |
| 3 | `should_throw_exception_when_label_is_blank` |
| 4 | `should_throw_exception_when_street_is_blank` |
| 5 | `should_throw_exception_when_state_is_invalid` |
| 6 | `should_throw_exception_when_zip_code_is_blank` |

### 3.5 `QuoteTest` (novo)

**Arquivo:** `domain/quote/model/QuoteTest.java`  
**Classe alvo:** `Quote`  

| # | Cenário | Método |
|---|---------|--------|
| 1 | `should_create_draft_quote_when_valid_items` | `create()` |
| 2 | `should_throw_exception_when_creating_quote_without_items` | `create()` |
| 3 | `should_send_quote_when_status_is_draft` | `send()` |
| 4 | `should_throw_exception_when_sending_non_draft_quote` | `send()` |
| 5 | `should_approve_quote_when_status_is_sent` | `approve()` |
| 6 | `should_throw_exception_when_approving_non_sent_quote` | `approve()` |
| 7 | `should_reject_quote_when_status_is_sent` | `reject()` |
| 8 | `should_throw_exception_when_rejecting_non_sent_quote` | `reject()` |
| 9 | `should_expire_quote_when_status_is_sent` | `expire()` |
| 10 | `should_throw_exception_when_expiring_non_sent_quote` | `expire()` |
| 11 | `should_update_quote_when_status_is_draft` | `update()` |
| 12 | `should_throw_exception_when_updating_non_draft_quote` | `update()` |
| 13 | `should_throw_exception_when_updating_with_empty_items` | `update()` |
| 14 | `should_calculate_total_amount_when_multiple_items_exist` | `totalAmount()` |

### 3.6 `QuoteItemTest` (novo)

**Arquivo:** `domain/quote/model/QuoteItemTest.java`  
**Classe alvo:** `QuoteItem`  

| # | Cenário |
|---|---------|
| 1 | `should_create_quote_item_when_valid_data` |
| 2 | `should_throw_exception_when_description_is_blank` |
| 3 | `should_throw_exception_when_quantity_is_zero` |
| 4 | `should_throw_exception_when_quantity_is_negative` |
| 5 | `should_throw_exception_when_unit_price_is_null` |
| 6 | `should_calculate_total_amount_correctly` |

### 3.7 `OrderTest` (novo)

**Arquivo:** `domain/order/model/OrderTest.java`  
**Classe alvo:** `Order`  

| # | Cenário | Método |
|---|---------|--------|
| 1 | `should_create_order_from_approved_quote` | `createFromApprovedQuote()` |
| 2 | `should_throw_exception_when_creating_from_non_approved_quote` | `createFromApprovedQuote()` |
| 3 | `should_create_direct_order_when_valid_items` | `createDirect()` |
| 4 | `should_throw_exception_when_creating_direct_order_without_items` | `createDirect()` |
| 5 | `should_approve_order_when_status_is_draft` | `approve()` |
| 6 | `should_throw_exception_when_approving_non_draft_order` | `approve()` |
| 7 | `should_cancel_draft_order` | `cancel()` |
| 8 | `should_cancel_approved_order` | `cancel()` |
| 9 | `should_throw_exception_when_cancelling_order_in_production` | `cancel()` |
| 10 | `should_start_production_when_order_is_approved` | `startProduction()` |
| 11 | `should_throw_exception_when_starting_production_on_non_approved_order` | `startProduction()` |
| 12 | `should_mark_ready_when_order_is_in_production` | `markReady()` |
| 13 | `should_throw_exception_when_marking_ready_non_production_order` | `markReady()` |
| 14 | `should_deliver_order_when_status_is_ready` | `deliver()` |
| 15 | `should_throw_exception_when_delivering_non_ready_order` | `deliver()` |
| 16 | `should_calculate_total_amount_from_items` | `totalAmount()` |

### 3.8 `OrderItemTest` (novo)

**Arquivo:** `domain/order/model/OrderItemTest.java`  
**Classe alvo:** `OrderItem`  

| # | Cenário |
|---|---------|
| 1 | `should_create_order_item_when_valid_data` |
| 2 | `should_create_order_item_from_quote_item` |
| 3 | `should_throw_exception_when_description_is_blank` |
| 4 | `should_throw_exception_when_quantity_is_zero` |

### 3.9 `ReceivableTest` (novo)

**Arquivo:** `domain/finance/model/ReceivableTest.java`  
**Classe alvo:** `Receivable`  

| # | Cenário | Método |
|---|---------|--------|
| 1 | `should_create_pending_receivable_when_valid_data` | `create()` |
| 2 | `should_throw_exception_when_installment_number_is_zero` | constructor |
| 3 | `should_throw_exception_when_due_date_is_before_issue_date` | constructor |
| 4 | `should_throw_exception_when_paid_amount_exceeds_amount` | constructor |
| 5 | `should_register_partial_payment_when_amount_is_less_than_total` | `registerPayment()` |
| 6 | `should_mark_paid_when_full_payment_is_registered` | `registerPayment()` |
| 7 | `should_throw_exception_when_payment_exceeds_remaining_amount` | `registerPayment()` |
| 8 | `should_throw_exception_when_registering_payment_on_paid_receivable` | `registerPayment()` |
| 9 | `should_throw_exception_when_registering_payment_on_cancelled_receivable` | `registerPayment()` |
| 10 | `should_throw_exception_when_payment_is_zero_or_negative` | `registerPayment()` |
| 11 | `should_cancel_receivable_when_status_is_pending` | `cancel()` |
| 12 | `should_throw_exception_when_cancelling_non_pending_receivable` | `cancel()` |
| 13 | `should_calculate_outstanding_amount` | `outstandingAmount()` |
| 14 | `should_merge_notes_when_payment_notes_provided` | `registerPayment()` |
| 15 | `should_keep_existing_notes_when_payment_notes_null` | `registerPayment()` |

### 3.10 `ProductionJobTest` (novo)

**Arquivo:** `domain/production/model/ProductionJobTest.java`  
**Classe alvo:** `ProductionJob`  

| # | Cenário | Método |
|---|---------|--------|
| 1 | `should_create_pending_production_job_when_valid_items` | `create()` |
| 2 | `should_throw_exception_when_creating_with_empty_items` | `create()` |
| 3 | `should_start_production_job_when_status_is_pending` | `start()` |
| 4 | `should_start_production_job_when_status_is_paused` | `start()` |
| 5 | `should_throw_exception_when_starting_already_started_job` | `start()` |
| 6 | `should_throw_exception_when_starting_finished_job` | `start()` |
| 7 | `should_preserve_original_started_at_when_resuming` | `start()` |
| 8 | `should_pause_production_job_when_status_is_started` | `pause()` |
| 9 | `should_throw_exception_when_pausing_non_started_job` | `pause()` |
| 10 | `should_finish_production_job_when_all_items_are_done` | `finish()` |
| 11 | `should_throw_exception_when_finishing_with_pending_items` | `finish()` |
| 12 | `should_throw_exception_when_finishing_non_active_job` | `finish()` |
| 13 | `should_register_progress_when_job_is_started` | `registerProgress()` |
| 14 | `should_throw_exception_when_registering_progress_on_non_started_job` | `registerProgress()` |
| 15 | `should_throw_exception_when_progress_item_not_found` | `registerProgress()` |
| 16 | `should_normalize_blank_notes_to_null` | constructor |

### 3.11 `ProductionJobItemTest` (novo)

**Arquivo:** `domain/production/model/ProductionJobItemTest.java`  
**Classe alvo:** `ProductionJobItem`  

| # | Cenário |
|---|---------|
| 1 | `should_create_production_job_item_when_valid_data` |
| 2 | `should_throw_exception_when_quantity_planned_is_zero` |
| 3 | `should_throw_exception_when_quantity_done_is_negative` |
| 4 | `should_register_progress_and_stay_in_progress_when_partial` |
| 5 | `should_transition_to_done_when_progress_reaches_planned` |
| 6 | `should_throw_exception_when_progress_exceeds_planned_quantity` |
| 7 | `should_throw_exception_when_registering_progress_on_done_item` |
| 8 | `should_throw_exception_when_registering_progress_on_cancelled_item` |
| 9 | `should_throw_exception_when_progress_quantity_is_zero` |

### 3.12 `MaterialTest` (novo)

**Arquivo:** `domain/inventory/model/MaterialTest.java`  
**Classe alvo:** `Material`  

| # | Cenário | Método |
|---|---------|--------|
| 1 | `should_create_material_with_zero_stock_when_valid_data` | `create()` |
| 2 | `should_throw_exception_when_name_is_blank` | constructor |
| 3 | `should_throw_exception_when_unit_is_blank` | constructor |
| 4 | `should_throw_exception_when_current_stock_is_negative` | constructor |
| 5 | `should_update_material_details_when_valid_data` | `updateDetails()` |
| 6 | `should_apply_in_movement_increasing_stock` | `applyMovement()` |
| 7 | `should_apply_out_movement_decreasing_stock` | `applyMovement()` |
| 8 | `should_throw_exception_when_out_movement_creates_negative_stock` | `applyMovement()` |
| 9 | `should_update_average_cost_on_in_movement_with_unit_cost` | `applyMovement()` |
| 10 | `should_throw_exception_when_movement_quantity_is_zero` | `applyMovement()` |
| 11 | `should_normalize_nullable_sku_to_null` | constructor |

### 3.13 `InventoryMovementTest` (novo)

**Arquivo:** `domain/inventory/model/InventoryMovementTest.java`  
**Classe alvo:** `InventoryMovement`  

| # | Cenário |
|---|---------|
| 1 | `should_create_movement_when_valid_data` |
| 2 | `should_throw_exception_when_quantity_is_zero` |
| 3 | `should_throw_exception_when_unit_cost_is_negative` |
| 4 | `should_normalize_blank_notes_to_null` |
| 5 | `should_normalize_blank_reference_type_to_null` |

### 3.14 `InventoryMovementTypeTest` (novo)

**Arquivo:** `domain/inventory/model/InventoryMovementTypeTest.java`  
**Classe alvo:** `InventoryMovementType`  

| # | Cenário |
|---|---------|
| 1 | `should_add_quantity_when_type_is_in` |
| 2 | `should_subtract_quantity_when_type_is_out` |
| 3 | `should_add_quantity_when_type_is_release` |
| 4 | `should_subtract_quantity_when_type_is_reservation` |
| 5 | `should_throw_exception_when_type_is_adjustment` |

### 3.15 `CatalogItemTest` (novo)

**Arquivo:** `domain/catalog/model/CatalogItemTest.java`  
**Classe alvo:** `CatalogItem`  

| # | Cenário | Método |
|---|---------|--------|
| 1 | `should_create_active_catalog_item_when_valid_data` | `create()` |
| 2 | `should_throw_exception_when_name_is_blank` | constructor |
| 3 | `should_throw_exception_when_base_price_is_negative` | constructor |
| 4 | `should_throw_exception_when_production_lead_days_is_negative` | constructor |
| 5 | `should_update_catalog_item_when_valid_data` | `update()` |
| 6 | `should_activate_item_when_currently_inactive` | `activate()` |
| 7 | `should_throw_exception_when_activating_active_item` | `activate()` |
| 8 | `should_deactivate_item_when_currently_active` | `deactivate()` |
| 9 | `should_throw_exception_when_deactivating_inactive_item` | `deactivate()` |

### 3.16 `CatalogItemMaterialTest` (novo)

**Arquivo:** `domain/catalog/model/CatalogItemMaterialTest.java`  
**Classe alvo:** `CatalogItemMaterial`  

| # | Cenário |
|---|---------|
| 1 | `should_create_catalog_item_material_when_valid_data` |
| 2 | `should_throw_exception_when_default_quantity_is_zero` |
| 3 | `should_throw_exception_when_default_quantity_is_negative` |

### 3.17 `UserAccountTest` (novo)

**Arquivo:** `domain/identity/model/UserAccountTest.java`  
**Classe alvo:** `UserAccount`  

| # | Cenário | Método |
|---|---------|--------|
| 1 | `should_create_active_user_when_valid_data` | `create()` |
| 2 | `should_throw_exception_when_roles_are_empty` | constructor |
| 3 | `should_throw_exception_when_email_is_blank` | constructor |
| 4 | `should_normalize_email_to_lowercase` | constructor |
| 5 | `should_update_profile_when_valid_data` | `updateProfile()` |
| 6 | `should_replace_roles_when_calling_with_roles` | `withRoles()` |
| 7 | `should_deactivate_user_when_currently_active` | `deactivate()` |
| 8 | `should_throw_exception_when_deactivating_inactive_user` | `deactivate()` |
| 9 | `should_activate_user_when_currently_inactive` | `activate()` |
| 10 | `should_throw_exception_when_activating_active_user` | `activate()` |

### 3.18 `SystemRoleTest` (novo)

**Arquivo:** `domain/identity/model/SystemRoleTest.java`  
**Classe alvo:** `SystemRole`  

| # | Cenário |
|---|---------|
| 1 | `should_create_system_role_when_valid_data` |
| 2 | `should_throw_exception_when_description_is_blank` |
| 3 | `should_trim_description` |

---

## 4. Plano Detalhado — Camada Application (Use Cases)

### Convenções

- `@ExtendWith(MockitoExtension.class)` + `@Mock` nos repositórios + `Clock fixedClock()`
- Use Case instanciado diretamente no teste (não `@InjectMocks`, pois recebe `Clock`)
- BDDMockito: `given(repo.findById(id)).willReturn(Optional.of(entity))`
- Verificações: `then(repo).should().save(any())` e `assertThatThrownBy()`
- `@Nested` para separar cenários de sucesso e falha

### 4.1 Customer Use Cases

#### `CreateCustomerUseCaseTest` (existente — ampliar)

| # | Cenário Existente/Novo |
|---|------------------------|
| 1 | ✅ `should_create_customer_when_document_is_unique` |
| 2 | ✅ `should_throw_exception_when_document_already_exists` |
| 3 | 🆕 `should_create_customer_when_document_is_null` |

#### `GetCustomerUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_return_customer_when_found` |
| 2 | `should_throw_exception_when_customer_not_found` |

#### `ListCustomersUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_return_customers_when_repository_has_data` |
| 2 | `should_return_empty_list_when_no_customers` |

#### `UpdateCustomerUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_update_customer_when_found` |
| 2 | `should_throw_exception_when_customer_not_found` |

#### `ActivateCustomerUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_activate_customer_when_inactive` |
| 2 | `should_throw_exception_when_customer_not_found` |
| 3 | `should_throw_exception_when_customer_already_active` |

#### `DeactivateCustomerUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_deactivate_customer_when_active` |
| 2 | `should_throw_exception_when_customer_not_found` |
| 3 | `should_throw_exception_when_customer_already_inactive` |

#### `CreateCustomerAddressUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_create_address_when_customer_exists` |
| 2 | `should_throw_exception_when_customer_not_found` |

#### `UpdateCustomerAddressUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_update_address_when_found` |
| 2 | `should_throw_exception_when_address_not_found` |

#### `DeleteCustomerAddressUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_delete_address_when_found` |
| 2 | `should_throw_exception_when_address_not_found` |

#### `ListCustomerAddressesUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_return_addresses_when_customer_has_addresses` |
| 2 | `should_return_empty_list_when_customer_has_no_addresses` |

### 4.2 Quote Use Cases

#### `CreateQuoteUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_create_draft_quote_when_valid_command` |
| 2 | `should_throw_exception_when_customer_not_found` |

#### `GetQuoteUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_return_quote_when_found` |
| 2 | `should_throw_exception_when_quote_not_found` |

#### `ListQuotesUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_return_quotes_when_repository_has_data` |
| 2 | `should_return_empty_list_when_no_quotes` |

#### `UpdateQuoteUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_update_draft_quote_when_valid_command` |
| 2 | `should_throw_exception_when_quote_not_found` |
| 3 | `should_throw_exception_when_updating_non_draft_quote` |

#### `SendQuoteUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_send_quote_when_status_is_draft` |
| 2 | `should_throw_exception_when_quote_not_found` |
| 3 | `should_throw_exception_when_sending_non_draft_quote` |

#### `ApproveQuoteUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_approve_quote_when_status_is_sent` |
| 2 | `should_throw_exception_when_quote_not_found` |
| 3 | `should_throw_exception_when_approving_non_sent_quote` |

#### `RejectQuoteUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_reject_quote_when_status_is_sent` |
| 2 | `should_throw_exception_when_quote_not_found` |
| 3 | `should_throw_exception_when_rejecting_non_sent_quote` |

#### `ExpireQuoteUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_expire_quote_when_status_is_sent` |
| 2 | `should_throw_exception_when_quote_not_found` |
| 3 | `should_throw_exception_when_expiring_non_sent_quote` |

### 4.3 Order Use Cases

#### `CreateOrderUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_create_direct_order_when_valid_command` |
| 2 | `should_throw_exception_when_customer_not_found` |

#### `GetOrderUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_return_order_when_found` |
| 2 | `should_throw_exception_when_order_not_found` |

#### `ListOrdersUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_return_orders_when_repository_has_data` |
| 2 | `should_return_empty_list_when_no_orders` |

#### `ConvertQuoteToOrderUseCaseTest` (existente — ampliar)

| # | Cenário |
|---|---------|
| 1 | ✅ `should_convert_approved_quote_to_order_when_quote_was_not_converted` |
| 2 | ✅ `should_throw_exception_when_quote_was_already_converted` |
| 3 | 🆕 `should_throw_exception_when_quote_not_found` |
| 4 | 🆕 `should_throw_exception_when_quote_is_not_approved` |

#### `ApproveOrderUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_approve_order_when_status_is_draft` |
| 2 | `should_throw_exception_when_order_not_found` |
| 3 | `should_throw_exception_when_approving_non_draft_order` |

#### `MarkOrderReadyUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_mark_order_ready_when_production_is_finished` |
| 2 | `should_throw_exception_when_order_not_found` |
| 3 | `should_throw_exception_when_order_not_in_production` |
| 4 | `should_throw_exception_when_production_job_not_finished` |

#### `DeliverOrderUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_deliver_order_when_status_is_ready` |
| 2 | `should_throw_exception_when_order_not_found` |
| 3 | `should_throw_exception_when_delivering_non_ready_order` |

#### `CancelOrderUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_cancel_order_when_status_is_draft` |
| 2 | `should_cancel_order_when_status_is_approved` |
| 3 | `should_throw_exception_when_order_not_found` |
| 4 | `should_throw_exception_when_cancelling_order_in_production` |

### 4.4 Finance Use Cases

#### `CreateReceivablesForOrderUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_create_receivables_when_valid_installments` |
| 2 | `should_throw_exception_when_order_not_found` |
| 3 | `should_throw_exception_when_order_already_has_receivables` |
| 4 | `should_throw_exception_when_installments_are_empty` |
| 5 | `should_throw_exception_when_installment_total_mismatches_order_total` |
| 6 | `should_throw_exception_when_installment_number_is_duplicated` |

#### `GetReceivableUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_return_receivable_when_found` |
| 2 | `should_throw_exception_when_receivable_not_found` |

#### `ListReceivablesUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_return_receivables_when_repository_has_data` |
| 2 | `should_return_empty_list_when_no_receivables` |

#### `RegisterReceivablePaymentUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_register_partial_payment_when_amount_is_less_than_total` |
| 2 | `should_mark_paid_when_full_payment_registered` |
| 3 | `should_throw_exception_when_receivable_not_found` |
| 4 | `should_throw_exception_when_payment_exceeds_remaining` |

#### `CancelReceivableUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_cancel_receivable_when_status_is_pending` |
| 2 | `should_throw_exception_when_receivable_not_found` |
| 3 | `should_throw_exception_when_cancelling_non_pending_receivable` |

### 4.5 Production Use Cases

#### `CreateProductionJobUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_create_production_job_when_valid_command` |
| 2 | `should_throw_exception_when_order_not_found` |
| 3 | `should_throw_exception_when_order_not_approved` |

#### `GetProductionJobUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_return_production_job_when_found` |
| 2 | `should_throw_exception_when_production_job_not_found` |

#### `ListProductionJobsUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_return_production_jobs_when_repository_has_data` |
| 2 | `should_return_empty_list_when_no_production_jobs` |

#### `StartProductionJobUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_start_production_job_and_transition_order_to_in_production` |
| 2 | `should_start_production_job_without_transitioning_order_when_already_in_production` |
| 3 | `should_throw_exception_when_production_job_not_found` |
| 4 | `should_throw_exception_when_order_not_found` |

#### `PauseProductionJobUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_pause_production_job_when_status_is_started` |
| 2 | `should_throw_exception_when_production_job_not_found` |
| 3 | `should_throw_exception_when_pausing_non_started_job` |

#### `FinishProductionJobUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_finish_production_job_when_all_items_done` |
| 2 | `should_throw_exception_when_production_job_not_found` |
| 3 | `should_throw_exception_when_items_not_all_done` |

#### `RegisterProductionProgressUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_register_progress_when_job_is_started` |
| 2 | `should_throw_exception_when_production_job_not_found` |
| 3 | `should_throw_exception_when_job_is_not_started` |
| 4 | `should_throw_exception_when_item_not_found` |

### 4.6 Inventory Use Cases

#### `CreateMaterialUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_create_material_when_valid_command` |

#### `GetMaterialUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_return_material_when_found` |
| 2 | `should_throw_exception_when_material_not_found` |

#### `ListMaterialsUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_return_materials_when_repository_has_data` |
| 2 | `should_return_empty_list_when_no_materials` |

#### `UpdateMaterialUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_update_material_when_found` |
| 2 | `should_throw_exception_when_material_not_found` |

#### `RegisterInventoryMovementUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_register_in_movement_and_update_stock` |
| 2 | `should_register_out_movement_and_decrease_stock` |
| 3 | `should_throw_exception_when_material_not_found` |
| 4 | `should_throw_exception_when_movement_creates_negative_stock` |

#### `ListMaterialMovementsUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_return_movements_for_material` |
| 2 | `should_return_empty_list_when_no_movements` |

### 4.7 Catalog Use Cases

#### `CreateCatalogItemUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_create_catalog_item_when_valid_command` |

#### `GetCatalogItemUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_return_catalog_item_when_found` |
| 2 | `should_throw_exception_when_catalog_item_not_found` |

#### `ListCatalogItemsUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_return_catalog_items_when_repository_has_data` |
| 2 | `should_return_empty_list_when_no_catalog_items` |

#### `UpdateCatalogItemUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_update_catalog_item_when_found` |
| 2 | `should_throw_exception_when_catalog_item_not_found` |

#### `ActivateCatalogItemUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_activate_item_when_inactive` |
| 2 | `should_throw_exception_when_item_not_found` |
| 3 | `should_throw_exception_when_item_already_active` |

#### `DeactivateCatalogItemUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_deactivate_item_when_active` |
| 2 | `should_throw_exception_when_item_not_found` |
| 3 | `should_throw_exception_when_item_already_inactive` |

#### `AddCatalogItemMaterialUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_add_material_to_catalog_item_when_valid` |
| 2 | `should_throw_exception_when_catalog_item_not_found` |
| 3 | `should_throw_exception_when_material_not_found` |

#### `ListCatalogItemMaterialsUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_return_materials_for_catalog_item` |
| 2 | `should_return_empty_list_when_no_materials` |

### 4.8 Identity Use Cases

#### `CreateUserUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_create_user_when_valid_command` |
| 2 | `should_throw_exception_when_email_already_exists` |

#### `GetUserUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_return_user_when_found` |
| 2 | `should_throw_exception_when_user_not_found` |

#### `ListUsersUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_return_users_when_repository_has_data` |
| 2 | `should_return_empty_list_when_no_users` |

#### `UpdateUserUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_update_user_when_found` |
| 2 | `should_throw_exception_when_user_not_found` |

#### `ActivateUserUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_activate_user_when_inactive` |
| 2 | `should_throw_exception_when_user_not_found` |
| 3 | `should_throw_exception_when_user_already_active` |

#### `DeactivateUserUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_deactivate_user_when_active` |
| 2 | `should_throw_exception_when_user_not_found` |
| 3 | `should_throw_exception_when_user_already_inactive` |

#### `AssignRoleToUserUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_assign_role_when_valid_role_and_user` |
| 2 | `should_throw_exception_when_user_not_found` |
| 3 | `should_throw_exception_when_role_not_found` |

#### `RemoveRoleFromUserUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_remove_role_when_user_has_multiple_roles` |
| 2 | `should_throw_exception_when_user_not_found` |
| 3 | `should_throw_exception_when_removing_last_role` |

#### `ListRolesUseCaseTest` (novo)

| # | Cenário |
|---|---------|
| 1 | `should_return_all_roles` |

---

## 5. Resumo Quantitativo

| Camada | Classes de Teste | Cenários Estimados |
|--------|-----------------|-------------------|
| **Domain — Shared** | 2 | 16 |
| **Domain — Customer** | 2 | 17 |
| **Domain — Quote** | 2 | 20 |
| **Domain — Order** | 2 | 20 |
| **Domain — Finance** | 1 | 15 |
| **Domain — Production** | 2 | 25 |
| **Domain — Inventory** | 3 | 21 |
| **Domain — Catalog** | 2 | 12 |
| **Domain — Identity** | 2 | 13 |
| **Application — Customer** | 10 | 22 |
| **Application — Quote** | 8 | 22 |
| **Application — Order** | 8 | 25 |
| **Application — Finance** | 5 | 16 |
| **Application — Production** | 7 | 22 |
| **Application — Inventory** | 6 | 14 |
| **Application — Catalog** | 8 | 19 |
| **Application — Identity** | 9 | 22 |
| **Total** | **~79** | **~321** |

---

## 6. Ordem de Implementação (roadmap sugerido)

Execução em 6 etapas incrementais, cada uma compilável e verificável:

### Etapa 1 — Domain Shared + Value Objects
- `MoneyTest` (ampliar), `DocumentNumberTest`
- `QuoteItemTest`, `OrderItemTest`, `ProductionJobItemTest`
- `InventoryMovementTest`, `InventoryMovementTypeTest`
- `CatalogItemMaterialTest`, `SystemRoleTest`
- **~53 cenários** | Sem mocks

### Etapa 2 — Domain Entities (parte 1)
- `CustomerTest`, `CustomerAddressTest`
- `QuoteTest`, `OrderTest`
- **~47 cenários** | Sem mocks

### Etapa 3 — Domain Entities (parte 2)
- `ReceivableTest`, `ProductionJobTest`
- `MaterialTest`, `CatalogItemTest`, `UserAccountTest`
- **~60 cenários** | Sem mocks

### Etapa 4 — Application Use Cases (Customer, Quote, Catalog)
- Todos os use cases de Customer (10 classes)
- Todos os use cases de Quote (8 classes)
- Todos os use cases de Catalog (8 classes)
- **~63 cenários** | Mocks de repositórios

### Etapa 5 — Application Use Cases (Order, Finance, Production)
- Todos os use cases de Order (8 classes)
- Todos os use cases de Finance (5 classes)
- Todos os use cases de Production (7 classes)
- **~63 cenários** | Mocks de repositórios

### Etapa 6 — Application Use Cases (Identity) + JaCoCo + Consolidação
- Todos os use cases de Identity (9 classes)
- Configurar plugin JaCoCo com threshold 90%
- Gerar relatório e validar cobertura
- Ajustar cenários adicionais se branches não cobertos
- **~35 cenários** | `mvn verify` com JaCoCo check

---

## 7. Critérios de Aceite

- [ ] Todos os ~321 cenários passando (`mvn test`)
- [ ] JaCoCo LINE coverage ≥ 90% (domain + application)
- [ ] JaCoCo BRANCH coverage ≥ 90% (domain + application)
- [ ] Zero testes `@Disabled` ou `@Ignore`
- [ ] Execução total dos unitários < 10 segundos
- [ ] Nomenclatura BDD consistente em todos os testes
- [ ] Sem acesso a banco, rede ou filesystem nos testes unitários
