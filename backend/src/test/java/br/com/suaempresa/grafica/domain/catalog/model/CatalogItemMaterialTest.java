package br.com.suaempresa.grafica.domain.catalog.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CatalogItemMaterialTest {

  @Test
  void should_create_catalog_item_material_when_valid_data() {
    var material =
        new CatalogItemMaterial(
            UUID.randomUUID(),
            UUID.randomUUID(),
            UUID.randomUUID(),
            BigDecimal.TEN,
            OffsetDateTime.now());

    assertThat(material.defaultQuantity()).isEqualByComparingTo(BigDecimal.TEN);
  }

  @Test
  void should_throw_exception_when_default_quantity_is_zero() {
    assertThatThrownBy(
            () ->
                new CatalogItemMaterial(
                    UUID.randomUUID(),
                    UUID.randomUUID(),
                    UUID.randomUUID(),
                    BigDecimal.ZERO,
                    OffsetDateTime.now()))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("defaultQuantity must be greater than zero");
  }

  @Test
  void should_throw_exception_when_default_quantity_is_negative() {
    assertThatThrownBy(
            () ->
                new CatalogItemMaterial(
                    UUID.randomUUID(),
                    UUID.randomUUID(),
                    UUID.randomUUID(),
                    BigDecimal.valueOf(-1),
                    OffsetDateTime.now()))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("defaultQuantity must be greater than zero");
  }
}
