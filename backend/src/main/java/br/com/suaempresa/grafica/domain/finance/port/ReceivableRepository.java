package br.com.suaempresa.grafica.domain.finance.port;

import br.com.suaempresa.grafica.domain.finance.model.Receivable;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReceivableRepository {

    Optional<Receivable> findById(UUID id);

    List<Receivable> findAll();

    List<Receivable> findByOrderId(UUID orderId);

    List<Receivable> saveAll(List<Receivable> receivables);

    Receivable update(Receivable receivable);
}