package br.com.suaempresa.grafica.application.customer.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import br.com.suaempresa.grafica.application.customer.dto.CreateCustomerAddressCommand;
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
class CreateCustomerAddressUseCaseTest {

  @Mock private CustomerRepository customerRepository;
  @Mock private CustomerAddressRepository customerAddressRepository;

  private static final Clock FIXED_CLOCK =
      Clock.fixed(Instant.parse("2026-04-10T22:00:00Z"), ZoneOffset.UTC);

  @Test
  void should_create_address_when_customer_exists() {
    var customerId = UUID.randomUUID();
    var customer =
        Customer.create(
            customerId, CustomerType.COMPANY, "C", null, null, OffsetDateTime.now(FIXED_CLOCK));
    given(customerRepository.findById(customerId)).willReturn(Optional.of(customer));
    given(customerAddressRepository.save(any(CustomerAddress.class)))
        .willAnswer(inv -> inv.getArgument(0));
    var command =
        new CreateCustomerAddressCommand(
            customerId, "Sede", "Rua A", "100", null, "Centro", "SP City", "SP", "01000000", false);
    var useCase =
        new CreateCustomerAddressUseCase(
            customerRepository, customerAddressRepository, FIXED_CLOCK);

    var result = useCase.execute(command);

    assertThat(result.label()).isEqualTo("Sede");
    assertThat(result.customerId()).isEqualTo(customerId);
    verify(customerAddressRepository).save(any(CustomerAddress.class));
  }

  @Test
  void should_clear_primary_flag_when_new_address_is_primary() {
    var customerId = UUID.randomUUID();
    var customer =
        Customer.create(
            customerId, CustomerType.COMPANY, "C", null, null, OffsetDateTime.now(FIXED_CLOCK));
    given(customerRepository.findById(customerId)).willReturn(Optional.of(customer));
    given(customerAddressRepository.save(any(CustomerAddress.class)))
        .willAnswer(inv -> inv.getArgument(0));
    var command =
        new CreateCustomerAddressCommand(
            customerId, "Sede", "Rua A", "100", null, "Centro", "SP City", "SP", "01000000", true);
    var useCase =
        new CreateCustomerAddressUseCase(
            customerRepository, customerAddressRepository, FIXED_CLOCK);

    useCase.execute(command);

    verify(customerAddressRepository).clearPrimaryFlag(customerId);
  }

  @Test
  void should_throw_when_customer_not_found() {
    var command =
        new CreateCustomerAddressCommand(
            UUID.randomUUID(),
            "Sede",
            "Rua A",
            "100",
            null,
            "Centro",
            "SP City",
            "SP",
            "01000000",
            false);
    given(customerRepository.findById(command.customerId())).willReturn(Optional.empty());
    var useCase =
        new CreateCustomerAddressUseCase(
            customerRepository, customerAddressRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("customer not found");
  }
}
