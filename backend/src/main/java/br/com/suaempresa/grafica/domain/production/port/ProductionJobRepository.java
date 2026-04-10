package br.com.suaempresa.grafica.domain.production.port;

import br.com.suaempresa.grafica.domain.production.model.ProductionJob;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductionJobRepository {

    Optional<ProductionJob> findById(UUID id);

    Optional<ProductionJob> findByOrderId(UUID orderId);

    List<ProductionJob> findAll();

    ProductionJob save(ProductionJob productionJob);

    ProductionJob update(ProductionJob productionJob);
}