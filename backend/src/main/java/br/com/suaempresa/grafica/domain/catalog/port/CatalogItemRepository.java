package br.com.suaempresa.grafica.domain.catalog.port;

import br.com.suaempresa.grafica.domain.catalog.model.CatalogItem;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CatalogItemRepository {

    Optional<CatalogItem> findById(UUID id);

    Optional<CatalogItem> findBySku(String sku);

    List<CatalogItem> findAll();

    CatalogItem save(CatalogItem catalogItem);

    CatalogItem update(CatalogItem catalogItem);
}