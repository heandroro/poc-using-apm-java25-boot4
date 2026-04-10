package br.com.suaempresa.grafica.adapter.in.web.customer;

import br.com.suaempresa.grafica.application.customer.dto.CreateCustomerCommand;
import br.com.suaempresa.grafica.application.customer.usecase.CreateCustomerUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.GetCustomerUseCase;
import br.com.suaempresa.grafica.domain.customer.model.Customer;
import br.com.suaempresa.grafica.domain.customer.model.CustomerType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CreateCustomerUseCase createCustomerUseCase;
    private final GetCustomerUseCase getCustomerUseCase;

    public CustomerController(
            CreateCustomerUseCase createCustomerUseCase,
            GetCustomerUseCase getCustomerUseCase) {
        this.createCustomerUseCase = createCustomerUseCase;
        this.getCustomerUseCase = getCustomerUseCase;
    }

    @PostMapping
    ResponseEntity<CustomerResponse> create(@Valid @RequestBody CreateCustomerRequest request) {
        var customer = createCustomerUseCase.execute(new CreateCustomerCommand(
                request.type(),
                request.name(),
                request.tradeName(),
                request.document()));
        return ResponseEntity
                .created(URI.create("/api/customers/" + customer.id()))
                .body(CustomerResponse.from(customer));
    }

    @GetMapping("/{customerId}")
    CustomerResponse getById(@PathVariable UUID customerId) {
        return CustomerResponse.from(getCustomerUseCase.execute(customerId));
    }

    public record CreateCustomerRequest(
            @NotNull CustomerType type,
            @NotBlank String name,
            String tradeName,
            String document) {
    }

    public record CustomerResponse(
            UUID id,
            CustomerType type,
            String name,
            String tradeName,
            String document,
            boolean active,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt) {

        static CustomerResponse from(Customer customer) {
            return new CustomerResponse(
                    customer.id(),
                    customer.type(),
                    customer.name(),
                    customer.tradeName().orElse(null),
                    customer.documentNumber().map(documentNumber -> documentNumber.value()).orElse(null),
                    customer.active(),
                    customer.createdAt(),
                    customer.updatedAt());
        }
    }
}