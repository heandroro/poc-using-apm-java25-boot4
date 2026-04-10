package br.com.suaempresa.grafica.infrastructure.config;

import br.com.suaempresa.grafica.application.customer.usecase.CreateCustomerUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.GetCustomerUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.CreateQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.GetQuoteUseCase;
import br.com.suaempresa.grafica.domain.customer.port.CustomerRepository;
import br.com.suaempresa.grafica.domain.quote.port.QuoteRepository;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationBeanConfiguration {

    @Bean
    Clock systemClock() {
        return Clock.systemUTC();
    }

    @Bean
    CreateCustomerUseCase createCustomerUseCase(CustomerRepository customerRepository, Clock clock) {
        return new CreateCustomerUseCase(customerRepository, clock);
    }

    @Bean
    GetCustomerUseCase getCustomerUseCase(CustomerRepository customerRepository) {
        return new GetCustomerUseCase(customerRepository);
    }

    @Bean
    CreateQuoteUseCase createQuoteUseCase(
            QuoteRepository quoteRepository,
            CustomerRepository customerRepository,
            Clock clock) {
        return new CreateQuoteUseCase(quoteRepository, customerRepository, clock);
    }

    @Bean
    GetQuoteUseCase getQuoteUseCase(QuoteRepository quoteRepository) {
        return new GetQuoteUseCase(quoteRepository);
    }
}