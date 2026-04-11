package br.com.suaempresa.grafica.application.finance.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.domain.finance.model.Receivable;
import br.com.suaempresa.grafica.domain.finance.port.ReceivableRepository;
import br.com.suaempresa.grafica.domain.shared.Money;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ListReceivablesUseCaseTest {

  @Mock private ReceivableRepository receivableRepository;

  @Test
  void should_return_all_receivables_when_order_id_is_null() {
    var receivable =
        Receivable.create(
            UUID.randomUUID(),
            UUID.randomUUID(),
            1,
            LocalDate.of(2026, 4, 10),
            LocalDate.of(2026, 5, 10),
            Money.of("100.00"),
            null,
            OffsetDateTime.now());
    given(receivableRepository.findAll()).willReturn(List.of(receivable));
    var useCase = new ListReceivablesUseCase(receivableRepository);

    var result = useCase.execute(null);

    assertThat(result).hasSize(1);
  }

  @Test
  void should_return_receivables_by_order_id() {
    var orderId = UUID.randomUUID();
    var receivable =
        Receivable.create(
            UUID.randomUUID(),
            orderId,
            1,
            LocalDate.of(2026, 4, 10),
            LocalDate.of(2026, 5, 10),
            Money.of("100.00"),
            null,
            OffsetDateTime.now());
    given(receivableRepository.findByOrderId(orderId)).willReturn(List.of(receivable));
    var useCase = new ListReceivablesUseCase(receivableRepository);

    var result = useCase.execute(orderId);

    assertThat(result).hasSize(1);
    assertThat(result.getFirst().orderId()).isEqualTo(orderId);
  }
}
