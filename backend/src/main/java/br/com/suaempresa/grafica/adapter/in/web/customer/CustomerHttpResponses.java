package br.com.suaempresa.grafica.adapter.in.web.customer;

import br.com.suaempresa.grafica.domain.customer.model.Customer;
import br.com.suaempresa.grafica.domain.shared.DocumentNumber;
import java.util.List;

public final class CustomerHttpResponses {

  private CustomerHttpResponses() {}

  static CustomerController.CustomerResponse toCustomerResponse(Customer customer) {
    if (customer == null) {
      return null;
    }
    return new CustomerController.CustomerResponse(
        customer.id(),
        customer.type(),
        customer.name(),
        customer.tradeName().orElse(null),
        documentNumberToString(customer.documentNumber().orElse(null)),
        customer.active(),
        customer.createdAt(),
        customer.updatedAt());
  }

  static List<CustomerController.CustomerResponse> toCustomerResponses(List<Customer> customers) {
    return customers.stream().map(CustomerHttpResponses::toCustomerResponse).toList();
  }

  private static String documentNumberToString(DocumentNumber documentNumber) {
    return documentNumber == null ? null : documentNumber.value();
  }
}
