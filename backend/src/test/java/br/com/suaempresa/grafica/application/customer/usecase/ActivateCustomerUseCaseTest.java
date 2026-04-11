package br.com.suaempresa.grafica.application.customer.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import br.com.suaempresa.grafica.domain.customer.model.Customer;
import br.com.suaempresa.grafica.domain.customer.model.CustomerType;
import br.com.suaempresa.grafica.domain.customer.port.CustomerRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ActivateCustomerUseCaseTest {

  @Mock private CustomerRepository customerRepository;

  private static final Clock FIXED_CLOCK =
      Clock.fixed(Instant.parse("2026-04-10T22:00:00Z"), ZoneOffset.UTC);

  @Test
  void should_activate_inactive_customer() {
    var customerId = UUID.randomUUID();
    var customer =
        Customer.create(
            customerId,
            CustomerType.COMPANY,
            "Customer",
            null,
            null,
            OffsetDateTime.now(FIXED_CLOCK));
    customer.deactivate(OffsetDateTime.now(FIXED_CLOCK));
    given(customerRepository.findById(customerId)).willReturn(Optional.of(customer));
    given(customerRepository.update(any(Customer.class))).willAnswer(inv -> inv.getArgument(0));
    var useCase = new ActivateCustomerUseCase(customerRepository, FIXED_CLOCK);

    var result = useCase.execute(customerId);

    assertThat(result.active()).isTrue();
    verify(customerRepository).update(any(Customer.class));
  }

  @Test
  void should_throw_when_already_active() {
    var customerId = UUID.randomUUID();
    var customer =
        Customer.create(
            customerId,
            CustomerType.COMPANY,
            "Active",
            null,
            null,
            OffsetDateTime.now(FIXED_CLOCK));
    given(customerRepository.findById(customerId)).willReturn(Optional.of(customer));
    var useCase = new ActivateCustomerUseCase(customerRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(customerId)).isInstanceOf(IllegalStateException.class);
  }
}
