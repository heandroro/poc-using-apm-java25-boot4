package br.com.suaempresa.grafica.domain.customer.port;

import br.com.suaempresa.grafica.domain.customer.model.Customer;
import br.com.suaempresa.grafica.domain.shared.DocumentNumber;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomerRepository {

    Optional<Customer> findById(UUID id);

    Optional<Customer> findByDocumentNumber(DocumentNumber documentNumber);

    List<Customer> findAll();

    Customer save(Customer customer);

    Customer update(Customer customer);
}