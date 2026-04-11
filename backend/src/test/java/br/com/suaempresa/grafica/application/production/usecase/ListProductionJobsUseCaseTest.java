package br.com.suaempresa.grafica.application.production.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.domain.production.model.ProductionJob;
import br.com.suaempresa.grafica.domain.production.model.ProductionJobItem;
import br.com.suaempresa.grafica.domain.production.model.ProductionJobItemStatus;
import br.com.suaempresa.grafica.domain.production.port.ProductionJobRepository;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ListProductionJobsUseCaseTest {

  @Mock private ProductionJobRepository productionJobRepository;

  @Test
  void should_return_all_production_jobs() {
    var job =
        ProductionJob.create(
            UUID.randomUUID(),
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
    given(productionJobRepository.findAll()).willReturn(List.of(job));
    var useCase = new ListProductionJobsUseCase(productionJobRepository);

    var result = useCase.execute();

    assertThat(result).hasSize(1);
  }

  @Test
  void should_return_empty_list_when_no_jobs() {
    given(productionJobRepository.findAll()).willReturn(List.of());
    var useCase = new ListProductionJobsUseCase(productionJobRepository);

    var result = useCase.execute();

    assertThat(result).isEmpty();
  }
}
