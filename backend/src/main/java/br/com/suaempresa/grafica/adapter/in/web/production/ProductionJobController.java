package br.com.suaempresa.grafica.adapter.in.web.production;

import br.com.suaempresa.grafica.application.production.dto.CreateProductionJobCommand;
import br.com.suaempresa.grafica.application.production.dto.RegisterProductionProgressCommand;
import br.com.suaempresa.grafica.application.production.usecase.CreateProductionJobUseCase;
import br.com.suaempresa.grafica.application.production.usecase.FinishProductionJobUseCase;
import br.com.suaempresa.grafica.application.production.usecase.GetProductionJobUseCase;
import br.com.suaempresa.grafica.application.production.usecase.ListProductionJobsUseCase;
import br.com.suaempresa.grafica.application.production.usecase.PauseProductionJobUseCase;
import br.com.suaempresa.grafica.application.production.usecase.RegisterProductionProgressUseCase;
import br.com.suaempresa.grafica.application.production.usecase.StartProductionJobUseCase;
import br.com.suaempresa.grafica.domain.production.model.ProductionJob;
import br.com.suaempresa.grafica.domain.production.model.ProductionJobItem;
import br.com.suaempresa.grafica.domain.production.model.ProductionJobItemStatus;
import br.com.suaempresa.grafica.domain.production.model.ProductionJobStatus;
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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/production-jobs")
public class ProductionJobController {

    private final CreateProductionJobUseCase createProductionJobUseCase;
    private final GetProductionJobUseCase getProductionJobUseCase;
    private final ListProductionJobsUseCase listProductionJobsUseCase;
    private final StartProductionJobUseCase startProductionJobUseCase;
    private final PauseProductionJobUseCase pauseProductionJobUseCase;
    private final FinishProductionJobUseCase finishProductionJobUseCase;
    private final RegisterProductionProgressUseCase registerProductionProgressUseCase;

    public ProductionJobController(
            CreateProductionJobUseCase createProductionJobUseCase,
            GetProductionJobUseCase getProductionJobUseCase,
            ListProductionJobsUseCase listProductionJobsUseCase,
            StartProductionJobUseCase startProductionJobUseCase,
            PauseProductionJobUseCase pauseProductionJobUseCase,
            FinishProductionJobUseCase finishProductionJobUseCase,
            RegisterProductionProgressUseCase registerProductionProgressUseCase) {
        this.createProductionJobUseCase = createProductionJobUseCase;
        this.getProductionJobUseCase = getProductionJobUseCase;
        this.listProductionJobsUseCase = listProductionJobsUseCase;
        this.startProductionJobUseCase = startProductionJobUseCase;
        this.pauseProductionJobUseCase = pauseProductionJobUseCase;
        this.finishProductionJobUseCase = finishProductionJobUseCase;
        this.registerProductionProgressUseCase = registerProductionProgressUseCase;
    }

    @PostMapping
    ResponseEntity<ProductionJobResponse> create(@Valid @RequestBody CreateProductionJobRequest request) {
        var productionJob = createProductionJobUseCase.execute(new CreateProductionJobCommand(
                request.orderId(),
                request.plannedStartAt(),
                request.plannedEndAt(),
                request.notes()));
        return ResponseEntity.created(URI.create("/api/production-jobs/" + productionJob.id()))
                .body(ProductionJobResponse.from(productionJob));
    }

    @GetMapping
    List<ProductionJobResponse> list() {
        return listProductionJobsUseCase.execute().stream().map(ProductionJobResponse::from).toList();
    }

    @GetMapping("/{productionJobId}")
    ProductionJobResponse getById(@PathVariable UUID productionJobId) {
        return ProductionJobResponse.from(getProductionJobUseCase.execute(productionJobId));
    }

    @PatchMapping("/{productionJobId}/start")
    ProductionJobResponse start(@PathVariable UUID productionJobId) {
        return ProductionJobResponse.from(startProductionJobUseCase.execute(productionJobId));
    }

    @PatchMapping("/{productionJobId}/pause")
    ProductionJobResponse pause(@PathVariable UUID productionJobId) {
        return ProductionJobResponse.from(pauseProductionJobUseCase.execute(productionJobId));
    }

    @PatchMapping("/{productionJobId}/finish")
    ProductionJobResponse finish(@PathVariable UUID productionJobId) {
        return ProductionJobResponse.from(finishProductionJobUseCase.execute(productionJobId));
    }

    @PostMapping("/{productionJobId}/progress")
    ProductionJobResponse registerProgress(
            @PathVariable UUID productionJobId,
            @Valid @RequestBody RegisterProductionProgressRequest request) {
        return ProductionJobResponse.from(registerProductionProgressUseCase.execute(new RegisterProductionProgressCommand(
                productionJobId,
                request.productionJobItemId(),
                request.quantity(),
                request.notes())));
    }

    public record CreateProductionJobRequest(
            @NotNull UUID orderId,
            OffsetDateTime plannedStartAt,
            OffsetDateTime plannedEndAt,
            String notes) {
    }

        public record RegisterProductionProgressRequest(
            @NotNull UUID productionJobItemId,
            @NotNull @DecimalMin("0.001") BigDecimal quantity,
            String notes) {
        }

    public record ProductionJobResponse(
            UUID id,
            UUID orderId,
            ProductionJobStatus status,
            OffsetDateTime plannedStartAt,
            OffsetDateTime plannedEndAt,
            OffsetDateTime startedAt,
            OffsetDateTime finishedAt,
            String notes,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt,
            List<ProductionJobItemResponse> items) {

        static ProductionJobResponse from(ProductionJob productionJob) {
            return new ProductionJobResponse(
                    productionJob.id(),
                    productionJob.orderId(),
                    productionJob.status(),
                    productionJob.plannedStartAt(),
                    productionJob.plannedEndAt(),
                    productionJob.startedAt(),
                    productionJob.finishedAt(),
                    productionJob.notes(),
                    productionJob.createdAt(),
                    productionJob.updatedAt(),
                    productionJob.items().stream().map(ProductionJobItemResponse::from).toList());
        }
    }

    public record ProductionJobItemResponse(
            UUID id,
            UUID orderItemId,
            ProductionJobItemStatus status,
            BigDecimal quantityPlanned,
            BigDecimal quantityDone,
            String notes) {

        static ProductionJobItemResponse from(ProductionJobItem item) {
            return new ProductionJobItemResponse(
                    item.id(),
                    item.orderItemId(),
                    item.status(),
                    item.quantityPlanned(),
                    item.quantityDone(),
                    item.notes());
        }
    }
}