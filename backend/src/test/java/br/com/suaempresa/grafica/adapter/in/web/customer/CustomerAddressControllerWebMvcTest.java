package br.com.suaempresa.grafica.adapter.in.web.customer;

import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.is;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.suaempresa.grafica.adapter.in.web.ApiExceptionHandler;
import br.com.suaempresa.grafica.application.customer.usecase.CreateCustomerAddressUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.DeleteCustomerAddressUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.ListCustomerAddressesUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.UpdateCustomerAddressUseCase;
import br.com.suaempresa.grafica.domain.customer.model.CustomerAddress;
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
class CustomerAddressControllerWebMvcTest {

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    private MockMvc mockMvc;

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

        mockMvc = MockMvcBuilders.standaloneSetup(new CustomerAddressController(
                        createCustomerAddressUseCase,
                        updateCustomerAddressUseCase,
                        deleteCustomerAddressUseCase,
                        listCustomerAddressesUseCase))
                .setControllerAdvice(new ApiExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void should_create_customer_address_when_payload_is_valid() throws Exception {
        var customerId = UUID.randomUUID();
        var addressId = UUID.randomUUID();
        var now = OffsetDateTime.parse("2026-04-11T10:15:30Z");
        var address = CustomerAddress.create(
                addressId,
                customerId,
                "Matriz",
                "Rua A",
                "100",
                "Sala 1",
                "Centro",
                "Sao Paulo",
                "SP",
                "01000-000",
                true,
                now);
        given(createCustomerAddressUseCase.execute(org.mockito.ArgumentMatchers.any())).willReturn(address);

        var payload = objectMapper.writeValueAsString(new CustomerAddressController.CreateCustomerAddressRequest(
                "Matriz",
                "Rua A",
                "100",
                "Sala 1",
                "Centro",
                "Sao Paulo",
                "SP",
                "01000-000",
                true));

        mockMvc.perform(post("/api/customers/{customerId}/addresses", customerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/customers/" + customerId + "/addresses/" + addressId))
                .andExpect(jsonPath("$.id").value(addressId.toString()))
                .andExpect(jsonPath("$.state").value("SP"));
    }

    @Test
    void should_return_problem_detail_when_customer_address_listing_fails() throws Exception {
        var customerId = UUID.randomUUID();
        given(listCustomerAddressesUseCase.execute(customerId))
                .willThrow(new java.util.NoSuchElementException("customer not found"));

        mockMvc.perform(get("/api/customers/{customerId}/addresses", customerId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("customer not found"))
                .andExpect(jsonPath("$.type").value("https://api.grafica.local/errors/404"));
    }

    @Test
    void should_return_problem_detail_when_payload_is_invalid() throws Exception {
        var customerId = UUID.randomUUID();
        var payload = objectMapper.writeValueAsString(new CustomerAddressController.CreateCustomerAddressRequest(
                "",
                "",
                "",
                null,
                "",
                "",
                "",
                "",
                false));

        mockMvc.perform(post("/api/customers/{customerId}/addresses", customerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(anyOf(
                        is("label must not be blank"),
                        is("street must not be blank"),
                        is("number must not be blank"),
                        is("district must not be blank"),
                        is("city must not be blank"),
                        is("state must not be blank"),
                        is("zipCode must not be blank"))))
                .andExpect(jsonPath("$.type").value("https://api.grafica.local/errors/400"));
    }
}