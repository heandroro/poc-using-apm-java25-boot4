package br.com.suaempresa.grafica.application.finance.usecase;

import br.com.suaempresa.grafica.application.finance.dto.CreateReceivablesCommand;
import br.com.suaempresa.grafica.domain.finance.model.Receivable;
import br.com.suaempresa.grafica.domain.finance.port.ReceivableRepository;
import br.com.suaempresa.grafica.domain.order.port.OrderRepository;
import br.com.suaempresa.grafica.domain.shared.Money;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CreateReceivablesForOrderUseCase {

    private final ReceivableRepository receivableRepository;
    private final OrderRepository orderRepository;
    private final Clock clock;

    public CreateReceivablesForOrderUseCase(
            ReceivableRepository receivableRepository,
            OrderRepository orderRepository,
            Clock clock) {
        this.receivableRepository = Objects.requireNonNull(receivableRepository, "receivableRepository must not be null");
        this.orderRepository = Objects.requireNonNull(orderRepository, "orderRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Transactional
    public java.util.List<Receivable> execute(CreateReceivablesCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        if (command.installments() == null || command.installments().isEmpty()) {
            throw new IllegalArgumentException("installments must not be empty");
        }

        var order = orderRepository.findById(command.orderId())
                .orElseThrow(() -> new NoSuchElementException("order not found"));
        if (!receivableRepository.findByOrderId(order.id()).isEmpty()) {
            throw new IllegalStateException("order already has receivables");
        }

        var seenInstallments = new HashSet<Integer>();
        var total = Money.zero();
        for (var installment : command.installments()) {
            Objects.requireNonNull(installment, "installment must not be null");
            if (!seenInstallments.add(installment.installmentNumber())) {
                throw new IllegalArgumentException("duplicated installment number");
            }
            total = total.add(new Money(installment.amount()));
        }

        if (total.amount().compareTo(order.totalAmount().amount()) != 0) {
            throw new IllegalArgumentException("installment total must match order total amount");
        }

        var now = OffsetDateTime.now(clock);
        var issueDate = command.issueDate() == null ? now.toLocalDate() : command.issueDate();
        var receivables = command.installments().stream()
                .map(installment -> Receivable.create(
                        UUID.randomUUID(),
                        order.id(),
                        installment.installmentNumber(),
                        issueDate,
                        installment.dueDate(),
                        new Money(installment.amount()),
                        command.notes(),
                        now))
                .toList();
        return receivableRepository.saveAll(receivables);
    }
}