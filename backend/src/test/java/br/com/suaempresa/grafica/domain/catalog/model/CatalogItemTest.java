package br.com.suaempresa.grafica.domain.catalog.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class CatalogItemTest {

  private static final UUID ID = UUID.randomUUID();
  private static final OffsetDateTime NOW = OffsetDateTime.now();

  private CatalogItem activeCatalogItem() {
    return CatalogItem.create(
        ID,
        CatalogItemType.PRODUCT,
        "CAT-001",
        "Cartão de Visita",
        "Cartão 9x5 cm",
        "unidade",
        new BigDecimal("1.50"),
        3,
        NOW);
  }

  @Nested
  class WhenCreating {

    @Test
    void should_create_active_catalog_item_when_valid_data() {
      var item = activeCatalogItem();

      assertThat(item.id()).isEqualTo(ID);
      assertThat(item.type()).isEqualTo(CatalogItemType.PRODUCT);
      assertThat(item.sku()).isEqualTo("CAT-001");
      assertThat(item.name()).isEqualTo("Cartão de Visita");
      assertThat(item.description()).isEqualTo("Cartão 9x5 cm");
      assertThat(item.unit()).isEqualTo("unidade");
      assertThat(item.basePrice()).isEqualByComparingTo(new BigDecimal("1.50"));
      assertThat(item.productionLeadDays()).isEqualTo(3);
      assertThat(item.active()).isTrue();
    }

    @Test
    void should_throw_when_name_is_blank() {
      assertThatThrownBy(
              () ->
                  CatalogItem.create(
                      ID, CatalogItemType.SERVICE, null, " ", null, "un", BigDecimal.ZERO, 0, NOW))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessage("name must not be blank");
    }

    @Test
    void should_throw_when_unit_is_blank() {
      assertThatThrownBy(
              () ->
                  CatalogItem.create(
                      ID,
                      CatalogItemType.SERVICE,
                      null,
                      "Item",
                      null,
                      "  ",
                      BigDecimal.ZERO,
                      0,
                      NOW))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessage("unit must not be blank");
    }

    @Test
    void should_throw_when_base_price_is_negative() {
      assertThatThrownBy(
              () ->
                  CatalogItem.create(
                      ID,
                      CatalogItemType.PRODUCT,
                      null,
                      "Item",
                      null,
                      "un",
                      new BigDecimal("-1"),
                      0,
                      NOW))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessage("basePrice must not be negative");
    }

    @Test
    void should_throw_when_production_lead_days_is_negative() {
      assertThatThrownBy(
              () ->
                  CatalogItem.create(
                      ID,
                      CatalogItemType.PRODUCT,
                      null,
                      "Item",
                      null,
                      "un",
                      BigDecimal.ZERO,
                      -1,
                      NOW))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessage("productionLeadDays must not be negative");
    }

    @Test
    void should_normalize_blank_sku_to_null() {
      var item =
          CatalogItem.create(
              ID, CatalogItemType.PRODUCT, "  ", "Item", null, "un", BigDecimal.ZERO, 0, NOW);
      assertThat(item.sku()).isNull();
    }

    @Test
    void should_normalize_blank_description_to_null() {
      var item =
          CatalogItem.create(
              ID, CatalogItemType.PRODUCT, null, "Item", "  ", "un", BigDecimal.ZERO, 0, NOW);
      assertThat(item.description()).isNull();
    }
  }

  @Nested
  class WhenUpdating {

    @Test
    void should_return_updated_catalog_item() {
      var item = activeCatalogItem();
      var later = NOW.plusHours(1);

      var updated =
          item.update(
              CatalogItemType.SERVICE,
              "CAT-002",
              "Banner",
              "Banner 1x2m",
              "m²",
              new BigDecimal("50.00"),
              5,
              later);

      assertThat(updated.type()).isEqualTo(CatalogItemType.SERVICE);
      assertThat(updated.sku()).isEqualTo("CAT-002");
      assertThat(updated.name()).isEqualTo("Banner");
      assertThat(updated.basePrice()).isEqualByComparingTo(new BigDecimal("50.00"));
      assertThat(updated.productionLeadDays()).isEqualTo(5);
      assertThat(updated.active()).isTrue(); // preserved
    }
  }

  @Nested
  class WhenActivating {

    @Test
    void should_activate_inactive_item() {
      var item =
          CatalogItem.restore(
              ID,
              CatalogItemType.PRODUCT,
              null,
              "Item",
              null,
              "un",
              BigDecimal.ZERO,
              0,
              false,
              NOW.minusDays(1),
              NOW.minusDays(1));
      var later = NOW;

      var activated = item.activate(later);

      assertThat(activated.active()).isTrue();
      assertThat(activated.updatedAt()).isEqualTo(later);
    }

    @Test
    void should_throw_when_already_active() {
      var item = activeCatalogItem();

      assertThatThrownBy(() -> item.activate(NOW.plusMinutes(1)))
          .isInstanceOf(IllegalStateException.class)
          .hasMessage("catalog item is already active");
    }
  }

  @Nested
  class WhenDeactivating {

    @Test
    void should_deactivate_active_item() {
      var item = activeCatalogItem();
      var later = NOW.plusHours(1);

      var deactivated = item.deactivate(later);

      assertThat(deactivated.active()).isFalse();
      assertThat(deactivated.updatedAt()).isEqualTo(later);
    }

    @Test
    void should_throw_when_already_inactive() {
      var item =
          CatalogItem.restore(
              ID,
              CatalogItemType.PRODUCT,
              null,
              "Item",
              null,
              "un",
              BigDecimal.ZERO,
              0,
              false,
              NOW,
              NOW);

      assertThatThrownBy(() -> item.deactivate(NOW.plusMinutes(1)))
          .isInstanceOf(IllegalStateException.class)
          .hasMessage("catalog item is already inactive");
    }
  }

  @Nested
  class WhenRestoring {

    @Test
    void should_restore_with_all_fields() {
      var item =
          CatalogItem.restore(
              ID,
              CatalogItemType.SERVICE,
              "SKU-1",
              "Service",
              "Desc",
              "hora",
              new BigDecimal("100.00"),
              7,
              false,
              NOW.minusDays(5),
              NOW);

      assertThat(item.active()).isFalse();
      assertThat(item.productionLeadDays()).isEqualTo(7);
    }
  }
}
