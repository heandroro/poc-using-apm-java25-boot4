package br.com.suaempresa.grafica.domain.inventory.port;

import br.com.suaempresa.grafica.domain.inventory.model.Material;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MaterialRepository {

    Optional<Material> findById(UUID id);

    Optional<Material> findBySku(String sku);

    List<Material> findAll();

    Material save(Material material);

    Material update(Material material);
}