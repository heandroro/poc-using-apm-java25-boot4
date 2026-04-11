package br.com.suaempresa.grafica.adapter.in.web.finance;

import br.com.suaempresa.grafica.application.finance.dto.CreateReceivablesCommand;
import br.com.suaempresa.grafica.application.finance.dto.RegisterReceivablePaymentCommand;
import br.com.suaempresa.grafica.application.finance.usecase.CancelReceivableUseCase;
import br.com.suaempresa.grafica.application.finance.usecase.CreateReceivablesForOrderUseCase;
import br.com.suaempresa.grafica.application.finance.usecase.GetReceivableUseCase;
import br.com.suaempresa.grafica.application.finance.usecase.ListReceivablesUseCase;
import br.com.suaempresa.grafica.application.finance.usecase.RegisterReceivablePaymentUseCase;
import br.com.suaempresa.grafica.domain.finance.model.Receivable;
import br.com.suaempresa.grafica.domain.finance.model.ReceivableStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/receivables")
public class ReceivableController {

    private final CreateReceivablesForOrderUseCase createReceivablesForOrderUseCase;
    private final GetReceivableUseCase getReceivableUseCase;
    private final ListReceivablesUseCase listReceivablesUseCase;
    private final RegisterReceivablePaymentUseCase registerReceivablePaymentUseCase;
    private final CancelReceivableUseCase cancelReceivableUseCase;

    public ReceivableController(
            CreateReceivablesForOrderUseCase createReceivablesForOrderUseCase,
            GetReceivableUseCase getReceivableUseCase,
            ListReceivablesUseCase listReceivablesUseCase,
            RegisterReceivablePaymentUseCase registerReceivablePaymentUseCase,
            CancelReceivableUseCase cancelReceivableUseCase) {
        this.createReceivablesForOrderUseCase = createReceivablesForOrderUseCase;
        this.getReceivableUseCase = getReceivableUseCase;
        this.listReceivablesUseCase = listReceivablesUseCase;
        this.registerReceivablePaymentUseCase = registerReceivablePaymentUseCase;
        this.cancelReceivableUseCase = cancelReceivableUseCase;
    }

    @PostMapping
    ResponseEntity<List<ReceivableResponse>> create(@Valid @RequestBody CreateReceivablesRequest request) {
        var created = createReceivablesForOrderUseCase.execute(new CreateReceivablesCommand(
                request.orderId(),
                request.issueDate(),
                request.installments().stream()
                        .map(installment -> new CreateReceivablesCommand.InstallmentCommand(
                                installment.installmentNumber(),
                                installment.dueDate(),
                                installment.amount()))
                        .toList(),
                request.notes()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(created.stream().map(ReceivableResponse::from).toList());
    }

    @GetMapping
    List<ReceivableResponse> list(@RequestParam(required = false) UUID orderId) {
        return listReceivablesUseCase.execute(orderId).stream().map(ReceivableResponse::from).toList();
    }

    @GetMapping("/{receivableId}")
    ReceivableResponse getById(@PathVariable UUID receivableId) {
        return ReceivableResponse.from(getReceivableUseCase.execute(receivableId));
    }

    @PatchMapping("/{receivableId}/register-payment")
    ReceivableResponse registerPayment(
            @PathVariable UUID receivableId,
            @Valid @RequestBody RegisterReceivablePaymentRequest request) {
        return ReceivableResponse.from(registerReceivablePaymentUseCase.execute(new RegisterReceivablePaymentCommand(
                receivableId,
                request.amountPaid(),
                request.paidAt(),
                request.paymentMethod(),
                request.notes())));
    }

    @PatchMapping("/{receivableId}/cancel")
    ReceivableResponse cancel(@PathVariable UUID receivableId) {
        return ReceivableResponse.from(cancelReceivableUseCase.execute(receivableId));
    }

    public record CreateReceivablesRequest(
            @NotNull UUID orderId,
            LocalDate issueDate,
            @NotEmpty List<@Valid InstallmentRequest> installments,
            String notes) {
    }

    public record InstallmentRequest(
            @DecimalMin("1") int installmentNumber,
            @NotNull LocalDate dueDate,
            @NotNull @DecimalMin("0.01") BigDecimal amount) {
    }

    public record RegisterReceivablePaymentRequest(
            OffsetDateTime paidAt,
            @NotNull @DecimalMin("0.01") BigDecimal amountPaid,
            @NotBlank String paymentMethod,
            String notes) {
    }

    public record ReceivableResponse(
            UUID id,
            UUID orderId,
            int installmentNumber,
            ReceivableStatus status,
            LocalDate issueDate,
            LocalDate dueDate,
            OffsetDateTime paidAt,
            BigDecimal amount,
            BigDecimal paidAmount,
            BigDecimal outstandingAmount,
            String paymentMethod,
            String notes,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt) {

        static ReceivableResponse from(Receivable receivable) {
            return new ReceivableResponse(
                    receivable.id(),
                    receivable.orderId(),
                    receivable.installmentNumber(),
                    receivable.status(),
                    receivable.issueDate(),
                    receivable.dueDate(),
                    receivable.paidAt(),
                    receivable.amount().amount(),
                    receivable.paidAmount().amount(),
                    receivable.outstandingAmount().amount(),
                    receivable.paymentMethod(),
                    receivable.notes(),
                    receivable.createdAt(),
                    receivable.updatedAt());
        }
    }
}