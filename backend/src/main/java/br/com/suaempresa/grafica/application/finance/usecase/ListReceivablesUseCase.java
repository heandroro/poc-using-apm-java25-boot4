package br.com.suaempresa.grafica.application.finance.usecase;

import br.com.suaempresa.grafica.domain.finance.model.Receivable;
import br.com.suaempresa.grafica.domain.finance.port.ReceivableRepository;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class ListReceivablesUseCase {

    private final ReceivableRepository receivableRepository;

    public ListReceivablesUseCase(ReceivableRepository receivableRepository) {
        this.receivableRepository = Objects.requireNonNull(receivableRepository, "receivableRepository must not be null");
    }

    public List<Receivable> execute(UUID orderId) {
        if (orderId == null) {
            return receivableRepository.findAll();
        }
        return receivableRepository.findByOrderId(orderId);
    }
}