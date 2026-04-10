package br.com.suaempresa.grafica.adapter.in.web.catalog;

import br.com.suaempresa.grafica.application.catalog.dto.CreateCatalogItemCommand;
import br.com.suaempresa.grafica.application.catalog.usecase.CreateCatalogItemUseCase;
import br.com.suaempresa.grafica.application.catalog.usecase.GetCatalogItemUseCase;
import br.com.suaempresa.grafica.application.catalog.usecase.ListCatalogItemsUseCase;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/catalog-items")
public class CatalogItemController {

    private final CreateCatalogItemUseCase createCatalogItemUseCase;
    private final GetCatalogItemUseCase getCatalogItemUseCase;
    private final ListCatalogItemsUseCase listCatalogItemsUseCase;

    public CatalogItemController(
            CreateCatalogItemUseCase createCatalogItemUseCase,
            GetCatalogItemUseCase getCatalogItemUseCase,
            ListCatalogItemsUseCase listCatalogItemsUseCase) {
        this.createCatalogItemUseCase = createCatalogItemUseCase;
        this.getCatalogItemUseCase = getCatalogItemUseCase;
        this.listCatalogItemsUseCase = listCatalogItemsUseCase;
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

    public record CreateCatalogItemRequest(
            @NotNull CatalogItemType type,
            String sku,
            @NotBlank String name,
            String description,
            @NotBlank String unit,
            @NotNull @DecimalMin("0.00") BigDecimal basePrice,
            @PositiveOrZero int productionLeadDays) {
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
}