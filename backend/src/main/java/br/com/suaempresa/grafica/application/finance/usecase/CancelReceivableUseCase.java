package br.com.suaempresa.grafica.application.finance.usecase;

import br.com.suaempresa.grafica.domain.finance.model.Receivable;
import br.com.suaempresa.grafica.domain.finance.port.ReceivableRepository;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CancelReceivableUseCase {

    private final ReceivableRepository receivableRepository;
    private final Clock clock;

    public CancelReceivableUseCase(ReceivableRepository receivableRepository, Clock clock) {
        this.receivableRepository = Objects.requireNonNull(receivableRepository, "receivableRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Transactional
    public Receivable execute(UUID receivableId) {
        Objects.requireNonNull(receivableId, "receivableId must not be null");
        var receivable = receivableRepository.findById(receivableId)
                .orElseThrow(() -> new NoSuchElementException("receivable not found"));
        return receivableRepository.update(receivable.cancel(OffsetDateTime.now(clock)));
    }
}