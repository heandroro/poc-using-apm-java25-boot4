package br.com.suaempresa.grafica.adapter.in.web.catalog;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.suaempresa.grafica.application.catalog.dto.CatalogItemMaterialView;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItem;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItemType;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CatalogHttpResponsesTest {

  @Test
  void should_return_null_when_catalog_item_is_null() {
    assertThat(CatalogHttpResponses.toCatalogItemResponse(null)).isNull();
  }

  @Test
  void should_return_null_when_catalog_item_material_view_is_null() {
    assertThat(CatalogHttpResponses.toCatalogItemMaterialResponse(null)).isNull();
  }

  @Test
  void should_map_catalog_item_and_material_view_when_present() {
    var now = OffsetDateTime.parse("2026-04-11T12:00:00Z");
    var catalogItem =
        CatalogItem.create(
            UUID.randomUUID(),
            CatalogItemType.PRODUCT,
            "CAT-001",
            "Banner",
            "Banner premium",
            "UN",
            new BigDecimal("10.50"),
            2,
            now);
    var composition =
        new CatalogItemMaterialView(
            UUID.randomUUID(),
            catalogItem.id(),
            UUID.randomUUID(),
            "MAT-001",
            "Papel",
            "KG",
            new BigDecimal("1.250"),
            now);

    var catalogItemResponse = CatalogHttpResponses.toCatalogItemResponse(catalogItem);
    var materialResponse = CatalogHttpResponses.toCatalogItemMaterialResponse(composition);

    assertThat(catalogItemResponse).isNotNull();
    assertThat(catalogItemResponse.id()).isEqualTo(catalogItem.id());
    assertThat(catalogItemResponse.name()).isEqualTo("Banner");
    assertThat(materialResponse).isNotNull();
    assertThat(materialResponse.materialName()).isEqualTo("Papel");
    assertThat(materialResponse.defaultQuantity()).isEqualByComparingTo("1.250");
  }
}
