package br.com.suaempresa.grafica.adapter.in.web.customer;

import br.com.suaempresa.grafica.application.customer.dto.CreateCustomerCommand;
import br.com.suaempresa.grafica.application.customer.dto.UpdateCustomerCommand;
import br.com.suaempresa.grafica.application.customer.usecase.ActivateCustomerUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.CreateCustomerUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.DeactivateCustomerUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.GetCustomerUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.ListCustomersUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.UpdateCustomerUseCase;
import br.com.suaempresa.grafica.domain.customer.model.Customer;
import br.com.suaempresa.grafica.domain.customer.model.CustomerType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CreateCustomerUseCase createCustomerUseCase;
    private final GetCustomerUseCase getCustomerUseCase;
    private final ListCustomersUseCase listCustomersUseCase;
    private final UpdateCustomerUseCase updateCustomerUseCase;
    private final ActivateCustomerUseCase activateCustomerUseCase;
    private final DeactivateCustomerUseCase deactivateCustomerUseCase;

    public CustomerController(
            CreateCustomerUseCase createCustomerUseCase,
            GetCustomerUseCase getCustomerUseCase,
            ListCustomersUseCase listCustomersUseCase,
            UpdateCustomerUseCase updateCustomerUseCase,
            ActivateCustomerUseCase activateCustomerUseCase,
            DeactivateCustomerUseCase deactivateCustomerUseCase) {
        this.createCustomerUseCase = createCustomerUseCase;
        this.getCustomerUseCase = getCustomerUseCase;
        this.listCustomersUseCase = listCustomersUseCase;
        this.updateCustomerUseCase = updateCustomerUseCase;
        this.activateCustomerUseCase = activateCustomerUseCase;
        this.deactivateCustomerUseCase = deactivateCustomerUseCase;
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

    @GetMapping
    List<CustomerResponse> list() {
        return listCustomersUseCase.execute().stream().map(CustomerResponse::from).toList();
    }

    @GetMapping("/{customerId}")
    CustomerResponse getById(@PathVariable UUID customerId) {
        return CustomerResponse.from(getCustomerUseCase.execute(customerId));
    }

    @PutMapping("/{customerId}")
    CustomerResponse update(@PathVariable UUID customerId, @Valid @RequestBody UpdateCustomerRequest request) {
        return CustomerResponse.from(updateCustomerUseCase.execute(new UpdateCustomerCommand(
                customerId,
                request.type(),
                request.name(),
                request.tradeName(),
                request.document())));
    }

    @PatchMapping("/{customerId}/activate")
    CustomerResponse activate(@PathVariable UUID customerId) {
        return CustomerResponse.from(activateCustomerUseCase.execute(customerId));
    }

    @PatchMapping("/{customerId}/deactivate")
    CustomerResponse deactivate(@PathVariable UUID customerId) {
        return CustomerResponse.from(deactivateCustomerUseCase.execute(customerId));
    }

    public record CreateCustomerRequest(
            @NotNull CustomerType type,
            @NotBlank String name,
            String tradeName,
            String document) {
    }

        public record UpdateCustomerRequest(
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
                    customer.documentNumber().map(br.com.suaempresa.grafica.domain.shared.DocumentNumber::value).orElse(null),
                    customer.active(),
                    customer.createdAt(),
                    customer.updatedAt());
        }
    }
}