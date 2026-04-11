package br.com.suaempresa.grafica.application.customer.usecase;

import br.com.suaempresa.grafica.application.customer.dto.UpdateCustomerCommand;
import br.com.suaempresa.grafica.domain.customer.model.Customer;
import br.com.suaempresa.grafica.domain.customer.port.CustomerRepository;
import br.com.suaempresa.grafica.domain.shared.DocumentNumber;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.NoSuchElementException;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
public final class UpdateCustomerUseCase {

  private final CustomerRepository customerRepository;
  private final Clock clock;

  public UpdateCustomerUseCase(CustomerRepository customerRepository, Clock clock) {
    this.customerRepository =
        Objects.requireNonNull(customerRepository, "customerRepository must not be null");
    this.clock = Objects.requireNonNull(clock, "clock must not be null");
  }

  public Customer execute(UpdateCustomerCommand command) {
    Objects.requireNonNull(command, "command must not be null");
    var existingCustomer =
        customerRepository
            .findById(command.customerId())
            .orElseThrow(() -> new NoSuchElementException("customer not found"));

    var documentNumber = toDocumentNumber(command.document());
    documentNumber.ifPresent(
        document ->
            customerRepository
                .findByDocumentNumber(document)
                .filter(found -> !found.id().equals(existingCustomer.id()))
                .ifPresent(
                    found -> {
                      throw new IllegalStateException("customer document already exists");
                    }));

    var updated =
        existingCustomer.update(
            command.type(),
            command.name(),
            command.tradeName(),
            documentNumber.orElse(null),
            OffsetDateTime.now(clock));
    return customerRepository.update(updated);
  }

  private java.util.Optional<DocumentNumber> toDocumentNumber(String document) {
    if (document == null || document.isBlank()) {
      return java.util.Optional.empty();
    }
    return java.util.Optional.of(new DocumentNumber(document));
  }
}
