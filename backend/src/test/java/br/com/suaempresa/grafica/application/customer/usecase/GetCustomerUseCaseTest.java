package br.com.suaempresa.grafica.application.customer.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.domain.customer.model.Customer;
import br.com.suaempresa.grafica.domain.customer.model.CustomerType;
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
class GetCustomerUseCaseTest {

    @Mock
    private CustomerRepository customerRepository;

    @Test
    void should_return_customer_when_found() {
        var customerId = UUID.randomUUID();
        var customer = Customer.create(customerId, CustomerType.COMPANY, "Alpha", null, null, OffsetDateTime.now());
        given(customerRepository.findById(customerId)).willReturn(Optional.of(customer));
        var useCase = new GetCustomerUseCase(customerRepository);

        var result = useCase.execute(customerId);

        assertThat(result.id()).isEqualTo(customerId);
        assertThat(result.name()).isEqualTo("Alpha");
    }

    @Test
    void should_throw_when_customer_not_found() {
        var customerId = UUID.randomUUID();
        given(customerRepository.findById(customerId)).willReturn(Optional.empty());
        var useCase = new GetCustomerUseCase(customerRepository);

        assertThatThrownBy(() -> useCase.execute(customerId))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessage("customer not found");
    }
}
