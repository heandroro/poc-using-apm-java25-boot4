package br.com.suaempresa.grafica.adapter.in.web.inventory;

import br.com.suaempresa.grafica.application.inventory.dto.CreateMaterialCommand;
import br.com.suaempresa.grafica.application.inventory.dto.RegisterInventoryMovementCommand;
import br.com.suaempresa.grafica.application.inventory.dto.UpdateMaterialCommand;
import br.com.suaempresa.grafica.application.inventory.usecase.CreateMaterialUseCase;
import br.com.suaempresa.grafica.application.inventory.usecase.GetMaterialUseCase;
import br.com.suaempresa.grafica.application.inventory.usecase.ListMaterialMovementsUseCase;
import br.com.suaempresa.grafica.application.inventory.usecase.ListMaterialsUseCase;
import br.com.suaempresa.grafica.application.inventory.usecase.RegisterInventoryMovementUseCase;
import br.com.suaempresa.grafica.application.inventory.usecase.UpdateMaterialUseCase;
import br.com.suaempresa.grafica.domain.inventory.model.InventoryMovement;
import br.com.suaempresa.grafica.domain.inventory.model.InventoryMovementType;
import br.com.suaempresa.grafica.domain.inventory.model.Material;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/materials")
public class MaterialController {

    private final CreateMaterialUseCase createMaterialUseCase;
    private final GetMaterialUseCase getMaterialUseCase;
    private final ListMaterialsUseCase listMaterialsUseCase;
    private final UpdateMaterialUseCase updateMaterialUseCase;
    private final ListMaterialMovementsUseCase listMaterialMovementsUseCase;
    private final RegisterInventoryMovementUseCase registerInventoryMovementUseCase;

    public MaterialController(
            CreateMaterialUseCase createMaterialUseCase,
            GetMaterialUseCase getMaterialUseCase,
            ListMaterialsUseCase listMaterialsUseCase,
            UpdateMaterialUseCase updateMaterialUseCase,
            ListMaterialMovementsUseCase listMaterialMovementsUseCase,
            RegisterInventoryMovementUseCase registerInventoryMovementUseCase) {
        this.createMaterialUseCase = createMaterialUseCase;
        this.getMaterialUseCase = getMaterialUseCase;
        this.listMaterialsUseCase = listMaterialsUseCase;
        this.updateMaterialUseCase = updateMaterialUseCase;
        this.listMaterialMovementsUseCase = listMaterialMovementsUseCase;
        this.registerInventoryMovementUseCase = registerInventoryMovementUseCase;
    }

    @PostMapping
    ResponseEntity<MaterialResponse> create(@Valid @RequestBody CreateMaterialRequest request) {
        var material = createMaterialUseCase.execute(new CreateMaterialCommand(
                request.sku(),
                request.name(),
                request.unit(),
                request.minimumStock(),
                request.averageCost()));
        return ResponseEntity.created(URI.create("/api/materials/" + material.id()))
                .body(MaterialResponse.from(material));
    }

    @GetMapping
    List<MaterialResponse> list() {
        return listMaterialsUseCase.execute().stream().map(MaterialResponse::from).toList();
    }

    @GetMapping("/{materialId}")
    MaterialResponse getById(@PathVariable UUID materialId) {
        return MaterialResponse.from(getMaterialUseCase.execute(materialId));
    }

    @PutMapping("/{materialId}")
    MaterialResponse update(@PathVariable UUID materialId, @Valid @RequestBody UpdateMaterialRequest request) {
        return MaterialResponse.from(updateMaterialUseCase.execute(new UpdateMaterialCommand(
                materialId,
                request.sku(),
                request.name(),
                request.unit(),
                request.minimumStock(),
                request.averageCost())));
    }

    @PostMapping("/{materialId}/movements")
    ResponseEntity<InventoryMovementResponse> registerMovement(
            @PathVariable UUID materialId,
            @Valid @RequestBody RegisterInventoryMovementRequest request) {
        var movement = registerInventoryMovementUseCase.execute(new RegisterInventoryMovementCommand(
                materialId,
                request.type(),
                request.quantity(),
                request.unitCost(),
                request.referenceType(),
                request.referenceId(),
                request.occurredAt(),
                request.notes()));
        return ResponseEntity.created(URI.create("/api/materials/" + materialId))
                .body(InventoryMovementResponse.from(movement));
    }

    @GetMapping("/{materialId}/movements")
    List<InventoryMovementResponse> listMovements(@PathVariable UUID materialId) {
        return listMaterialMovementsUseCase.execute(materialId).stream().map(InventoryMovementResponse::from).toList();
    }

    public record CreateMaterialRequest(
            String sku,
            @NotBlank String name,
            @NotBlank String unit,
            @NotNull @DecimalMin("0.000") BigDecimal minimumStock,
            @NotNull @DecimalMin("0.00") BigDecimal averageCost) {
    }

        public record UpdateMaterialRequest(
            String sku,
            @NotBlank String name,
            @NotBlank String unit,
            @NotNull @DecimalMin("0.000") BigDecimal minimumStock,
            @NotNull @DecimalMin("0.00") BigDecimal averageCost) {
        }

    public record RegisterInventoryMovementRequest(
            @NotNull InventoryMovementType type,
            @NotNull @DecimalMin("0.001") BigDecimal quantity,
            @DecimalMin("0.00") BigDecimal unitCost,
            String referenceType,
            UUID referenceId,
            OffsetDateTime occurredAt,
            String notes) {
    }

    public record MaterialResponse(
            UUID id,
            String sku,
            String name,
            String unit,
            BigDecimal currentStock,
            BigDecimal minimumStock,
            BigDecimal averageCost,
            boolean active,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt) {

        static MaterialResponse from(Material material) {
            return new MaterialResponse(
                    material.id(),
                    material.sku(),
                    material.name(),
                    material.unit(),
                    material.currentStock(),
                    material.minimumStock(),
                    material.averageCost(),
                    material.active(),
                    material.createdAt(),
                    material.updatedAt());
        }
    }

    public record InventoryMovementResponse(
            UUID id,
            UUID materialId,
            InventoryMovementType type,
            BigDecimal quantity,
            BigDecimal unitCost,
            OffsetDateTime occurredAt,
            String notes) {

        static InventoryMovementResponse from(InventoryMovement movement) {
            return new InventoryMovementResponse(
                    movement.id(),
                    movement.materialId(),
                    movement.type(),
                    movement.quantity(),
                    movement.unitCost(),
                    movement.occurredAt(),
                    movement.notes());
        }
    }
}