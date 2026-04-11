package br.com.suaempresa.grafica.domain.production.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ProductionJobTest {

    private static final UUID ID = UUID.randomUUID();
    private static final UUID ORDER_ID = UUID.randomUUID();
    private static final OffsetDateTime NOW = OffsetDateTime.now();

    private ProductionJobItem pendingItem() {
        return new ProductionJobItem(
                UUID.randomUUID(), UUID.randomUUID(),
                ProductionJobItemStatus.PENDING,
                BigDecimal.TEN, BigDecimal.ZERO, null);
    }

    private ProductionJobItem doneItem() {
        return new ProductionJobItem(
                UUID.randomUUID(), UUID.randomUUID(),
                ProductionJobItemStatus.DONE,
                BigDecimal.TEN, BigDecimal.TEN, null);
    }

    private ProductionJob pendingJob() {
        return ProductionJob.create(ID, ORDER_ID, NOW.plusDays(1), NOW.plusDays(5), "Notas", NOW, List.of(pendingItem()));
    }

    private ProductionJob startedJob() {
        return pendingJob().start(NOW.plusMinutes(1));
    }

    @Nested
    class WhenCreating {

        @Test
        void should_create_pending_job_when_valid_data() {
            var job = pendingJob();

            assertThat(job.id()).isEqualTo(ID);
            assertThat(job.orderId()).isEqualTo(ORDER_ID);
            assertThat(job.status()).isEqualTo(ProductionJobStatus.PENDING);
            assertThat(job.items()).hasSize(1);
            assertThat(job.notes()).isEqualTo("Notas");
        }

        @Test
        void should_throw_when_items_are_empty() {
            assertThatThrownBy(() -> ProductionJob.create(
                    ID, ORDER_ID, NOW, NOW.plusDays(1), null, NOW, List.of()))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("production job must contain at least one item");
        }

        @Test
        void should_normalize_blank_notes_to_null() {
            var job = ProductionJob.create(ID, ORDER_ID, null, null, "  ", NOW, List.of(pendingItem()));
            assertThat(job.notes()).isNull();
        }
    }

    @Nested
    class WhenStarting {

        @Test
        void should_start_pending_job() {
            var job = pendingJob();
            var later = NOW.plusMinutes(10);

            var started = job.start(later);

            assertThat(started.status()).isEqualTo(ProductionJobStatus.STARTED);
            assertThat(started.startedAt()).isEqualTo(later);
        }

        @Test
        void should_resume_paused_job_keeping_original_start_time() {
            var job = startedJob();
            var paused = job.pause(NOW.plusMinutes(5));
            var resumed = paused.start(NOW.plusMinutes(10));

            assertThat(resumed.status()).isEqualTo(ProductionJobStatus.STARTED);
            assertThat(resumed.startedAt()).isEqualTo(NOW.plusMinutes(1)); // original startedAt
        }

        @Test
        void should_throw_when_already_started() {
            var job = startedJob();

            assertThatThrownBy(() -> job.start(NOW.plusMinutes(5)))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("production job cannot be started in current status");
        }
    }

    @Nested
    class WhenPausing {

        @Test
        void should_pause_started_job() {
            var job = startedJob();
            var later = NOW.plusMinutes(15);

            var paused = job.pause(later);

            assertThat(paused.status()).isEqualTo(ProductionJobStatus.PAUSED);
        }

        @Test
        void should_throw_when_not_started() {
            var job = pendingJob();

            assertThatThrownBy(() -> job.pause(NOW.plusMinutes(1)))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("only started production jobs can be paused");
        }
    }

    @Nested
    class WhenFinishing {

        @Test
        void should_finish_when_all_items_done() {
            var item = doneItem();
            var job = ProductionJob.create(ID, ORDER_ID, null, null, null, NOW, List.of(item));
            var started = job.start(NOW.plusMinutes(1));
            var later = NOW.plusMinutes(30);

            var finished = started.finish(later);

            assertThat(finished.status()).isEqualTo(ProductionJobStatus.FINISHED);
            assertThat(finished.finishedAt()).isEqualTo(later);
        }

        @Test
        void should_throw_when_not_all_items_done() {
            var job = startedJob(); // has a PENDING item

            assertThatThrownBy(() -> job.finish(NOW.plusMinutes(30)))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("production job cannot be finished before all items are done");
        }

        @Test
        void should_throw_when_pending_status() {
            var job = pendingJob();

            assertThatThrownBy(() -> job.finish(NOW.plusMinutes(5)))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("only active production jobs can be finished");
        }
    }

    @Nested
    class WhenRegisteringProgress {

        @Test
        void should_register_progress_on_item_when_started() {
            var itemId = UUID.randomUUID();
            var item = new ProductionJobItem(
                    itemId, UUID.randomUUID(),
                    ProductionJobItemStatus.PENDING,
                    BigDecimal.TEN, BigDecimal.ZERO, null);
            var job = ProductionJob.create(ID, ORDER_ID, null, null, null, NOW, List.of(item));
            var started = job.start(NOW.plusMinutes(1));

            var updated = started.registerProgress(itemId, new BigDecimal("5"), "Halfway", NOW.plusMinutes(10));

            assertThat(updated.items().getFirst().status()).isEqualTo(ProductionJobItemStatus.IN_PROGRESS);
            assertThat(updated.items().getFirst().quantityDone()).isEqualByComparingTo(new BigDecimal("5"));
        }

        @Test
        void should_throw_when_not_started() {
            var job = pendingJob();

            assertThatThrownBy(() -> job.registerProgress(
                    UUID.randomUUID(), BigDecimal.ONE, null, NOW.plusMinutes(1)))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("production job must be started before receiving progress");
        }

        @Test
        void should_throw_when_item_not_found() {
            var job = startedJob();

            assertThatThrownBy(() -> job.registerProgress(
                    UUID.randomUUID(), BigDecimal.ONE, null, NOW.plusMinutes(5)))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("production job item not found");
        }
    }

    @Nested
    class WhenRestoring {

        @Test
        void should_restore_with_all_fields() {
            var startedAt = NOW.minusDays(1);
            var finishedAt = NOW;
            var job = ProductionJob.restore(
                    ID, ORDER_ID, ProductionJobStatus.FINISHED,
                    NOW.minusDays(2), NOW.plusDays(1), startedAt, finishedAt,
                    "Done", NOW.minusDays(3), NOW, List.of(doneItem()));

            assertThat(job.status()).isEqualTo(ProductionJobStatus.FINISHED);
            assertThat(job.startedAt()).isEqualTo(startedAt);
            assertThat(job.finishedAt()).isEqualTo(finishedAt);
        }
    }
}
