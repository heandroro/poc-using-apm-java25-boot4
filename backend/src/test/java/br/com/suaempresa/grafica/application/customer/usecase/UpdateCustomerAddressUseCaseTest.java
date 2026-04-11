package br.com.suaempresa.grafica.application.customer.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import br.com.suaempresa.grafica.application.customer.dto.UpdateCustomerAddressCommand;
import br.com.suaempresa.grafica.domain.customer.model.Customer;
import br.com.suaempresa.grafica.domain.customer.model.CustomerAddress;
import br.com.suaempresa.grafica.domain.customer.model.CustomerType;
import br.com.suaempresa.grafica.domain.customer.port.CustomerAddressRepository;
import br.com.suaempresa.grafica.domain.customer.port.CustomerRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UpdateCustomerAddressUseCaseTest {

  @Mock private CustomerRepository customerRepository;
  @Mock private CustomerAddressRepository customerAddressRepository;

  private static final Clock FIXED_CLOCK =
      Clock.fixed(Instant.parse("2026-04-10T22:00:00Z"), ZoneOffset.UTC);

  @Test
  void should_update_address_when_valid() {
    var customerId = UUID.randomUUID();
    var addressId = UUID.randomUUID();
    var customer =
        Customer.create(
            customerId, CustomerType.COMPANY, "C", null, null, OffsetDateTime.now(FIXED_CLOCK));
    var address =
        CustomerAddress.create(
            addressId,
            customerId,
            "Old",
            "Rua A",
            "1",
            null,
            "Centro",
            "SP",
            "SP",
            "01000000",
            false,
            OffsetDateTime.now(FIXED_CLOCK));
    given(customerRepository.findById(customerId)).willReturn(Optional.of(customer));
    given(customerAddressRepository.findById(addressId)).willReturn(Optional.of(address));
    given(customerAddressRepository.update(any(CustomerAddress.class)))
        .willAnswer(inv -> inv.getArgument(0));
    var command =
        new UpdateCustomerAddressCommand(
            customerId,
            addressId,
            "New",
            "Rua B",
            "2",
            null,
            "Jardim",
            "Camp",
            "SP",
            "13000000",
            false);
    var useCase =
        new UpdateCustomerAddressUseCase(
            customerRepository, customerAddressRepository, FIXED_CLOCK);

    var result = useCase.execute(command);

    assertThat(result.label()).isEqualTo("New");
    verify(customerAddressRepository).update(any(CustomerAddress.class));
  }

  @Test
  void should_throw_when_address_not_found() {
    var customerId = UUID.randomUUID();
    var customer =
        Customer.create(
            customerId, CustomerType.COMPANY, "C", null, null, OffsetDateTime.now(FIXED_CLOCK));
    given(customerRepository.findById(customerId)).willReturn(Optional.of(customer));
    given(customerAddressRepository.findById(any(UUID.class))).willReturn(Optional.empty());
    var command =
        new UpdateCustomerAddressCommand(
            customerId, UUID.randomUUID(), "X", "R", "1", null, "D", "C", "SP", "01000", false);
    var useCase =
        new UpdateCustomerAddressUseCase(
            customerRepository, customerAddressRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command)).isInstanceOf(NoSuchElementException.class);
  }
}
