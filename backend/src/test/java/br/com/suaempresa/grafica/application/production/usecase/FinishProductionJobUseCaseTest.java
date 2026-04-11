package br.com.suaempresa.grafica.application.production.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.domain.production.model.ProductionJob;
import br.com.suaempresa.grafica.domain.production.model.ProductionJobItem;
import br.com.suaempresa.grafica.domain.production.model.ProductionJobItemStatus;
import br.com.suaempresa.grafica.domain.production.model.ProductionJobStatus;
import br.com.suaempresa.grafica.domain.production.port.ProductionJobRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FinishProductionJobUseCaseTest {

  @Mock private ProductionJobRepository productionJobRepository;

  private static final Clock FIXED_CLOCK =
      Clock.fixed(Instant.parse("2026-04-10T22:00:00Z"), ZoneOffset.UTC);

  @Test
  void should_finish_job_when_all_items_done() {
    var now = OffsetDateTime.now(FIXED_CLOCK);
    var items =
        List.of(
            new ProductionJobItem(
                UUID.randomUUID(),
                UUID.randomUUID(),
                ProductionJobItemStatus.DONE,
                BigDecimal.ONE,
                BigDecimal.ONE,
                null));
    var job =
        ProductionJob.restore(
            UUID.randomUUID(),
            UUID.randomUUID(),
            ProductionJobStatus.STARTED,
            now,
            now.plusDays(1),
            now,
            null,
            null,
            now,
            now,
            items);
    given(productionJobRepository.findById(job.id())).willReturn(Optional.of(job));
    given(productionJobRepository.update(any(ProductionJob.class)))
        .willAnswer(inv -> inv.getArgument(0));
    var useCase = new FinishProductionJobUseCase(productionJobRepository, FIXED_CLOCK);

    var result = useCase.execute(job.id());

    assertThat(result.status()).isEqualTo(ProductionJobStatus.FINISHED);
  }

  @Test
  void should_throw_when_job_not_found() {
    var jobId = UUID.randomUUID();
    given(productionJobRepository.findById(jobId)).willReturn(Optional.empty());
    var useCase = new FinishProductionJobUseCase(productionJobRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(jobId))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("production job not found");
  }
}
