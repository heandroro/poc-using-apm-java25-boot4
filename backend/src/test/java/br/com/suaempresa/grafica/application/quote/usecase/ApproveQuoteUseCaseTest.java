package br.com.suaempresa.grafica.application.quote.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.domain.quote.model.Quote;
import br.com.suaempresa.grafica.domain.quote.model.QuoteItem;
import br.com.suaempresa.grafica.domain.quote.model.QuoteStatus;
import br.com.suaempresa.grafica.domain.quote.port.QuoteRepository;
import br.com.suaempresa.grafica.domain.shared.Money;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ApproveQuoteUseCaseTest {

    @Mock
    private QuoteRepository quoteRepository;

    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-04-10T22:00:00Z"), ZoneOffset.UTC);

    @Test
    void should_approve_sent_quote() {
        var quoteId = UUID.randomUUID();
        var now = OffsetDateTime.now(FIXED_CLOCK);
        var items = List.of(new QuoteItem(UUID.randomUUID(), null, "Item", 1,
                Money.of("10.00"), Money.of("0.00")));
        var quote = Quote.create(quoteId, UUID.randomUUID(), UUID.randomUUID(), items, now);
        quote.send(now);
        given(quoteRepository.findById(quoteId)).willReturn(Optional.of(quote));
        given(quoteRepository.save(any(Quote.class))).willAnswer(inv -> inv.getArgument(0));
        var useCase = new ApproveQuoteUseCase(quoteRepository, FIXED_CLOCK);

        var result = useCase.execute(quoteId);

        assertThat(result.status()).isEqualTo(QuoteStatus.APPROVED);
    }

    @Test
    void should_throw_when_quote_not_found() {
        var quoteId = UUID.randomUUID();
        given(quoteRepository.findById(quoteId)).willReturn(Optional.empty());
        var useCase = new ApproveQuoteUseCase(quoteRepository, FIXED_CLOCK);

        assertThatThrownBy(() -> useCase.execute(quoteId))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessage("quote not found");
    }
}
