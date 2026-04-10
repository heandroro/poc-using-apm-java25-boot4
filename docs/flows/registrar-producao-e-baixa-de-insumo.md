# Registrar Producao E Baixa De Insumo

Diagrama de sequencia do fluxo operacional entre producao e estoque.

```mermaid
sequenceDiagram
    actor Operador
    participant ProdController as ProductionController
    participant ProdUseCase as StartOrFinishProductionUseCase
    participant ProdRepo as ProductionJobRepository
    participant InvUseCase as RegisterInventoryMovementUseCase
    participant MaterialRepo as MaterialRepository

    Operador->>ProdController: PATCH /api/production-jobs/{id}/finish
    ProdController->>ProdUseCase: finish(jobId, payload)
    ProdUseCase->>ProdRepo: findById(jobId)
    ProdRepo-->>ProdUseCase: ProductionJob
    ProdUseCase->>InvUseCase: registerConsumption(jobId, consumedMaterials)
    InvUseCase->>MaterialRepo: lockAndLoad(materialIds)
    MaterialRepo-->>InvUseCase: materials
    InvUseCase->>MaterialRepo: saveMovementsAndBalances()
    ProdUseCase->>ProdRepo: save(finished job)
    ProdRepo-->>ProdUseCase: persisted job
    ProdUseCase-->>ProdController: production response
    ProdController-->>Operador: 200 OK
```

## Regra central

A finalizacao de producao pode disparar baixa de insumo vinculada ao job, preservando referencia para auditoria posterior.