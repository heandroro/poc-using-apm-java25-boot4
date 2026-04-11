package br.com.suaempresa.grafica.adapter.in.web.quote;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.suaempresa.grafica.adapter.in.web.ApiExceptionHandler;
import br.com.suaempresa.grafica.application.catalog.usecase.GetCatalogItemUseCase;
import br.com.suaempresa.grafica.application.order.usecase.ConvertQuoteToOrderUseCase;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItem;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItemType;
import br.com.suaempresa.grafica.domain.order.model.Order;
import br.com.suaempresa.grafica.domain.order.model.OrderItem;
import br.com.suaempresa.grafica.domain.order.model.OrderStatus;
import br.com.suaempresa.grafica.domain.shared.Money;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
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
class QuoteOrderControllerWebMvcTest {

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    private MockMvc mockMvc;

    @Mock
    private ConvertQuoteToOrderUseCase convertQuoteToOrderUseCase;

    @Mock
    private GetCatalogItemUseCase getCatalogItemUseCase;

    @BeforeEach
    void setUp() {
        var validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(new QuoteOrderController(
                        convertQuoteToOrderUseCase,
                        getCatalogItemUseCase))
                .setControllerAdvice(new ApiExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void should_create_order_when_quote_is_convertible() throws Exception {
        var quoteId = UUID.randomUUID();
        var orderId = UUID.randomUUID();
        var customerId = UUID.randomUUID();
        var createdBy = UUID.randomUUID();
        var catalogItemId = UUID.randomUUID();
        var orderItemId = UUID.randomUUID();
        var now = OffsetDateTime.parse("2026-04-11T10:15:30Z");
        var dueDate = LocalDate.parse("2026-04-30");
        var catalogItem = CatalogItem.create(
                catalogItemId,
                CatalogItemType.PRODUCT,
                "SKU-ORDER-1",
                "Folder",
                "Folder couchê",
                "UN",
                new BigDecimal("15.00"),
                2,
                now);
        var order = Order.restore(
                orderId,
                customerId,
                quoteId,
                createdBy,
                OrderStatus.DRAFT,
                dueDate,
                "30 dias",
                List.of(new OrderItem(
                        orderItemId,
                        catalogItemId,
                        "Folder couchê",
                        3,
                        Money.of("15.00"),
                        Money.of("5.00"))),
                now,
                now);
        given(convertQuoteToOrderUseCase.execute(org.mockito.ArgumentMatchers.any())).willReturn(order);
        given(getCatalogItemUseCase.execute(catalogItemId)).willReturn(catalogItem);

        var payload = objectMapper.writeValueAsString(new QuoteOrderController.ConvertQuoteToOrderRequest(
                dueDate,
                "30 dias"));

        mockMvc.perform(post("/api/quotes/{quoteId}/convert-to-order", quoteId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/orders/" + orderId))
                .andExpect(jsonPath("$.id").value(orderId.toString()))
                .andExpect(jsonPath("$.quoteId").value(quoteId.toString()))
                .andExpect(jsonPath("$.status").value(OrderStatus.DRAFT.name()))
                .andExpect(jsonPath("$.items[0].catalogItem.name").value("Folder"));
    }

    @Test
    void should_return_problem_detail_when_quote_has_already_been_converted() throws Exception {
        var quoteId = UUID.randomUUID();
        given(convertQuoteToOrderUseCase.execute(org.mockito.ArgumentMatchers.any()))
                .willThrow(new IllegalStateException("quote already converted to order"));

        mockMvc.perform(post("/api/quotes/{quoteId}/convert-to-order", quoteId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dueDate\":\"2026-04-30\",\"paymentTerms\":\"30 dias\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("quote already converted to order"))
                .andExpect(jsonPath("$.type").value("https://api.grafica.local/errors/409"));
    }
}