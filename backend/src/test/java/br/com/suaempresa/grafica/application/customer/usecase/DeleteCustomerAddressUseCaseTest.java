package br.com.suaempresa.grafica.application.customer.usecase;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import br.com.suaempresa.grafica.domain.customer.model.Customer;
import br.com.suaempresa.grafica.domain.customer.model.CustomerAddress;
import br.com.suaempresa.grafica.domain.customer.model.CustomerType;
import br.com.suaempresa.grafica.domain.customer.port.CustomerAddressRepository;
import br.com.suaempresa.grafica.domain.customer.port.CustomerRepository;
import java.time.OffsetDateTime;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DeleteCustomerAddressUseCaseTest {

  @Mock private CustomerRepository customerRepository;
  @Mock private CustomerAddressRepository customerAddressRepository;

  private static final OffsetDateTime NOW = OffsetDateTime.now();

  @Test
  void should_delete_address_when_belongs_to_customer() {
    var customerId = UUID.randomUUID();
    var addressId = UUID.randomUUID();
    var customer = Customer.create(customerId, CustomerType.COMPANY, "C", null, null, NOW);
    var address =
        CustomerAddress.create(
            addressId,
            customerId,
            "Sede",
            "Rua A",
            "1",
            null,
            "Centro",
            "SP",
            "SP",
            "01000000",
            false,
            NOW);
    given(customerRepository.findById(customerId)).willReturn(Optional.of(customer));
    given(customerAddressRepository.findById(addressId)).willReturn(Optional.of(address));
    var useCase = new DeleteCustomerAddressUseCase(customerRepository, customerAddressRepository);

    useCase.execute(customerId, addressId);

    verify(customerAddressRepository).deleteById(addressId);
  }

  @Test
  void should_throw_when_address_belongs_to_different_customer() {
    var customerId = UUID.randomUUID();
    var addressId = UUID.randomUUID();
    var customer = Customer.create(customerId, CustomerType.COMPANY, "C", null, null, NOW);
    var address =
        CustomerAddress.create(
            addressId,
            UUID.randomUUID(),
            "X",
            "Rua",
            "1",
            null,
            "D",
            "C",
            "SP",
            "01000000",
            false,
            NOW);
    given(customerRepository.findById(customerId)).willReturn(Optional.of(customer));
    given(customerAddressRepository.findById(addressId)).willReturn(Optional.of(address));
    var useCase = new DeleteCustomerAddressUseCase(customerRepository, customerAddressRepository);

    assertThatThrownBy(() -> useCase.execute(customerId, addressId))
        .isInstanceOf(NoSuchElementException.class);
  }
}
