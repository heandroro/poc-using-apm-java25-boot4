package br.com.suaempresa.grafica.domain.customer.port;

import br.com.suaempresa.grafica.domain.customer.model.Customer;
import br.com.suaempresa.grafica.domain.shared.DocumentNumber;
import java.util.Optional;

public interface CustomerRepository {

    Optional<Customer> findByDocumentNumber(DocumentNumber documentNumber);

    Customer save(Customer customer);
}