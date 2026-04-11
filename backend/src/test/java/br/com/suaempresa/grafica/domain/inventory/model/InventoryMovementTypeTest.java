package br.com.suaempresa.grafica.domain.inventory.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class InventoryMovementTypeTest {

    @Test
    void should_add_quantity_when_type_is_in() {
        var result = InventoryMovementType.IN.apply(BigDecimal.valueOf(10), BigDecimal.valueOf(5));

        assertThat(result).isEqualByComparingTo(BigDecimal.valueOf(15));
    }

    @Test
    void should_subtract_quantity_when_type_is_out() {
        var result = InventoryMovementType.OUT.apply(BigDecimal.valueOf(10), BigDecimal.valueOf(3));

        assertThat(result).isEqualByComparingTo(BigDecimal.valueOf(7));
    }

    @Test
    void should_add_quantity_when_type_is_release() {
        var result = InventoryMovementType.RELEASE.apply(BigDecimal.valueOf(10), BigDecimal.valueOf(5));

        assertThat(result).isEqualByComparingTo(BigDecimal.valueOf(15));
    }

    @Test
    void should_subtract_quantity_when_type_is_reservation() {
        var result = InventoryMovementType.RESERVATION.apply(BigDecimal.valueOf(10), BigDecimal.valueOf(3));

        assertThat(result).isEqualByComparingTo(BigDecimal.valueOf(7));
    }

    @Test
    void should_throw_exception_when_type_is_adjustment() {
        assertThatThrownBy(() -> InventoryMovementType.ADJUSTMENT.apply(BigDecimal.TEN, BigDecimal.ONE))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
