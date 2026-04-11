package br.com.suaempresa.grafica.application.customer.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.domain.customer.model.Customer;
import br.com.suaempresa.grafica.domain.customer.model.CustomerType;
import br.com.suaempresa.grafica.domain.customer.port.CustomerRepository;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ListCustomersUseCaseTest {

    @Mock
    private CustomerRepository customerRepository;

    @Test
    void should_return_all_customers() {
        var c1 = Customer.create(UUID.randomUUID(), CustomerType.COMPANY, "A", null, null, OffsetDateTime.now());
        var c2 = Customer.create(UUID.randomUUID(), CustomerType.PERSON, "B", null, null, OffsetDateTime.now());
        given(customerRepository.findAll()).willReturn(List.of(c1, c2));
        var useCase = new ListCustomersUseCase(customerRepository);

        var result = useCase.execute();

        assertThat(result).hasSize(2);
    }

    @Test
    void should_return_empty_list_when_no_customers() {
        given(customerRepository.findAll()).willReturn(List.of());
        var useCase = new ListCustomersUseCase(customerRepository);

        assertThat(useCase.execute()).isEmpty();
    }
}
