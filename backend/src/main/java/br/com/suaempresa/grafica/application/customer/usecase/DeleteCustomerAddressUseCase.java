package br.com.suaempresa.grafica.application.customer.usecase;

import org.springframework.stereotype.Component;
import br.com.suaempresa.grafica.domain.customer.port.CustomerAddressRepository;
import br.com.suaempresa.grafica.domain.customer.port.CustomerRepository;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;

@Component
public final class DeleteCustomerAddressUseCase {

    private final CustomerRepository customerRepository;
    private final CustomerAddressRepository customerAddressRepository;

    public DeleteCustomerAddressUseCase(
            CustomerRepository customerRepository,
            CustomerAddressRepository customerAddressRepository) {
        this.customerRepository = Objects.requireNonNull(customerRepository, "customerRepository must not be null");
        this.customerAddressRepository = Objects.requireNonNull(customerAddressRepository, "customerAddressRepository must not be null");
    }

    public void execute(UUID customerId, UUID addressId) {
        Objects.requireNonNull(customerId, "customerId must not be null");
        Objects.requireNonNull(addressId, "addressId must not be null");

        customerRepository.findById(customerId)
                .orElseThrow(() -> new NoSuchElementException("customer not found"));
        var address = customerAddressRepository.findById(addressId)
                .orElseThrow(() -> new NoSuchElementException("customer address not found"));
        if (!address.customerId().equals(customerId)) {
            throw new NoSuchElementException("customer address not found");
        }

        customerAddressRepository.deleteById(addressId);
    }
}