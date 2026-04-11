package br.com.suaempresa.grafica.application.customer.usecase;

import org.springframework.stereotype.Component;
import br.com.suaempresa.grafica.domain.customer.model.Customer;
import br.com.suaempresa.grafica.domain.customer.port.CustomerRepository;
import java.util.List;
import java.util.Objects;

@Component
public final class ListCustomersUseCase {

    private final CustomerRepository customerRepository;

    public ListCustomersUseCase(CustomerRepository customerRepository) {
        this.customerRepository = Objects.requireNonNull(customerRepository, "customerRepository must not be null");
    }

    public List<Customer> execute() {
        return customerRepository.findAll();
    }
}