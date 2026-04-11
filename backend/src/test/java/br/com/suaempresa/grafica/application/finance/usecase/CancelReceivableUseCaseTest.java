package br.com.suaempresa.grafica.application.finance.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.domain.finance.model.Receivable;
import br.com.suaempresa.grafica.domain.finance.model.ReceivableStatus;
import br.com.suaempresa.grafica.domain.finance.port.ReceivableRepository;
import br.com.suaempresa.grafica.domain.shared.Money;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CancelReceivableUseCaseTest {

  @Mock private ReceivableRepository receivableRepository;

  private static final Clock FIXED_CLOCK =
      Clock.fixed(Instant.parse("2026-04-10T22:00:00Z"), ZoneOffset.UTC);

  @Test
  void should_cancel_receivable_when_valid() {
    var receivableId = UUID.randomUUID();
    var now = OffsetDateTime.now(FIXED_CLOCK);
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
    given(receivableRepository.update(any(Receivable.class))).willAnswer(inv -> inv.getArgument(0));
    var useCase = new CancelReceivableUseCase(receivableRepository, FIXED_CLOCK);

    var result = useCase.execute(receivableId);

    assertThat(result.status()).isEqualTo(ReceivableStatus.CANCELLED);
  }

  @Test
  void should_throw_when_receivable_not_found() {
    var receivableId = UUID.randomUUID();
    given(receivableRepository.findById(receivableId)).willReturn(Optional.empty());
    var useCase = new CancelReceivableUseCase(receivableRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(receivableId))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("receivable not found");
  }
}
