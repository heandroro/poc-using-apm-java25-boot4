package br.com.suaempresa.grafica.application.customer.usecase;

import org.springframework.stereotype.Component;
import br.com.suaempresa.grafica.application.customer.dto.UpdateCustomerAddressCommand;
import br.com.suaempresa.grafica.domain.customer.model.CustomerAddress;
import br.com.suaempresa.grafica.domain.customer.port.CustomerAddressRepository;
import br.com.suaempresa.grafica.domain.customer.port.CustomerRepository;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.NoSuchElementException;
import java.util.Objects;

@Component
public final class UpdateCustomerAddressUseCase {

    private final CustomerRepository customerRepository;
    private final CustomerAddressRepository customerAddressRepository;
    private final Clock clock;

    public UpdateCustomerAddressUseCase(
            CustomerRepository customerRepository,
            CustomerAddressRepository customerAddressRepository,
            Clock clock) {
        this.customerRepository = Objects.requireNonNull(customerRepository, "customerRepository must not be null");
        this.customerAddressRepository = Objects.requireNonNull(customerAddressRepository, "customerAddressRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public CustomerAddress execute(UpdateCustomerAddressCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        customerRepository.findById(command.customerId())
                .orElseThrow(() -> new NoSuchElementException("customer not found"));

        var existingAddress = customerAddressRepository.findById(command.addressId())
                .orElseThrow(() -> new NoSuchElementException("customer address not found"));
        if (!existingAddress.customerId().equals(command.customerId())) {
            throw new NoSuchElementException("customer address not found");
        }

        if (command.primary()) {
            customerAddressRepository.clearPrimaryFlag(command.customerId());
        }

        var updatedAddress = existingAddress.update(
                command.label(),
                command.street(),
                command.number(),
                command.complement(),
                command.district(),
                command.city(),
                command.state(),
                command.zipCode(),
                command.primary(),
                OffsetDateTime.now(clock));
        return customerAddressRepository.update(updatedAddress);
    }
}