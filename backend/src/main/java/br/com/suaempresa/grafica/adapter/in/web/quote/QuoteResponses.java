package br.com.suaempresa.grafica.adapter.in.web.quote;

import br.com.suaempresa.grafica.domain.catalog.model.CatalogItem;
import br.com.suaempresa.grafica.domain.order.model.Order;
import br.com.suaempresa.grafica.domain.order.model.OrderItem;
import br.com.suaempresa.grafica.domain.order.model.OrderStatus;
import br.com.suaempresa.grafica.domain.quote.model.Quote;
import br.com.suaempresa.grafica.domain.quote.model.QuoteItem;
import br.com.suaempresa.grafica.domain.quote.model.QuoteStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

public final class QuoteResponses {

  private QuoteResponses() {}

  public static QuoteResponse fromQuote(
      Quote quote, Function<UUID, CatalogItemSummary> catalogItemResolver) {
    return new QuoteResponse(
        quote.id(),
        quote.customerId(),
        quote.createdBy(),
        quote.status(),
        quote.totalAmount().amount(),
        quote.createdAt(),
        quote.updatedAt(),
        quote.items().stream()
            .map(item -> toQuoteItemResponse(item, catalogItemResolver))
            .toList());
  }

  public static OrderResponse fromOrder(
      Order order, Function<UUID, CatalogItemSummary> catalogItemResolver) {
    return new OrderResponse(
        order.id(),
        order.customerId(),
        order.quoteId(),
        order.createdBy(),
        order.status(),
        order.dueDate(),
        order.paymentTerms(),
        order.totalAmount().amount(),
        order.createdAt(),
        order.updatedAt(),
        order.items().stream()
            .map(item -> toOrderItemResponse(item, catalogItemResolver))
            .toList());
  }

  private static QuoteItemResponse toQuoteItemResponse(
      QuoteItem item, Function<UUID, CatalogItemSummary> catalogItemResolver) {
    return new QuoteItemResponse(
        item.id(),
        item.catalogItemId(),
        resolveCatalogItemSummary(item.catalogItemId(), catalogItemResolver),
        item.description(),
        item.quantity(),
        item.unitPrice().amount(),
        item.discountAmount().amount(),
        item.totalAmount().amount());
  }

  private static OrderItemResponse toOrderItemResponse(
      OrderItem item, Function<UUID, CatalogItemSummary> catalogItemResolver) {
    return new OrderItemResponse(
        item.id(),
        item.catalogItemId(),
        resolveCatalogItemSummary(item.catalogItemId(), catalogItemResolver),
        item.description(),
        item.quantity(),
        item.unitPrice().amount(),
        item.discountAmount().amount(),
        item.totalAmount().amount());
  }

  private static CatalogItemSummary resolveCatalogItemSummary(
      UUID catalogItemId, Function<UUID, CatalogItemSummary> catalogItemResolver) {
    if (catalogItemId == null) {
      return null;
    }
    return catalogItemResolver.apply(catalogItemId);
  }

  public record QuoteResponse(
      UUID id,
      UUID customerId,
      UUID createdBy,
      QuoteStatus status,
      BigDecimal totalAmount,
      OffsetDateTime createdAt,
      OffsetDateTime updatedAt,
      List<QuoteItemResponse> items) {}

  public record QuoteItemResponse(
      UUID id,
      UUID catalogItemId,
      CatalogItemSummary catalogItem,
      String description,
      int quantity,
      BigDecimal unitPrice,
      BigDecimal discountAmount,
      BigDecimal totalAmount) {}

  public record OrderResponse(
      UUID id,
      UUID customerId,
      UUID quoteId,
      UUID createdBy,
      OrderStatus status,
      LocalDate dueDate,
      String paymentTerms,
      BigDecimal totalAmount,
      OffsetDateTime createdAt,
      OffsetDateTime updatedAt,
      List<OrderItemResponse> items) {}

  public record OrderItemResponse(
      UUID id,
      UUID catalogItemId,
      CatalogItemSummary catalogItem,
      String description,
      int quantity,
      BigDecimal unitPrice,
      BigDecimal discountAmount,
      BigDecimal totalAmount) {}

  public record CatalogItemSummary(
      UUID id, String sku, String name, String unit, BigDecimal basePrice) {

    static CatalogItemSummary from(CatalogItem catalogItem) {
      return new CatalogItemSummary(
          catalogItem.id(),
          catalogItem.sku(),
          catalogItem.name(),
          catalogItem.unit(),
          catalogItem.basePrice());
    }
  }
}
