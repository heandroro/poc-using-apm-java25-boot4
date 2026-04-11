package br.com.suaempresa.grafica.application.production.usecase;

import br.com.suaempresa.grafica.domain.production.model.ProductionJob;
import br.com.suaempresa.grafica.domain.production.port.ProductionJobRepository;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public final class FinishProductionJobUseCase {

    private final ProductionJobRepository productionJobRepository;
    private final Clock clock;

    public FinishProductionJobUseCase(ProductionJobRepository productionJobRepository, Clock clock) {
        this.productionJobRepository = Objects.requireNonNull(productionJobRepository, "productionJobRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public ProductionJob execute(UUID productionJobId) {
        Objects.requireNonNull(productionJobId, "productionJobId must not be null");
        var productionJob = productionJobRepository.findById(productionJobId)
                .orElseThrow(() -> new NoSuchElementException("production job not found"));
        return productionJobRepository.update(productionJob.finish(OffsetDateTime.now(clock)));
    }
}