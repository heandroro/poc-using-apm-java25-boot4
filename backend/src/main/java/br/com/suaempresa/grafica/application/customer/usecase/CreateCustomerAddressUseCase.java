package br.com.suaempresa.grafica.application.customer.usecase;

import org.springframework.stereotype.Component;
import br.com.suaempresa.grafica.application.customer.dto.CreateCustomerAddressCommand;
import br.com.suaempresa.grafica.domain.customer.model.CustomerAddress;
import br.com.suaempresa.grafica.domain.customer.port.CustomerAddressRepository;
import br.com.suaempresa.grafica.domain.customer.port.CustomerRepository;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

@Component
public final class CreateCustomerAddressUseCase {

    private final CustomerRepository customerRepository;
    private final CustomerAddressRepository customerAddressRepository;
    private final Clock clock;

    public CreateCustomerAddressUseCase(
            CustomerRepository customerRepository,
            CustomerAddressRepository customerAddressRepository,
            Clock clock) {
        this.customerRepository = Objects.requireNonNull(customerRepository, "customerRepository must not be null");
        this.customerAddressRepository = Objects.requireNonNull(customerAddressRepository, "customerAddressRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public CustomerAddress execute(CreateCustomerAddressCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        customerRepository.findById(command.customerId())
                .orElseThrow(() -> new java.util.NoSuchElementException("customer not found"));

        if (command.primary()) {
            customerAddressRepository.clearPrimaryFlag(command.customerId());
        }

        var now = OffsetDateTime.now(clock);
        var customerAddress = CustomerAddress.create(
                UUID.randomUUID(),
                command.customerId(),
                command.label(),
                command.street(),
                command.number(),
                command.complement(),
                command.district(),
                command.city(),
                command.state(),
                command.zipCode(),
                command.primary(),
                now);
        return customerAddressRepository.save(customerAddress);
    }
}