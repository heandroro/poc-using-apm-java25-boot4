package br.com.suaempresa.grafica.application.finance.usecase;

import br.com.suaempresa.grafica.domain.finance.model.Receivable;
import br.com.suaempresa.grafica.domain.finance.port.ReceivableRepository;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class GetReceivableUseCase {

    private final ReceivableRepository receivableRepository;

    public GetReceivableUseCase(ReceivableRepository receivableRepository) {
        this.receivableRepository = Objects.requireNonNull(receivableRepository, "receivableRepository must not be null");
    }

    public Receivable execute(UUID receivableId) {
        Objects.requireNonNull(receivableId, "receivableId must not be null");
        return receivableRepository.findById(receivableId)
                .orElseThrow(() -> new NoSuchElementException("receivable not found"));
    }
}