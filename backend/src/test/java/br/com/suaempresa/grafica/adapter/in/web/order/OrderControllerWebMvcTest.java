package br.com.suaempresa.grafica.adapter.in.web.order;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.suaempresa.grafica.adapter.in.web.ApiExceptionHandler;
import br.com.suaempresa.grafica.application.catalog.usecase.GetCatalogItemUseCase;
import br.com.suaempresa.grafica.application.order.usecase.ApproveOrderUseCase;
import br.com.suaempresa.grafica.application.order.usecase.CancelOrderUseCase;
import br.com.suaempresa.grafica.application.order.usecase.CreateOrderUseCase;
import br.com.suaempresa.grafica.application.order.usecase.DeliverOrderUseCase;
import br.com.suaempresa.grafica.application.order.usecase.GetOrderUseCase;
import br.com.suaempresa.grafica.application.order.usecase.ListOrdersUseCase;
import br.com.suaempresa.grafica.application.order.usecase.MarkOrderReadyUseCase;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItem;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItemType;
import br.com.suaempresa.grafica.domain.order.model.Order;
import br.com.suaempresa.grafica.domain.order.model.OrderItem;
import br.com.suaempresa.grafica.domain.order.model.OrderStatus;
import br.com.suaempresa.grafica.domain.shared.Money;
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
class OrderControllerWebMvcTest {

    private MockMvc mockMvc;

    @Mock
    private CreateOrderUseCase createOrderUseCase;

    @Mock
    private GetOrderUseCase getOrderUseCase;

    @Mock
    private ListOrdersUseCase listOrdersUseCase;

    @Mock
    private ApproveOrderUseCase approveOrderUseCase;

    @Mock
    private CancelOrderUseCase cancelOrderUseCase;

    @Mock
    private MarkOrderReadyUseCase markOrderReadyUseCase;

    @Mock
    private DeliverOrderUseCase deliverOrderUseCase;

    @Mock
    private GetCatalogItemUseCase getCatalogItemUseCase;

    @BeforeEach
    void setUp() {
        var validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(new OrderController(
                        createOrderUseCase,
                        getOrderUseCase,
                        listOrdersUseCase,
                        approveOrderUseCase,
                        cancelOrderUseCase,
                        markOrderReadyUseCase,
                        deliverOrderUseCase,
                        getCatalogItemUseCase))
                .setControllerAdvice(new ApiExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void should_create_order_when_payload_is_valid() throws Exception {
        var orderId = UUID.randomUUID();
        var customerId = UUID.randomUUID();
        var createdBy = UUID.randomUUID();
        var catalogItemId = UUID.randomUUID();
        var itemId = UUID.randomUUID();
        var now = OffsetDateTime.parse("2026-04-11T10:15:30Z");
        var catalogItem = CatalogItem.create(
                catalogItemId,
                CatalogItemType.PRODUCT,
                "SKU-ORDER-1",
                "Banner",
                "Banner premium",
                "UN",
                new BigDecimal("25.00"),
                3,
                now);
        var order = Order.restore(
                orderId,
                customerId,
                null,
                createdBy,
                OrderStatus.DRAFT,
                LocalDate.parse("2026-04-30"),
                "30 dias",
                List.of(new OrderItem(
                        itemId,
                        catalogItemId,
                        "Banner premium",
                        2,
                        Money.of("25.00"),
                        Money.of("5.00"))),
                now,
                now);
        given(createOrderUseCase.execute(org.mockito.ArgumentMatchers.any())).willReturn(order);
        given(getCatalogItemUseCase.execute(catalogItemId)).willReturn(catalogItem);

                                var payload = """
                                                                {
                                                                        "customerId": "%s",
                                                                        "createdBy": "%s",
                                                                        "dueDate": "2026-04-30",
                                                                        "paymentTerms": "30 dias",
                                                                        "items": [
                                                                                {
                                                                                        "catalogItemId": "%s",
                                                                                        "description": "Banner premium",
                                                                                        "quantity": 2,
                                                                                        "unitPrice": 25.00,
                                                                                        "discountAmount": 5.00
                                                                                }
                                                                        ]
                                                                }
                                                                """.formatted(customerId, createdBy, catalogItemId);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/orders/" + orderId))
                .andExpect(jsonPath("$.id").value(orderId.toString()))
                .andExpect(jsonPath("$.totalAmount").value(45.00))
                .andExpect(jsonPath("$.items[0].catalogItem.name").value("Banner"));
    }

    @Test
    void should_return_problem_detail_when_order_is_not_found() throws Exception {
        var orderId = UUID.randomUUID();
        given(getOrderUseCase.execute(orderId)).willThrow(new java.util.NoSuchElementException("order not found"));

        mockMvc.perform(get("/api/orders/{orderId}", orderId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("order not found"))
                .andExpect(jsonPath("$.type").value("https://api.grafica.local/errors/404"));
    }

    @Test
    void should_return_problem_detail_when_payload_is_invalid() throws Exception {
        var payload = """
                {
                  "customerId": null,
                  "createdBy": "%s",
                  "dueDate": "2026-04-30",
                  "paymentTerms": "30 dias",
                  "items": []
                }
                """.formatted(UUID.randomUUID());

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.anyOf(
                        org.hamcrest.Matchers.is("customerId must not be null"),
                        org.hamcrest.Matchers.is("items must not be empty"))))
                .andExpect(jsonPath("$.type").value("https://api.grafica.local/errors/400"));
    }
}