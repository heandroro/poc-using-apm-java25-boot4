package br.com.suaempresa.grafica.application.finance.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.domain.finance.model.Receivable;
import br.com.suaempresa.grafica.domain.finance.port.ReceivableRepository;
import br.com.suaempresa.grafica.domain.shared.Money;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GetReceivableUseCaseTest {

  @Mock private ReceivableRepository receivableRepository;

  @Test
  void should_return_receivable_when_found() {
    var receivableId = UUID.randomUUID();
    var now = OffsetDateTime.now();
    var receivable =
        Receivable.create(
            receivableId,
            UUID.randomUUID(),
            1,
            LocalDate.of(2026, 4, 10),
            LocalDate.of(2026, 5, 10),
            Money.of("100.00"),
            null,
            now);
    given(receivableRepository.findById(receivableId)).willReturn(Optional.of(receivable));
    var useCase = new GetReceivableUseCase(receivableRepository);

    var result = useCase.execute(receivableId);

    assertThat(result.id()).isEqualTo(receivableId);
  }

  @Test
  void should_throw_when_receivable_not_found() {
    var receivableId = UUID.randomUUID();
    given(receivableRepository.findById(receivableId)).willReturn(Optional.empty());
    var useCase = new GetReceivableUseCase(receivableRepository);

    assertThatThrownBy(() -> useCase.execute(receivableId))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("receivable not found");
  }
}
