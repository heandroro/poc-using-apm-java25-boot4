package br.com.suaempresa.grafica.application.production.usecase;

import br.com.suaempresa.grafica.domain.production.model.ProductionJob;
import br.com.suaempresa.grafica.domain.production.port.ProductionJobRepository;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
public final class ListProductionJobsUseCase {

    private final ProductionJobRepository productionJobRepository;

    public ListProductionJobsUseCase(ProductionJobRepository productionJobRepository) {
        this.productionJobRepository = Objects.requireNonNull(productionJobRepository, "productionJobRepository must not be null");
    }

    public List<ProductionJob> execute() {
        return productionJobRepository.findAll();
    }
}