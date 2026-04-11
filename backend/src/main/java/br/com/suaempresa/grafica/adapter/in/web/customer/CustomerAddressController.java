package br.com.suaempresa.grafica.adapter.in.web.customer;

import br.com.suaempresa.grafica.application.customer.dto.CreateCustomerAddressCommand;
import br.com.suaempresa.grafica.application.customer.dto.UpdateCustomerAddressCommand;
import br.com.suaempresa.grafica.application.customer.usecase.CreateCustomerAddressUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.DeleteCustomerAddressUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.ListCustomerAddressesUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.UpdateCustomerAddressUseCase;
import br.com.suaempresa.grafica.domain.customer.model.CustomerAddress;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers/{customerId}/addresses")
public class CustomerAddressController {

    private final CreateCustomerAddressUseCase createCustomerAddressUseCase;
    private final UpdateCustomerAddressUseCase updateCustomerAddressUseCase;
    private final DeleteCustomerAddressUseCase deleteCustomerAddressUseCase;
    private final ListCustomerAddressesUseCase listCustomerAddressesUseCase;

    public CustomerAddressController(
            CreateCustomerAddressUseCase createCustomerAddressUseCase,
            UpdateCustomerAddressUseCase updateCustomerAddressUseCase,
            DeleteCustomerAddressUseCase deleteCustomerAddressUseCase,
            ListCustomerAddressesUseCase listCustomerAddressesUseCase) {
        this.createCustomerAddressUseCase = createCustomerAddressUseCase;
        this.updateCustomerAddressUseCase = updateCustomerAddressUseCase;
        this.deleteCustomerAddressUseCase = deleteCustomerAddressUseCase;
        this.listCustomerAddressesUseCase = listCustomerAddressesUseCase;
    }

    @PostMapping
    ResponseEntity<CustomerAddressResponse> create(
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

    @GetMapping
    List<CustomerAddressResponse> list(@PathVariable UUID customerId) {
        return listCustomerAddressesUseCase.execute(customerId).stream().map(CustomerAddressResponse::from).toList();
    }

    @PutMapping("/{addressId}")
    CustomerAddressResponse update(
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

    @DeleteMapping("/{addressId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable UUID customerId, @PathVariable UUID addressId) {
        deleteCustomerAddressUseCase.execute(customerId, addressId);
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