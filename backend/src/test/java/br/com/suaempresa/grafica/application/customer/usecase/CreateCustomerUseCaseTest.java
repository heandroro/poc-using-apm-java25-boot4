package br.com.suaempresa.grafica.application.customer.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import br.com.suaempresa.grafica.application.customer.dto.CreateCustomerCommand;
import br.com.suaempresa.grafica.domain.customer.model.Customer;
import br.com.suaempresa.grafica.domain.customer.model.CustomerType;
import br.com.suaempresa.grafica.domain.customer.port.CustomerRepository;
import br.com.suaempresa.grafica.domain.shared.DocumentNumber;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CreateCustomerUseCaseTest {

    @Mock
    private CustomerRepository customerRepository;

    @Test
    void should_create_customer_when_document_is_unique() {
        var command = new CreateCustomerCommand(CustomerType.COMPANY, "Grafica Alpha", "Alpha", "12.345.678/0001-99");
        given(customerRepository.findByDocumentNumber(any(DocumentNumber.class))).willReturn(Optional.empty());
        given(customerRepository.save(any(Customer.class))).willAnswer(invocation -> invocation.getArgument(0));
        var useCase = new CreateCustomerUseCase(customerRepository, fixedClock());

        var result = useCase.execute(command);

        assertThat(result.name()).isEqualTo("Grafica Alpha");
        assertThat(result.type()).isEqualTo(CustomerType.COMPANY);
        assertThat(result.documentNumber()).isPresent();
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void should_throw_exception_when_document_already_exists() {
        var command = new CreateCustomerCommand(CustomerType.COMPANY, "Grafica Alpha", "Alpha", "12.345.678/0001-99");
        given(customerRepository.findByDocumentNumber(any(DocumentNumber.class)))
                .willReturn(Optional.of(Customer.create(
                        java.util.UUID.randomUUID(),
                        CustomerType.COMPANY,
                        "Existente",
                        null,
                        new DocumentNumber("12345678000199"),
                        java.time.OffsetDateTime.now(fixedClock()))));
        var useCase = new CreateCustomerUseCase(customerRepository, fixedClock());

        assertThatThrownBy(() -> useCase.execute(command))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("customer document already exists");
    }

    private Clock fixedClock() {
        return Clock.fixed(Instant.parse("2026-04-10T22:00:00Z"), ZoneOffset.UTC);
    }
}