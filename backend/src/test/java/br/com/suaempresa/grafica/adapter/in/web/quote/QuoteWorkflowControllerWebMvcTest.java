package br.com.suaempresa.grafica.adapter.in.web.quote;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.suaempresa.grafica.adapter.in.web.ApiExceptionHandler;
import br.com.suaempresa.grafica.application.catalog.usecase.GetCatalogItemUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.ApproveQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.ExpireQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.RejectQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.SendQuoteUseCase;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItem;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItemType;
import br.com.suaempresa.grafica.domain.quote.model.Quote;
import br.com.suaempresa.grafica.domain.quote.model.QuoteItem;
import br.com.suaempresa.grafica.domain.shared.Money;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

@ExtendWith(MockitoExtension.class)
class QuoteWorkflowControllerWebMvcTest {

    private MockMvc mockMvc;

    @Mock
    private SendQuoteUseCase sendQuoteUseCase;

    @Mock
    private ApproveQuoteUseCase approveQuoteUseCase;

    @Mock
    private ExpireQuoteUseCase expireQuoteUseCase;

    @Mock
    private RejectQuoteUseCase rejectQuoteUseCase;

    @Mock
    private GetCatalogItemUseCase getCatalogItemUseCase;

    @BeforeEach
    void setUp() {
        var validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(new QuoteWorkflowController(
                        sendQuoteUseCase,
                        approveQuoteUseCase,
                        expireQuoteUseCase,
                        rejectQuoteUseCase,
                        getCatalogItemUseCase))
                .setControllerAdvice(new ApiExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void should_send_quote_when_quote_is_draft() throws Exception {
        var quoteId = UUID.randomUUID();
        var customerId = UUID.randomUUID();
        var createdBy = UUID.randomUUID();
        var catalogItemId = UUID.randomUUID();
        var itemId = UUID.randomUUID();
        var now = OffsetDateTime.parse("2026-04-11T10:15:30Z");
        var catalogItem = CatalogItem.create(
                catalogItemId,
                CatalogItemType.PRODUCT,
                "SKU-QUOTE-2",
                "Cartao",
                "Cartao premium",
                "UN",
                new BigDecimal("20.00"),
                2,
                now);
        var quote = Quote.create(
                quoteId,
                customerId,
                createdBy,
                List.of(new QuoteItem(
                        itemId,
                        catalogItemId,
                        "Cartao premium",
                        2,
                        Money.of("20.00"),
                        Money.zero())),
                now);
        quote.send(now);
        given(sendQuoteUseCase.execute(quoteId)).willReturn(quote);
        given(getCatalogItemUseCase.execute(catalogItemId)).willReturn(catalogItem);

        mockMvc.perform(post("/api/quotes/{quoteId}/send", quoteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(quoteId.toString()))
                .andExpect(jsonPath("$.status").value("SENT"))
                .andExpect(jsonPath("$.items[0].catalogItem.name").value("Cartao"));
    }

    @Test
    void should_return_problem_detail_when_quote_cannot_be_sent() throws Exception {
        var quoteId = UUID.randomUUID();
        given(sendQuoteUseCase.execute(quoteId)).willThrow(new IllegalStateException("only draft quotes can be sent"));

        mockMvc.perform(post("/api/quotes/{quoteId}/send", quoteId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("only draft quotes can be sent"))
                .andExpect(jsonPath("$.type").value("https://api.grafica.local/errors/409"));
    }
}