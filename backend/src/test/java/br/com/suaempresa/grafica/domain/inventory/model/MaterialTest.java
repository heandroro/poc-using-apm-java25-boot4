package br.com.suaempresa.grafica.domain.inventory.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class MaterialTest {

  private static final UUID ID = UUID.randomUUID();
  private static final OffsetDateTime NOW = OffsetDateTime.now();

  private Material activeMaterial() {
    return Material.create(
        ID, "MAT-001", "Papel A4", "resma", new BigDecimal("10"), new BigDecimal("25.00"), NOW);
  }

  @Nested
  class WhenCreating {

    @Test
    void should_create_material_with_zero_stock() {
      var material = activeMaterial();

      assertThat(material.id()).isEqualTo(ID);
      assertThat(material.sku()).isEqualTo("MAT-001");
      assertThat(material.name()).isEqualTo("Papel A4");
      assertThat(material.unit()).isEqualTo("resma");
      assertThat(material.currentStock()).isEqualByComparingTo(BigDecimal.ZERO);
      assertThat(material.minimumStock()).isEqualByComparingTo(new BigDecimal("10"));
      assertThat(material.averageCost()).isEqualByComparingTo(new BigDecimal("25.00"));
      assertThat(material.active()).isTrue();
    }

    @Test
    void should_throw_when_name_is_blank() {
      assertThatThrownBy(
              () -> Material.create(ID, null, "  ", "un", BigDecimal.ZERO, BigDecimal.ZERO, NOW))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessage("name must not be blank");
    }

    @Test
    void should_throw_when_unit_is_blank() {
      assertThatThrownBy(
              () ->
                  Material.create(ID, null, "Material", " ", BigDecimal.ZERO, BigDecimal.ZERO, NOW))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessage("unit must not be blank");
    }

    @Test
    void should_throw_when_minimum_stock_is_negative() {
      assertThatThrownBy(
              () ->
                  Material.create(
                      ID, null, "Material", "un", new BigDecimal("-1"), BigDecimal.ZERO, NOW))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessage("minimumStock must not be negative");
    }

    @Test
    void should_throw_when_average_cost_is_negative() {
      assertThatThrownBy(
              () ->
                  Material.create(
                      ID, null, "Material", "un", BigDecimal.ZERO, new BigDecimal("-5"), NOW))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessage("averageCost must not be negative");
    }

    @Test
    void should_normalize_blank_sku_to_null() {
      var material =
          Material.create(ID, "  ", "Material", "un", BigDecimal.ZERO, BigDecimal.ZERO, NOW);
      assertThat(material.sku()).isNull();
    }
  }

  @Nested
  class WhenUpdatingDetails {

    @Test
    void should_return_updated_material() {
      var material = activeMaterial();
      var later = NOW.plusHours(1);

      var updated =
          material.updateDetails(
              "MAT-002",
              "Papel Couché",
              "folha",
              new BigDecimal("5"),
              new BigDecimal("30.00"),
              later);

      assertThat(updated.sku()).isEqualTo("MAT-002");
      assertThat(updated.name()).isEqualTo("Papel Couché");
      assertThat(updated.unit()).isEqualTo("folha");
      assertThat(updated.updatedAt()).isEqualTo(later);
      // stock should be preserved
      assertThat(updated.currentStock()).isEqualByComparingTo(BigDecimal.ZERO);
    }
  }

  @Nested
  class WhenApplyingMovement {

    @Test
    void should_increase_stock_on_in_movement() {
      var material = activeMaterial();

      material.applyMovement(
          InventoryMovementType.IN,
          new BigDecimal("20"),
          new BigDecimal("24.00"),
          NOW.plusMinutes(1));

      assertThat(material.currentStock()).isEqualByComparingTo(new BigDecimal("20"));
      assertThat(material.averageCost()).isEqualByComparingTo(new BigDecimal("24.00"));
    }

    @Test
    void should_decrease_stock_on_out_movement() {
      var material =
          Material.restore(
              ID,
              "MAT-001",
              "Papel A4",
              "resma",
              new BigDecimal("50"),
              new BigDecimal("10"),
              new BigDecimal("25.00"),
              true,
              NOW,
              NOW);

      material.applyMovement(
          InventoryMovementType.OUT, new BigDecimal("10"), null, NOW.plusMinutes(1));

      assertThat(material.currentStock()).isEqualByComparingTo(new BigDecimal("40"));
    }

    @Test
    void should_throw_when_out_exceeds_stock() {
      var material = activeMaterial(); // currentStock = 0

      assertThatThrownBy(
              () ->
                  material.applyMovement(
                      InventoryMovementType.OUT, new BigDecimal("5"), null, NOW.plusMinutes(1)))
          .isInstanceOf(IllegalStateException.class)
          .hasMessage("inventory movement would result in negative stock");
    }

    @Test
    void should_decrease_stock_on_reservation() {
      var material =
          Material.restore(
              ID,
              null,
              "Material",
              "un",
              new BigDecimal("100"),
              BigDecimal.ZERO,
              BigDecimal.ZERO,
              true,
              NOW,
              NOW);

      material.applyMovement(
          InventoryMovementType.RESERVATION, new BigDecimal("30"), null, NOW.plusMinutes(1));

      assertThat(material.currentStock()).isEqualByComparingTo(new BigDecimal("70"));
    }

    @Test
    void should_increase_stock_on_release() {
      var material = activeMaterial();

      material.applyMovement(
          InventoryMovementType.RELEASE, new BigDecimal("15"), null, NOW.plusMinutes(1));

      assertThat(material.currentStock()).isEqualByComparingTo(new BigDecimal("15"));
    }

    @Test
    void should_not_update_average_cost_on_out_movement() {
      var material =
          Material.restore(
              ID,
              null,
              "Material",
              "un",
              new BigDecimal("50"),
              BigDecimal.ZERO,
              new BigDecimal("25.00"),
              true,
              NOW,
              NOW);

      material.applyMovement(
          InventoryMovementType.OUT,
          new BigDecimal("10"),
          new BigDecimal("99.99"),
          NOW.plusMinutes(1));

      assertThat(material.averageCost()).isEqualByComparingTo(new BigDecimal("25.00"));
    }
  }

  @Nested
  class WhenRestoring {

    @Test
    void should_restore_with_all_fields() {
      var material =
          Material.restore(
              ID,
              "SKU",
              "Name",
              "un",
              new BigDecimal("50"),
              new BigDecimal("10"),
              new BigDecimal("20.00"),
              false,
              NOW.minusDays(1),
              NOW);

      assertThat(material.active()).isFalse();
      assertThat(material.currentStock()).isEqualByComparingTo(new BigDecimal("50"));
    }
  }
}
