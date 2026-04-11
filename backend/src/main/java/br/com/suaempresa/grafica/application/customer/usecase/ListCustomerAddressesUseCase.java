package br.com.suaempresa.grafica.application.customer.usecase;

import org.springframework.stereotype.Component;
import br.com.suaempresa.grafica.domain.customer.model.CustomerAddress;
import br.com.suaempresa.grafica.domain.customer.port.CustomerAddressRepository;
import br.com.suaempresa.grafica.domain.customer.port.CustomerRepository;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;

@Component
public final class ListCustomerAddressesUseCase {

    private final CustomerRepository customerRepository;
    private final CustomerAddressRepository customerAddressRepository;

    public ListCustomerAddressesUseCase(
            CustomerRepository customerRepository,
            CustomerAddressRepository customerAddressRepository) {
        this.customerRepository = Objects.requireNonNull(customerRepository, "customerRepository must not be null");
        this.customerAddressRepository = Objects.requireNonNull(customerAddressRepository, "customerAddressRepository must not be null");
    }

    public List<CustomerAddress> execute(UUID customerId) {
        Objects.requireNonNull(customerId, "customerId must not be null");
        customerRepository.findById(customerId)
                .orElseThrow(() -> new NoSuchElementException("customer not found"));
        return customerAddressRepository.findByCustomerId(customerId);
    }
}