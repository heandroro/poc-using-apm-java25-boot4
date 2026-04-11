package br.com.suaempresa.grafica.application.customer.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import br.com.suaempresa.grafica.application.customer.dto.UpdateCustomerCommand;
import br.com.suaempresa.grafica.domain.customer.model.Customer;
import br.com.suaempresa.grafica.domain.customer.model.CustomerType;
import br.com.suaempresa.grafica.domain.customer.port.CustomerRepository;
import br.com.suaempresa.grafica.domain.shared.DocumentNumber;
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
class UpdateCustomerUseCaseTest {

  @Mock private CustomerRepository customerRepository;

  private static final Clock FIXED_CLOCK =
      Clock.fixed(Instant.parse("2026-04-10T22:00:00Z"), ZoneOffset.UTC);

  @Test
  void should_update_customer_when_valid_data() {
    var customerId = UUID.randomUUID();
    var existing =
        Customer.create(
            customerId,
            CustomerType.COMPANY,
            "Original",
            null,
            null,
            OffsetDateTime.now(FIXED_CLOCK));
    var command =
        new UpdateCustomerCommand(customerId, CustomerType.PERSON, "Updated", "Trade", null);
    given(customerRepository.findById(customerId)).willReturn(Optional.of(existing));
    given(customerRepository.update(any(Customer.class))).willAnswer(inv -> inv.getArgument(0));
    var useCase = new UpdateCustomerUseCase(customerRepository, FIXED_CLOCK);

    var result = useCase.execute(command);

    assertThat(result.name()).isEqualTo("Updated");
    assertThat(result.type()).isEqualTo(CustomerType.PERSON);
    verify(customerRepository).update(any(Customer.class));
  }

  @Test
  void should_throw_when_customer_not_found() {
    var command =
        new UpdateCustomerCommand(UUID.randomUUID(), CustomerType.COMPANY, "X", null, null);
    given(customerRepository.findById(command.customerId())).willReturn(Optional.empty());
    var useCase = new UpdateCustomerUseCase(customerRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("customer not found");
  }

  @Test
  void should_throw_when_document_already_exists_for_another_customer() {
    var customerId = UUID.randomUUID();
    var existing =
        Customer.create(
            customerId, CustomerType.COMPANY, "A", null, null, OffsetDateTime.now(FIXED_CLOCK));
    var other =
        Customer.create(
            UUID.randomUUID(),
            CustomerType.COMPANY,
            "B",
            null,
            new DocumentNumber("12345678000199"),
            OffsetDateTime.now(FIXED_CLOCK));
    var command =
        new UpdateCustomerCommand(customerId, CustomerType.COMPANY, "A", null, "12345678000199");
    given(customerRepository.findById(customerId)).willReturn(Optional.of(existing));
    given(customerRepository.findByDocumentNumber(any(DocumentNumber.class)))
        .willReturn(Optional.of(other));
    var useCase = new UpdateCustomerUseCase(customerRepository, FIXED_CLOCK);

    assertThatThrownBy(() -> useCase.execute(command))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("customer document already exists");
  }
}
