package br.com.suaempresa.grafica.application.production.usecase;

import br.com.suaempresa.grafica.domain.production.model.ProductionJob;
import br.com.suaempresa.grafica.domain.production.port.ProductionJobRepository;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public final class GetProductionJobUseCase {

    private final ProductionJobRepository productionJobRepository;

    public GetProductionJobUseCase(ProductionJobRepository productionJobRepository) {
        this.productionJobRepository = Objects.requireNonNull(productionJobRepository, "productionJobRepository must not be null");
    }

    public ProductionJob execute(UUID productionJobId) {
        Objects.requireNonNull(productionJobId, "productionJobId must not be null");
        return productionJobRepository.findById(productionJobId)
                .orElseThrow(() -> new NoSuchElementException("production job not found"));
    }
}