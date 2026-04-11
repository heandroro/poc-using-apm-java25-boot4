package br.com.suaempresa.grafica.application.finance.usecase;

import br.com.suaempresa.grafica.application.finance.dto.RegisterReceivablePaymentCommand;
import br.com.suaempresa.grafica.domain.finance.model.Receivable;
import br.com.suaempresa.grafica.domain.finance.port.ReceivableRepository;
import br.com.suaempresa.grafica.domain.shared.Money;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.NoSuchElementException;
import java.util.Objects;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class RegisterReceivablePaymentUseCase {

    private final ReceivableRepository receivableRepository;
    private final Clock clock;

    public RegisterReceivablePaymentUseCase(ReceivableRepository receivableRepository, Clock clock) {
        this.receivableRepository = Objects.requireNonNull(receivableRepository, "receivableRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Transactional
    public Receivable execute(RegisterReceivablePaymentCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        var receivable = receivableRepository.findById(command.receivableId())
                .orElseThrow(() -> new NoSuchElementException("receivable not found"));

        var now = OffsetDateTime.now(clock);
        var paymentTimestamp = command.paidAt() == null ? now : command.paidAt();
        var updated = receivable.registerPayment(
                new Money(command.amountPaid()),
                paymentTimestamp,
                command.paymentMethod(),
                command.notes(),
                now);
        return receivableRepository.update(updated);
    }
}