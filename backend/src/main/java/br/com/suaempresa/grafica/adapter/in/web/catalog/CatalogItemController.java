package br.com.suaempresa.grafica.adapter.in.web.catalog;

import br.com.suaempresa.grafica.application.catalog.dto.CreateCatalogItemCommand;
import br.com.suaempresa.grafica.application.catalog.dto.AddCatalogItemMaterialCommand;
import br.com.suaempresa.grafica.application.catalog.dto.CatalogItemMaterialView;
import br.com.suaempresa.grafica.application.catalog.dto.UpdateCatalogItemCommand;
import br.com.suaempresa.grafica.application.catalog.usecase.ActivateCatalogItemUseCase;
import br.com.suaempresa.grafica.application.catalog.usecase.AddCatalogItemMaterialUseCase;
import br.com.suaempresa.grafica.application.catalog.usecase.CreateCatalogItemUseCase;
import br.com.suaempresa.grafica.application.catalog.usecase.DeactivateCatalogItemUseCase;
import br.com.suaempresa.grafica.application.catalog.usecase.GetCatalogItemUseCase;
import br.com.suaempresa.grafica.application.catalog.usecase.ListCatalogItemMaterialsUseCase;
import br.com.suaempresa.grafica.application.catalog.usecase.ListCatalogItemsUseCase;
import br.com.suaempresa.grafica.application.catalog.usecase.UpdateCatalogItemUseCase;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItem;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItemType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/catalog-items")
public class CatalogItemController {

    private final CreateCatalogItemUseCase createCatalogItemUseCase;
    private final GetCatalogItemUseCase getCatalogItemUseCase;
    private final ListCatalogItemsUseCase listCatalogItemsUseCase;
    private final UpdateCatalogItemUseCase updateCatalogItemUseCase;
    private final ActivateCatalogItemUseCase activateCatalogItemUseCase;
    private final DeactivateCatalogItemUseCase deactivateCatalogItemUseCase;
    private final AddCatalogItemMaterialUseCase addCatalogItemMaterialUseCase;
    private final ListCatalogItemMaterialsUseCase listCatalogItemMaterialsUseCase;

    public CatalogItemController(
            CreateCatalogItemUseCase createCatalogItemUseCase,
            GetCatalogItemUseCase getCatalogItemUseCase,
            ListCatalogItemsUseCase listCatalogItemsUseCase,
            UpdateCatalogItemUseCase updateCatalogItemUseCase,
            ActivateCatalogItemUseCase activateCatalogItemUseCase,
            DeactivateCatalogItemUseCase deactivateCatalogItemUseCase,
            AddCatalogItemMaterialUseCase addCatalogItemMaterialUseCase,
            ListCatalogItemMaterialsUseCase listCatalogItemMaterialsUseCase) {
        this.createCatalogItemUseCase = createCatalogItemUseCase;
        this.getCatalogItemUseCase = getCatalogItemUseCase;
        this.listCatalogItemsUseCase = listCatalogItemsUseCase;
        this.updateCatalogItemUseCase = updateCatalogItemUseCase;
        this.activateCatalogItemUseCase = activateCatalogItemUseCase;
        this.deactivateCatalogItemUseCase = deactivateCatalogItemUseCase;
        this.addCatalogItemMaterialUseCase = addCatalogItemMaterialUseCase;
        this.listCatalogItemMaterialsUseCase = listCatalogItemMaterialsUseCase;
    }

    @PostMapping
    ResponseEntity<CatalogItemResponse> create(@Valid @RequestBody CreateCatalogItemRequest request) {
        var catalogItem = createCatalogItemUseCase.execute(new CreateCatalogItemCommand(
                request.type(),
                request.sku(),
                request.name(),
                request.description(),
                request.unit(),
                request.basePrice(),
                request.productionLeadDays()));
        return ResponseEntity.created(URI.create("/api/catalog-items/" + catalogItem.id()))
                .body(CatalogItemResponse.from(catalogItem));
    }

    @GetMapping
    List<CatalogItemResponse> list() {
        return listCatalogItemsUseCase.execute().stream().map(CatalogItemResponse::from).toList();
    }

    @GetMapping("/{catalogItemId}")
    CatalogItemResponse getById(@PathVariable UUID catalogItemId) {
        return CatalogItemResponse.from(getCatalogItemUseCase.execute(catalogItemId));
    }

    @PutMapping("/{catalogItemId}")
    CatalogItemResponse update(@PathVariable UUID catalogItemId, @Valid @RequestBody UpdateCatalogItemRequest request) {
        return CatalogItemResponse.from(updateCatalogItemUseCase.execute(new UpdateCatalogItemCommand(
                catalogItemId,
                request.type(),
                request.sku(),
                request.name(),
                request.description(),
                request.unit(),
                request.basePrice(),
                request.productionLeadDays())));
    }

    @PatchMapping("/{catalogItemId}/activate")
    CatalogItemResponse activate(@PathVariable UUID catalogItemId) {
        return CatalogItemResponse.from(activateCatalogItemUseCase.execute(catalogItemId));
    }

    @PatchMapping("/{catalogItemId}/deactivate")
    CatalogItemResponse deactivate(@PathVariable UUID catalogItemId) {
        return CatalogItemResponse.from(deactivateCatalogItemUseCase.execute(catalogItemId));
    }

    @PostMapping("/{catalogItemId}/materials")
    ResponseEntity<CatalogItemMaterialResponse> addMaterial(
            @PathVariable UUID catalogItemId,
            @Valid @RequestBody AddCatalogItemMaterialRequest request) {
        var composition = addCatalogItemMaterialUseCase.execute(new AddCatalogItemMaterialCommand(
                catalogItemId,
                request.materialId(),
                request.defaultQuantity()));
        return ResponseEntity.created(URI.create("/api/catalog-items/" + catalogItemId + "/materials/" + composition.id()))
                .body(CatalogItemMaterialResponse.from(composition));
    }

    @GetMapping("/{catalogItemId}/materials")
    List<CatalogItemMaterialResponse> listMaterials(@PathVariable UUID catalogItemId) {
        return listCatalogItemMaterialsUseCase.execute(catalogItemId).stream()
                .map(CatalogItemMaterialResponse::from)
                .toList();
    }

    public record CreateCatalogItemRequest(
            @NotNull CatalogItemType type,
            String sku,
            @NotBlank String name,
            String description,
            @NotBlank String unit,
            @NotNull @DecimalMin("0.00") BigDecimal basePrice,
            @PositiveOrZero int productionLeadDays) {
    }

            public record UpdateCatalogItemRequest(
                @NotNull CatalogItemType type,
                String sku,
                @NotBlank String name,
                String description,
                @NotBlank String unit,
                @NotNull @DecimalMin("0.00") BigDecimal basePrice,
                @PositiveOrZero int productionLeadDays) {
            }

        public record AddCatalogItemMaterialRequest(
            @NotNull UUID materialId,
            @NotNull @DecimalMin("0.001") BigDecimal defaultQuantity) {
        }

    public record CatalogItemResponse(
            UUID id,
            CatalogItemType type,
            String sku,
            String name,
            String description,
            String unit,
            BigDecimal basePrice,
            int productionLeadDays,
            boolean active,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt) {

        static CatalogItemResponse from(CatalogItem catalogItem) {
            return new CatalogItemResponse(
                    catalogItem.id(),
                    catalogItem.type(),
                    catalogItem.sku(),
                    catalogItem.name(),
                    catalogItem.description(),
                    catalogItem.unit(),
                    catalogItem.basePrice(),
                    catalogItem.productionLeadDays(),
                    catalogItem.active(),
                    catalogItem.createdAt(),
                    catalogItem.updatedAt());
        }
    }

    public record CatalogItemMaterialResponse(
            UUID id,
            UUID catalogItemId,
            UUID materialId,
            String materialSku,
            String materialName,
            String materialUnit,
            BigDecimal defaultQuantity,
            OffsetDateTime createdAt) {

        static CatalogItemMaterialResponse from(CatalogItemMaterialView composition) {
            return new CatalogItemMaterialResponse(
                    composition.id(),
                    composition.catalogItemId(),
                    composition.materialId(),
                    composition.materialSku(),
                    composition.materialName(),
                    composition.materialUnit(),
                    composition.defaultQuantity(),
                    composition.createdAt());
        }
    }
}