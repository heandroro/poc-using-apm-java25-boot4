package br.com.suaempresa.grafica.domain.catalog.port;

import br.com.suaempresa.grafica.domain.catalog.model.CatalogItemMaterial;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CatalogItemMaterialRepository {

  Optional<CatalogItemMaterial> findByCatalogItemIdAndMaterialId(
      UUID catalogItemId, UUID materialId);

  List<CatalogItemMaterial> findByCatalogItemId(UUID catalogItemId);

  CatalogItemMaterial save(CatalogItemMaterial catalogItemMaterial);
}
