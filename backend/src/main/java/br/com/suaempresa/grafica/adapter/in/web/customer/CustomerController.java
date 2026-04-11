package br.com.suaempresa.grafica.adapter.in.web.customer;

import br.com.suaempresa.grafica.application.customer.dto.CreateCustomerCommand;
import br.com.suaempresa.grafica.application.customer.dto.CreateCustomerAddressCommand;
import br.com.suaempresa.grafica.application.customer.dto.UpdateCustomerCommand;
import br.com.suaempresa.grafica.application.customer.dto.UpdateCustomerAddressCommand;
import br.com.suaempresa.grafica.application.customer.usecase.ActivateCustomerUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.CreateCustomerUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.CreateCustomerAddressUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.DeactivateCustomerUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.DeleteCustomerAddressUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.GetCustomerUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.ListCustomersUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.ListCustomerAddressesUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.UpdateCustomerUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.UpdateCustomerAddressUseCase;
import br.com.suaempresa.grafica.domain.customer.model.CustomerAddress;
import br.com.suaempresa.grafica.domain.customer.model.Customer;
import br.com.suaempresa.grafica.domain.customer.model.CustomerType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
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
    private final CreateCustomerAddressUseCase createCustomerAddressUseCase;
    private final UpdateCustomerAddressUseCase updateCustomerAddressUseCase;
    private final DeleteCustomerAddressUseCase deleteCustomerAddressUseCase;
    private final ListCustomerAddressesUseCase listCustomerAddressesUseCase;

    public CustomerController(
            CreateCustomerUseCase createCustomerUseCase,
            GetCustomerUseCase getCustomerUseCase,
            ListCustomersUseCase listCustomersUseCase,
            UpdateCustomerUseCase updateCustomerUseCase,
            ActivateCustomerUseCase activateCustomerUseCase,
            DeactivateCustomerUseCase deactivateCustomerUseCase,
            CreateCustomerAddressUseCase createCustomerAddressUseCase,
            UpdateCustomerAddressUseCase updateCustomerAddressUseCase,
            DeleteCustomerAddressUseCase deleteCustomerAddressUseCase,
            ListCustomerAddressesUseCase listCustomerAddressesUseCase) {
        this.createCustomerUseCase = createCustomerUseCase;
        this.getCustomerUseCase = getCustomerUseCase;
        this.listCustomersUseCase = listCustomersUseCase;
        this.updateCustomerUseCase = updateCustomerUseCase;
        this.activateCustomerUseCase = activateCustomerUseCase;
        this.deactivateCustomerUseCase = deactivateCustomerUseCase;
        this.createCustomerAddressUseCase = createCustomerAddressUseCase;
        this.updateCustomerAddressUseCase = updateCustomerAddressUseCase;
        this.deleteCustomerAddressUseCase = deleteCustomerAddressUseCase;
        this.listCustomerAddressesUseCase = listCustomerAddressesUseCase;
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

    @PostMapping("/{customerId}/addresses")
    ResponseEntity<CustomerAddressResponse> createAddress(
            @PathVariable UUID customerId,
            @Valid @RequestBody CreateCustomerAddressRequest request) {
        var address = createCustomerAddressUseCase.execute(new CreateCustomerAddressCommand(
                customerId,
                request.label(),
                request.street(),
                request.number(),
                request.complement(),
                request.district(),
                request.city(),
                request.state(),
                request.zipCode(),
                request.primary()));
        return ResponseEntity.created(URI.create("/api/customers/" + customerId + "/addresses/" + address.id()))
                .body(CustomerAddressResponse.from(address));
    }

    @GetMapping("/{customerId}/addresses")
    List<CustomerAddressResponse> listAddresses(@PathVariable UUID customerId) {
        return listCustomerAddressesUseCase.execute(customerId).stream().map(CustomerAddressResponse::from).toList();
    }

    @PutMapping("/{customerId}/addresses/{addressId}")
    CustomerAddressResponse updateAddress(
            @PathVariable UUID customerId,
            @PathVariable UUID addressId,
            @Valid @RequestBody UpdateCustomerAddressRequest request) {
        return CustomerAddressResponse.from(updateCustomerAddressUseCase.execute(new UpdateCustomerAddressCommand(
                customerId,
                addressId,
                request.label(),
                request.street(),
                request.number(),
                request.complement(),
                request.district(),
                request.city(),
                request.state(),
                request.zipCode(),
                request.primary())));
    }

    @DeleteMapping("/{customerId}/addresses/{addressId}")
    @org.springframework.web.bind.annotation.ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteAddress(@PathVariable UUID customerId, @PathVariable UUID addressId) {
        deleteCustomerAddressUseCase.execute(customerId, addressId);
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

    public record CreateCustomerAddressRequest(
            @NotBlank String label,
            @NotBlank String street,
            @NotBlank String number,
            String complement,
            @NotBlank String district,
            @NotBlank String city,
            @NotBlank String state,
            @NotBlank String zipCode,
            boolean primary) {
    }

    public record UpdateCustomerAddressRequest(
            @NotBlank String label,
            @NotBlank String street,
            @NotBlank String number,
            String complement,
            @NotBlank String district,
            @NotBlank String city,
            @NotBlank String state,
            @NotBlank String zipCode,
            boolean primary) {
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

    public record CustomerAddressResponse(
            UUID id,
            UUID customerId,
            String label,
            String street,
            String number,
            String complement,
            String district,
            String city,
            String state,
            String zipCode,
            boolean primary,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt) {

        static CustomerAddressResponse from(CustomerAddress customerAddress) {
            return new CustomerAddressResponse(
                    customerAddress.id(),
                    customerAddress.customerId(),
                    customerAddress.label(),
                    customerAddress.street(),
                    customerAddress.number(),
                    customerAddress.complement().orElse(null),
                    customerAddress.district(),
                    customerAddress.city(),
                    customerAddress.state(),
                    customerAddress.zipCode(),
                    customerAddress.primary(),
                    customerAddress.createdAt(),
                    customerAddress.updatedAt());
        }
    }
}