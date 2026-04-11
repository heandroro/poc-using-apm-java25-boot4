package br.com.suaempresa.grafica.application.customer.usecase;

import org.springframework.stereotype.Component;
import br.com.suaempresa.grafica.application.customer.dto.CreateCustomerCommand;
import br.com.suaempresa.grafica.domain.customer.model.Customer;
import br.com.suaempresa.grafica.domain.customer.port.CustomerRepository;
import br.com.suaempresa.grafica.domain.shared.DocumentNumber;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

@Component
public final class CreateCustomerUseCase {

    private final CustomerRepository customerRepository;
    private final Clock clock;

    public CreateCustomerUseCase(CustomerRepository customerRepository, Clock clock) {
        this.customerRepository = Objects.requireNonNull(customerRepository, "customerRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public Customer execute(CreateCustomerCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        var documentNumber = toDocumentNumber(command.document());
        documentNumber.ifPresent(document -> customerRepository.findByDocumentNumber(document)
                .ifPresent(existing -> {
                    throw new IllegalStateException("customer document already exists");
                }));

        var now = OffsetDateTime.now(clock);
        var customer = Customer.create(
                UUID.randomUUID(),
                command.type(),
                command.name(),
                command.tradeName(),
                documentNumber.orElse(null),
                now);
        return customerRepository.save(customer);
    }

    private java.util.Optional<DocumentNumber> toDocumentNumber(String document) {
        if (document == null || document.isBlank()) {
            return java.util.Optional.empty();
        }
        return java.util.Optional.of(new DocumentNumber(document));
    }
}