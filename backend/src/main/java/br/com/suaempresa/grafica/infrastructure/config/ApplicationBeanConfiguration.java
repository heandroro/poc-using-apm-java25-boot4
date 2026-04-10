package br.com.suaempresa.grafica.infrastructure.config;

import br.com.suaempresa.grafica.application.customer.usecase.CreateCustomerUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.GetCustomerUseCase;
import br.com.suaempresa.grafica.application.order.usecase.ConvertQuoteToOrderUseCase;
import br.com.suaempresa.grafica.application.order.usecase.GetOrderUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.ApproveQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.CreateQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.GetQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.SendQuoteUseCase;
import br.com.suaempresa.grafica.domain.customer.port.CustomerRepository;
import br.com.suaempresa.grafica.domain.order.port.OrderRepository;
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

    @Bean
    SendQuoteUseCase sendQuoteUseCase(QuoteRepository quoteRepository, Clock clock) {
        return new SendQuoteUseCase(quoteRepository, clock);
    }

    @Bean
    ApproveQuoteUseCase approveQuoteUseCase(QuoteRepository quoteRepository, Clock clock) {
        return new ApproveQuoteUseCase(quoteRepository, clock);
    }

    @Bean
    ConvertQuoteToOrderUseCase convertQuoteToOrderUseCase(
            QuoteRepository quoteRepository,
            OrderRepository orderRepository,
            Clock clock) {
        return new ConvertQuoteToOrderUseCase(quoteRepository, orderRepository, clock);
    }

    @Bean
    GetOrderUseCase getOrderUseCase(OrderRepository orderRepository) {
        return new GetOrderUseCase(orderRepository);
    }
}