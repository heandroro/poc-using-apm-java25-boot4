package br.com.suaempresa.grafica.application.customer.usecase;

import br.com.suaempresa.grafica.domain.customer.model.Customer;
import br.com.suaempresa.grafica.domain.customer.port.CustomerRepository;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public final class GetCustomerUseCase {

  private final CustomerRepository customerRepository;

  public GetCustomerUseCase(CustomerRepository customerRepository) {
    this.customerRepository =
        Objects.requireNonNull(customerRepository, "customerRepository must not be null");
  }

  public Customer execute(UUID customerId) {
    Objects.requireNonNull(customerId, "customerId must not be null");
    return customerRepository
        .findById(customerId)
        .orElseThrow(() -> new NoSuchElementException("customer not found"));
  }
}
