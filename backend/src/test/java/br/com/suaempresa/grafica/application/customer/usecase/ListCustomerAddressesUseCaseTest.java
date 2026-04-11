package br.com.suaempresa.grafica.application.customer.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.domain.customer.model.Customer;
import br.com.suaempresa.grafica.domain.customer.model.CustomerAddress;
import br.com.suaempresa.grafica.domain.customer.model.CustomerType;
import br.com.suaempresa.grafica.domain.customer.port.CustomerAddressRepository;
import br.com.suaempresa.grafica.domain.customer.port.CustomerRepository;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ListCustomerAddressesUseCaseTest {

  @Mock private CustomerRepository customerRepository;
  @Mock private CustomerAddressRepository customerAddressRepository;

  private static final OffsetDateTime NOW = OffsetDateTime.now();

  @Test
  void should_return_addresses_when_customer_exists() {
    var customerId = UUID.randomUUID();
    var customer = Customer.create(customerId, CustomerType.COMPANY, "C", null, null, NOW);
    var addr =
        CustomerAddress.create(
            UUID.randomUUID(),
            customerId,
            "Sede",
            "Rua",
            "1",
            null,
            "D",
            "C",
            "SP",
            "01000",
            false,
            NOW);
    given(customerRepository.findById(customerId)).willReturn(Optional.of(customer));
    given(customerAddressRepository.findByCustomerId(customerId)).willReturn(List.of(addr));
    var useCase = new ListCustomerAddressesUseCase(customerRepository, customerAddressRepository);

    var result = useCase.execute(customerId);

    assertThat(result).hasSize(1);
  }

  @Test
  void should_throw_when_customer_not_found() {
    var customerId = UUID.randomUUID();
    given(customerRepository.findById(customerId)).willReturn(Optional.empty());
    var useCase = new ListCustomerAddressesUseCase(customerRepository, customerAddressRepository);

    assertThatThrownBy(() -> useCase.execute(customerId))
        .isInstanceOf(NoSuchElementException.class);
  }
}
