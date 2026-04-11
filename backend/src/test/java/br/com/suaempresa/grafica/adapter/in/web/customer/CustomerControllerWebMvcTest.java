package br.com.suaempresa.grafica.adapter.in.web.customer;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.suaempresa.grafica.adapter.in.web.ApiExceptionHandler;
import br.com.suaempresa.grafica.application.customer.usecase.ActivateCustomerUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.CreateCustomerAddressUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.CreateCustomerUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.DeactivateCustomerUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.DeleteCustomerAddressUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.GetCustomerUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.ListCustomerAddressesUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.ListCustomersUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.UpdateCustomerAddressUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.UpdateCustomerUseCase;
import br.com.suaempresa.grafica.domain.customer.model.Customer;
import br.com.suaempresa.grafica.domain.customer.model.CustomerType;
import br.com.suaempresa.grafica.domain.shared.DocumentNumber;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

@ExtendWith(MockitoExtension.class)
class CustomerControllerWebMvcTest {

    private MockMvc mockMvc;

        private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

        @Mock
    private CreateCustomerUseCase createCustomerUseCase;

        @Mock
    private GetCustomerUseCase getCustomerUseCase;

        @Mock
    private ListCustomersUseCase listCustomersUseCase;

        @Mock
    private UpdateCustomerUseCase updateCustomerUseCase;

        @Mock
    private ActivateCustomerUseCase activateCustomerUseCase;

        @Mock
    private DeactivateCustomerUseCase deactivateCustomerUseCase;

        @Mock
    private CreateCustomerAddressUseCase createCustomerAddressUseCase;

        @Mock
    private UpdateCustomerAddressUseCase updateCustomerAddressUseCase;

        @Mock
    private DeleteCustomerAddressUseCase deleteCustomerAddressUseCase;

        @Mock
    private ListCustomerAddressesUseCase listCustomerAddressesUseCase;

        @BeforeEach
        void setUp() {
                var validator = new LocalValidatorFactoryBean();
                validator.afterPropertiesSet();

                mockMvc = MockMvcBuilders.standaloneSetup(new CustomerController(
                                                createCustomerUseCase,
                                                getCustomerUseCase,
                                                listCustomersUseCase,
                                                updateCustomerUseCase,
                                                activateCustomerUseCase,
                                                deactivateCustomerUseCase,
                                                createCustomerAddressUseCase,
                                                updateCustomerAddressUseCase,
                                                deleteCustomerAddressUseCase,
                                                listCustomerAddressesUseCase))
                                .setControllerAdvice(new ApiExceptionHandler())
                                .setValidator(validator)
                                .build();
        }

    @Test
    void should_create_customer_when_payload_is_valid() throws Exception {
        var customerId = UUID.randomUUID();
        var now = OffsetDateTime.parse("2026-04-11T10:15:30Z");
        var customer = Customer.create(
                customerId,
                CustomerType.COMPANY,
                "Grafica Teste",
                "GT",
                new DocumentNumber("12345678000199"),
                now);
        given(createCustomerUseCase.execute(org.mockito.ArgumentMatchers.any())).willReturn(customer);

        var payload = objectMapper.writeValueAsString(new CustomerController.CreateCustomerRequest(
                CustomerType.COMPANY,
                "Grafica Teste",
                "GT",
                "12345678000199"));

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/customers/" + customerId))
                .andExpect(jsonPath("$.id").value(customerId.toString()))
                .andExpect(jsonPath("$.name").value("Grafica Teste"));
    }

    @Test
    void should_return_problem_detail_when_customer_is_not_found() throws Exception {
        var customerId = UUID.randomUUID();
        given(getCustomerUseCase.execute(customerId)).willThrow(new java.util.NoSuchElementException("customer not found"));

        mockMvc.perform(get("/api/customers/{customerId}", customerId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("customer not found"))
                .andExpect(jsonPath("$.type").value("https://api.grafica.local/errors/404"));
    }

    @Test
    void should_return_problem_detail_when_payload_is_invalid() throws Exception {
        var payload = objectMapper.writeValueAsString(new CustomerController.CreateCustomerRequest(
                CustomerType.COMPANY,
                "",
                "GT",
                "12345678000199"));

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("name must not be blank"))
                .andExpect(jsonPath("$.type").value("https://api.grafica.local/errors/400"));
    }
}