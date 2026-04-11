package br.com.suaempresa.grafica.adapter.in.web.quote;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class QuoteRequests {

  private QuoteRequests() {}

  public record CreateQuoteRequest(
      @NotNull UUID customerId,
      @NotNull UUID createdBy,
      @NotEmpty List<@Valid CreateQuoteItemRequest> items) {}

  public record CreateQuoteItemRequest(
      UUID catalogItemId,
      String description,
      @Positive int quantity,
      @DecimalMin("0.00") BigDecimal unitPrice,
      @DecimalMin("0.00") BigDecimal discountAmount) {}

  public record UpdateQuoteRequest(
      @NotNull UUID customerId, @NotEmpty List<@Valid CreateQuoteItemRequest> items) {}

  public record ConvertQuoteToOrderRequest(LocalDate dueDate, String paymentTerms) {}
}
