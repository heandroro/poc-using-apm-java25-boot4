# Registrar Producao E Baixa De Insumo

Diagrama de sequencia do fluxo operacional entre producao e estoque.

```mermaid
sequenceDiagram
    actor Operador
    participant ProdController as ProductionController
    participant ProdUseCase as RegisterProductionProgressUseCase
    participant ProdRepo as ProductionJobRepository
    participant InvUseCase as RegisterInventoryMovementUseCase
    participant MaterialRepo as MaterialRepository

    Operador->>ProdController: POST /api/production-jobs/{id}/progress
    ProdController->>ProdUseCase: registerProgress(jobId, payload)
    ProdUseCase->>ProdRepo: findById(jobId)
    ProdRepo-->>ProdUseCase: ProductionJob
    ProdUseCase->>InvUseCase: registerConsumption(jobId, consumedMaterials)
    InvUseCase->>MaterialRepo: lockAndLoad(materialIds)
    MaterialRepo-->>InvUseCase: materials
    InvUseCase->>MaterialRepo: saveMovementsAndBalances()
    ProdUseCase->>ProdRepo: save(updated job)
    ProdRepo-->>ProdUseCase: persisted job
    ProdUseCase-->>ProdController: production response
    ProdController-->>Operador: 200 OK
```

## Regra central

Cada apontamento de producao pode disparar baixa de insumo vinculada ao job, preservando referencia para auditoria posterior. Quando todos os itens planejados forem concluidos, o job passa automaticamente para `FINISHED`.