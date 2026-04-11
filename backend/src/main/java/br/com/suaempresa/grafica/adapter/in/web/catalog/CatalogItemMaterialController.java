package br.com.suaempresa.grafica.adapter.in.web.catalog;

import br.com.suaempresa.grafica.application.catalog.dto.AddCatalogItemMaterialCommand;
import br.com.suaempresa.grafica.application.catalog.dto.CatalogItemMaterialView;
import br.com.suaempresa.grafica.application.catalog.usecase.AddCatalogItemMaterialUseCase;
import br.com.suaempresa.grafica.application.catalog.usecase.ListCatalogItemMaterialsUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/catalog-items/{catalogItemId}/materials")
public class CatalogItemMaterialController {

    private final AddCatalogItemMaterialUseCase addCatalogItemMaterialUseCase;
    private final ListCatalogItemMaterialsUseCase listCatalogItemMaterialsUseCase;

    public CatalogItemMaterialController(
            AddCatalogItemMaterialUseCase addCatalogItemMaterialUseCase,
            ListCatalogItemMaterialsUseCase listCatalogItemMaterialsUseCase) {
        this.addCatalogItemMaterialUseCase = addCatalogItemMaterialUseCase;
        this.listCatalogItemMaterialsUseCase = listCatalogItemMaterialsUseCase;
    }

    @PostMapping
    ResponseEntity<CatalogItemMaterialResponse> create(
            @PathVariable UUID catalogItemId,
            @Valid @RequestBody AddCatalogItemMaterialRequest request) {
        var composition = addCatalogItemMaterialUseCase.execute(new AddCatalogItemMaterialCommand(
                catalogItemId,
                request.materialId(),
                request.defaultQuantity()));
        return ResponseEntity.created(URI.create("/api/catalog-items/" + catalogItemId + "/materials/" + composition.id()))
                .body(CatalogItemMaterialResponse.from(composition));
    }

    @GetMapping
    List<CatalogItemMaterialResponse> list(@PathVariable UUID catalogItemId) {
        return listCatalogItemMaterialsUseCase.execute(catalogItemId).stream()
                .map(CatalogItemMaterialResponse::from)
                .toList();
    }

    public record AddCatalogItemMaterialRequest(
            @NotNull UUID materialId,
            @NotNull @DecimalMin("0.001") BigDecimal defaultQuantity) {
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