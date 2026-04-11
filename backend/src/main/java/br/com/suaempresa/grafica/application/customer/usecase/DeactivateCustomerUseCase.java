package br.com.suaempresa.grafica.application.customer.usecase;

import org.springframework.stereotype.Component;
import br.com.suaempresa.grafica.domain.customer.model.Customer;
import br.com.suaempresa.grafica.domain.customer.port.CustomerRepository;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;

@Component
public final class DeactivateCustomerUseCase {

    private final CustomerRepository customerRepository;
    private final Clock clock;

    public DeactivateCustomerUseCase(CustomerRepository customerRepository, Clock clock) {
        this.customerRepository = Objects.requireNonNull(customerRepository, "customerRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public Customer execute(UUID customerId) {
        Objects.requireNonNull(customerId, "customerId must not be null");
        var customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new NoSuchElementException("customer not found"));
        customer.deactivate(OffsetDateTime.now(clock));
        return customerRepository.update(customer);
    }
}