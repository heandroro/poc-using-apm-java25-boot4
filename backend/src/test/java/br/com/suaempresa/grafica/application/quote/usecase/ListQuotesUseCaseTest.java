package br.com.suaempresa.grafica.application.quote.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import br.com.suaempresa.grafica.domain.quote.model.Quote;
import br.com.suaempresa.grafica.domain.quote.model.QuoteItem;
import br.com.suaempresa.grafica.domain.quote.port.QuoteRepository;
import br.com.suaempresa.grafica.domain.shared.Money;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ListQuotesUseCaseTest {

    @Mock
    private QuoteRepository quoteRepository;

    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-04-10T22:00:00Z"), ZoneOffset.UTC);

    @Test
    void should_return_all_quotes() {
        var now = OffsetDateTime.now(FIXED_CLOCK);
        var items = List.of(new QuoteItem(UUID.randomUUID(), null, "Item", 1,
                Money.of("10.00"), Money.of("0.00")));
        var quote = Quote.create(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), items, now);
        given(quoteRepository.findAll()).willReturn(List.of(quote));
        var useCase = new ListQuotesUseCase(quoteRepository);

        var result = useCase.execute();

        assertThat(result).hasSize(1);
    }

    @Test
    void should_return_empty_list_when_no_quotes() {
        given(quoteRepository.findAll()).willReturn(List.of());
        var useCase = new ListQuotesUseCase(quoteRepository);

        var result = useCase.execute();

        assertThat(result).isEmpty();
    }
}
