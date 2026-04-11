package br.com.suaempresa.grafica.adapter.in.web.quote;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.suaempresa.grafica.adapter.in.web.ApiExceptionHandler;
import br.com.suaempresa.grafica.application.catalog.usecase.GetCatalogItemUseCase;
import br.com.suaempresa.grafica.application.order.usecase.ConvertQuoteToOrderUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.ApproveQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.CreateQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.ExpireQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.GetQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.ListQuotesUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.RejectQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.SendQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.UpdateQuoteUseCase;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItem;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItemType;
import br.com.suaempresa.grafica.domain.quote.model.Quote;
import br.com.suaempresa.grafica.domain.quote.model.QuoteItem;
import br.com.suaempresa.grafica.domain.shared.Money;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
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
class QuoteControllerWebMvcTest {

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    private MockMvc mockMvc;

    @Mock
    private CreateQuoteUseCase createQuoteUseCase;

    @Mock
    private GetQuoteUseCase getQuoteUseCase;

    @Mock
    private ListQuotesUseCase listQuotesUseCase;

    @Mock
    private GetCatalogItemUseCase getCatalogItemUseCase;

    @Mock
    private SendQuoteUseCase sendQuoteUseCase;

    @Mock
    private ApproveQuoteUseCase approveQuoteUseCase;

    @Mock
    private ExpireQuoteUseCase expireQuoteUseCase;

    @Mock
    private RejectQuoteUseCase rejectQuoteUseCase;

    @Mock
    private UpdateQuoteUseCase updateQuoteUseCase;

    @Mock
    private ConvertQuoteToOrderUseCase convertQuoteToOrderUseCase;

    @BeforeEach
    void setUp() {
        var validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(new QuoteController(
                        createQuoteUseCase,
                        getQuoteUseCase,
                        listQuotesUseCase,
                        getCatalogItemUseCase,
                        sendQuoteUseCase,
                        approveQuoteUseCase,
                        expireQuoteUseCase,
                        rejectQuoteUseCase,
                        updateQuoteUseCase,
                        convertQuoteToOrderUseCase))
                .setControllerAdvice(new ApiExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void should_create_quote_when_payload_is_valid() throws Exception {
        var quoteId = UUID.randomUUID();
        var customerId = UUID.randomUUID();
        var createdBy = UUID.randomUUID();
        var catalogItemId = UUID.randomUUID();
        var itemId = UUID.randomUUID();
        var now = OffsetDateTime.parse("2026-04-11T10:15:30Z");
        var catalogItem = CatalogItem.create(
                catalogItemId,
                CatalogItemType.PRODUCT,
                "SKU-QUOTE-1",
                "Folder",
                "Folder couchê",
                "UN",
                new BigDecimal("15.00"),
                2,
                now);
        var quote = Quote.create(
                quoteId,
                customerId,
                createdBy,
                List.of(new QuoteItem(
                        itemId,
                        catalogItemId,
                        "Folder couchê",
                        3,
                        Money.of("15.00"),
                        Money.of("5.00"))),
                now);
        given(createQuoteUseCase.execute(org.mockito.ArgumentMatchers.any())).willReturn(quote);
        given(getCatalogItemUseCase.execute(catalogItemId)).willReturn(catalogItem);

        var payload = objectMapper.writeValueAsString(new QuoteController.CreateQuoteRequest(
                customerId,
                createdBy,
                List.of(new QuoteController.CreateQuoteItemRequest(
                        catalogItemId,
                        "Folder couchê",
                        3,
                        new BigDecimal("15.00"),
                        new BigDecimal("5.00")))));

        mockMvc.perform(post("/api/quotes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/quotes/" + quoteId))
                .andExpect(jsonPath("$.id").value(quoteId.toString()))
                .andExpect(jsonPath("$.totalAmount").value(40.00))
                .andExpect(jsonPath("$.items[0].catalogItem.name").value("Folder"));
    }

    @Test
    void should_return_problem_detail_when_quote_is_not_found() throws Exception {
        var quoteId = UUID.randomUUID();
        given(getQuoteUseCase.execute(quoteId)).willThrow(new java.util.NoSuchElementException("quote not found"));

        mockMvc.perform(get("/api/quotes/{quoteId}", quoteId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("quote not found"))
                .andExpect(jsonPath("$.type").value("https://api.grafica.local/errors/404"));
    }

    @Test
    void should_return_problem_detail_when_payload_is_invalid() throws Exception {
        var payload = objectMapper.writeValueAsString(new QuoteController.CreateQuoteRequest(
                null,
                UUID.randomUUID(),
                List.of()));

        mockMvc.perform(post("/api/quotes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.anyOf(
                        org.hamcrest.Matchers.is("customerId must not be null"),
                        org.hamcrest.Matchers.is("items must not be empty"))))
                .andExpect(jsonPath("$.type").value("https://api.grafica.local/errors/400"));
    }
}