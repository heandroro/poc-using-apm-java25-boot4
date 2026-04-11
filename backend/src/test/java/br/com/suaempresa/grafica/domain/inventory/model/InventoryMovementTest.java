package br.com.suaempresa.grafica.domain.inventory.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class InventoryMovementTest {

  private static final OffsetDateTime NOW = OffsetDateTime.now();

  @Test
  void should_create_movement_when_valid_data() {
    var movement =
        new InventoryMovement(
            UUID.randomUUID(),
            UUID.randomUUID(),
            InventoryMovementType.IN,
            BigDecimal.TEN,
            BigDecimal.ONE,
            "ORDER",
            UUID.randomUUID(),
            NOW,
            "note",
            NOW);

    assertThat(movement.type()).isEqualTo(InventoryMovementType.IN);
    assertThat(movement.quantity()).isEqualByComparingTo(BigDecimal.TEN);
  }

  @Test
  void should_throw_exception_when_quantity_is_zero() {
    assertThatThrownBy(
            () ->
                new InventoryMovement(
                    UUID.randomUUID(),
                    UUID.randomUUID(),
                    InventoryMovementType.IN,
                    BigDecimal.ZERO,
                    null,
                    null,
                    null,
                    NOW,
                    null,
                    NOW))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("quantity must be greater than zero");
  }

  @Test
  void should_throw_exception_when_unit_cost_is_negative() {
    assertThatThrownBy(
            () ->
                new InventoryMovement(
                    UUID.randomUUID(),
                    UUID.randomUUID(),
                    InventoryMovementType.IN,
                    BigDecimal.TEN,
                    BigDecimal.valueOf(-1),
                    null,
                    null,
                    NOW,
                    null,
                    NOW))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("unitCost must not be negative");
  }

  @Test
  void should_normalize_blank_notes_to_null() {
    var movement =
        new InventoryMovement(
            UUID.randomUUID(),
            UUID.randomUUID(),
            InventoryMovementType.IN,
            BigDecimal.TEN,
            null,
            null,
            null,
            NOW,
            "   ",
            NOW);

    assertThat(movement.notes()).isNull();
  }

  @Test
  void should_normalize_blank_reference_type_to_null() {
    var movement =
        new InventoryMovement(
            UUID.randomUUID(),
            UUID.randomUUID(),
            InventoryMovementType.IN,
            BigDecimal.TEN,
            null,
            "  ",
            null,
            NOW,
            null,
            NOW);

    assertThat(movement.referenceType()).isNull();
  }
}
