package br.com.suaempresa.grafica.application.production.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.domain.production.model.ProductionJob;
import br.com.suaempresa.grafica.domain.production.model.ProductionJobItem;
import br.com.suaempresa.grafica.domain.production.model.ProductionJobItemStatus;
import br.com.suaempresa.grafica.domain.production.port.ProductionJobRepository;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GetProductionJobUseCaseTest {

  @Mock private ProductionJobRepository productionJobRepository;

  @Test
  void should_return_production_job_when_found() {
    var jobId = UUID.randomUUID();
    var job =
        ProductionJob.create(
            jobId,
            UUID.randomUUID(),
            OffsetDateTime.now(),
            OffsetDateTime.now().plusDays(1),
            null,
            OffsetDateTime.now(),
            List.of(
                new ProductionJobItem(
                    UUID.randomUUID(),
                    UUID.randomUUID(),
                    ProductionJobItemStatus.PENDING,
                    BigDecimal.ONE,
                    BigDecimal.ZERO,
                    null)));
    given(productionJobRepository.findById(jobId)).willReturn(Optional.of(job));
    var useCase = new GetProductionJobUseCase(productionJobRepository);

    var result = useCase.execute(jobId);

    assertThat(result.id()).isEqualTo(jobId);
  }

  @Test
  void should_throw_when_production_job_not_found() {
    var jobId = UUID.randomUUID();
    given(productionJobRepository.findById(jobId)).willReturn(Optional.empty());
    var useCase = new GetProductionJobUseCase(productionJobRepository);

    assertThatThrownBy(() -> useCase.execute(jobId))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("production job not found");
  }
}
