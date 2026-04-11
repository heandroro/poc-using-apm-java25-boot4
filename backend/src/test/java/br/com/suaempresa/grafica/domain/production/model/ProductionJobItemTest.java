package br.com.suaempresa.grafica.domain.production.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ProductionJobItemTest {

  @Nested
  class WhenCreating {

    @Test
    void should_create_production_job_item_when_valid_data() {
      var item =
          new ProductionJobItem(
              UUID.randomUUID(),
              UUID.randomUUID(),
              ProductionJobItemStatus.PENDING,
              BigDecimal.TEN,
              BigDecimal.ZERO,
              null);

      assertThat(item.status()).isEqualTo(ProductionJobItemStatus.PENDING);
      assertThat(item.quantityPlanned()).isEqualTo(BigDecimal.TEN);
    }

    @Test
    void should_throw_exception_when_quantity_planned_is_zero() {
      assertThatThrownBy(
              () ->
                  new ProductionJobItem(
                      UUID.randomUUID(),
                      UUID.randomUUID(),
                      ProductionJobItemStatus.PENDING,
                      BigDecimal.ZERO,
                      BigDecimal.ZERO,
                      null))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessage("quantityPlanned must be greater than zero");
    }

    @Test
    void should_throw_exception_when_quantity_done_is_negative() {
      assertThatThrownBy(
              () ->
                  new ProductionJobItem(
                      UUID.randomUUID(),
                      UUID.randomUUID(),
                      ProductionJobItemStatus.PENDING,
                      BigDecimal.TEN,
                      BigDecimal.valueOf(-1),
                      null))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessage("quantityDone must not be negative");
    }

    @Test
    void should_normalize_blank_notes_to_null() {
      var item =
          new ProductionJobItem(
              UUID.randomUUID(),
              UUID.randomUUID(),
              ProductionJobItemStatus.PENDING,
              BigDecimal.TEN,
              BigDecimal.ZERO,
              "   ");

      assertThat(item.notes()).isNull();
    }
  }

  @Nested
  class WhenRegisteringProgress {

    @Test
    void should_register_progress_and_stay_in_progress_when_partial() {
      var item =
          new ProductionJobItem(
              UUID.randomUUID(),
              UUID.randomUUID(),
              ProductionJobItemStatus.PENDING,
              BigDecimal.TEN,
              BigDecimal.ZERO,
              null);

      var updated = item.registerProgress(BigDecimal.valueOf(3), "partial");

      assertThat(updated.status()).isEqualTo(ProductionJobItemStatus.IN_PROGRESS);
      assertThat(updated.quantityDone()).isEqualByComparingTo(BigDecimal.valueOf(3));
    }

    @Test
    void should_transition_to_done_when_progress_reaches_planned() {
      var item =
          new ProductionJobItem(
              UUID.randomUUID(),
              UUID.randomUUID(),
              ProductionJobItemStatus.IN_PROGRESS,
              BigDecimal.TEN,
              BigDecimal.valueOf(7),
              null);

      var updated = item.registerProgress(BigDecimal.valueOf(3), null);

      assertThat(updated.status()).isEqualTo(ProductionJobItemStatus.DONE);
      assertThat(updated.quantityDone()).isEqualByComparingTo(BigDecimal.TEN);
    }

    @Test
    void should_throw_exception_when_progress_exceeds_planned_quantity() {
      var item =
          new ProductionJobItem(
              UUID.randomUUID(),
              UUID.randomUUID(),
              ProductionJobItemStatus.PENDING,
              BigDecimal.TEN,
              BigDecimal.ZERO,
              null);

      assertThatThrownBy(() -> item.registerProgress(BigDecimal.valueOf(11), null))
          .isInstanceOf(IllegalStateException.class)
          .hasMessage("production progress exceeds planned quantity");
    }

    @Test
    void should_throw_exception_when_registering_progress_on_done_item() {
      var item =
          new ProductionJobItem(
              UUID.randomUUID(),
              UUID.randomUUID(),
              ProductionJobItemStatus.DONE,
              BigDecimal.TEN,
              BigDecimal.TEN,
              null);

      assertThatThrownBy(() -> item.registerProgress(BigDecimal.ONE, null))
          .isInstanceOf(IllegalStateException.class)
          .hasMessage("production job item cannot receive progress in current status");
    }

    @Test
    void should_throw_exception_when_registering_progress_on_cancelled_item() {
      var item =
          new ProductionJobItem(
              UUID.randomUUID(),
              UUID.randomUUID(),
              ProductionJobItemStatus.CANCELLED,
              BigDecimal.TEN,
              BigDecimal.ZERO,
              null);

      assertThatThrownBy(() -> item.registerProgress(BigDecimal.ONE, null))
          .isInstanceOf(IllegalStateException.class)
          .hasMessage("production job item cannot receive progress in current status");
    }

    @Test
    void should_throw_exception_when_progress_quantity_is_zero() {
      var item =
          new ProductionJobItem(
              UUID.randomUUID(),
              UUID.randomUUID(),
              ProductionJobItemStatus.PENDING,
              BigDecimal.TEN,
              BigDecimal.ZERO,
              null);

      assertThatThrownBy(() -> item.registerProgress(BigDecimal.ZERO, null))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessage("quantity must be greater than zero");
    }
  }
}
