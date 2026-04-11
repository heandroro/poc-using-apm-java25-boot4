package br.com.suaempresa.grafica.adapter.in.web.catalog;

import br.com.suaempresa.grafica.application.catalog.dto.CatalogItemMaterialView;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItem;
import java.util.List;

public final class CatalogHttpResponses {

  private CatalogHttpResponses() {}

  static CatalogItemController.CatalogItemResponse toCatalogItemResponse(CatalogItem catalogItem) {
    if (catalogItem == null) {
      return null;
    }
    return new CatalogItemController.CatalogItemResponse(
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

  static List<CatalogItemController.CatalogItemResponse> toCatalogItemResponses(
      List<CatalogItem> catalogItems) {
    return catalogItems.stream().map(CatalogHttpResponses::toCatalogItemResponse).toList();
  }

  static CatalogItemMaterialController.CatalogItemMaterialResponse toCatalogItemMaterialResponse(
      CatalogItemMaterialView composition) {
    if (composition == null) {
      return null;
    }
    return new CatalogItemMaterialController.CatalogItemMaterialResponse(
        composition.id(),
        composition.catalogItemId(),
        composition.materialId(),
        composition.materialSku(),
        composition.materialName(),
        composition.materialUnit(),
        composition.defaultQuantity(),
        composition.createdAt());
  }

  static List<CatalogItemMaterialController.CatalogItemMaterialResponse>
      toCatalogItemMaterialResponses(List<CatalogItemMaterialView> compositions) {
    return compositions.stream().map(CatalogHttpResponses::toCatalogItemMaterialResponse).toList();
  }
}
