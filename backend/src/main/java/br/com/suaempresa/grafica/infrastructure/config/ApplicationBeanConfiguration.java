package br.com.suaempresa.grafica.infrastructure.config;

import br.com.suaempresa.grafica.application.catalog.usecase.CreateCatalogItemUseCase;
import br.com.suaempresa.grafica.application.catalog.usecase.AddCatalogItemMaterialUseCase;
import br.com.suaempresa.grafica.application.catalog.usecase.GetCatalogItemUseCase;
import br.com.suaempresa.grafica.application.catalog.usecase.ListCatalogItemMaterialsUseCase;
import br.com.suaempresa.grafica.application.catalog.usecase.ListCatalogItemsUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.CreateCustomerUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.GetCustomerUseCase;
import br.com.suaempresa.grafica.application.finance.usecase.CancelReceivableUseCase;
import br.com.suaempresa.grafica.application.finance.usecase.CreateReceivablesForOrderUseCase;
import br.com.suaempresa.grafica.application.finance.usecase.GetReceivableUseCase;
import br.com.suaempresa.grafica.application.finance.usecase.ListReceivablesUseCase;
import br.com.suaempresa.grafica.application.finance.usecase.RegisterReceivablePaymentUseCase;
import br.com.suaempresa.grafica.application.identity.usecase.CreateUserUseCase;
import br.com.suaempresa.grafica.application.identity.usecase.GetUserUseCase;
import br.com.suaempresa.grafica.application.identity.usecase.ListRolesUseCase;
import br.com.suaempresa.grafica.application.identity.usecase.ListUsersUseCase;
import br.com.suaempresa.grafica.application.inventory.usecase.CreateMaterialUseCase;
import br.com.suaempresa.grafica.application.inventory.usecase.GetMaterialUseCase;
import br.com.suaempresa.grafica.application.inventory.usecase.ListMaterialsUseCase;
import br.com.suaempresa.grafica.application.inventory.usecase.RegisterInventoryMovementUseCase;
import br.com.suaempresa.grafica.application.order.usecase.ConvertQuoteToOrderUseCase;
import br.com.suaempresa.grafica.application.order.usecase.GetOrderUseCase;
import br.com.suaempresa.grafica.application.production.usecase.CreateProductionJobUseCase;
import br.com.suaempresa.grafica.application.production.usecase.GetProductionJobUseCase;
import br.com.suaempresa.grafica.application.production.usecase.ListProductionJobsUseCase;
import br.com.suaempresa.grafica.application.production.usecase.RegisterProductionProgressUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.ApproveQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.CreateQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.GetQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.SendQuoteUseCase;
import br.com.suaempresa.grafica.domain.catalog.port.CatalogItemRepository;
import br.com.suaempresa.grafica.domain.catalog.port.CatalogItemMaterialRepository;
import br.com.suaempresa.grafica.domain.customer.port.CustomerRepository;
import br.com.suaempresa.grafica.domain.finance.port.ReceivableRepository;
import br.com.suaempresa.grafica.domain.identity.port.RoleRepository;
import br.com.suaempresa.grafica.domain.identity.port.UserAccountRepository;
import br.com.suaempresa.grafica.domain.inventory.port.InventoryMovementRepository;
import br.com.suaempresa.grafica.domain.inventory.port.MaterialRepository;
import br.com.suaempresa.grafica.domain.order.port.OrderRepository;
import br.com.suaempresa.grafica.domain.production.port.ProductionJobRepository;
import br.com.suaempresa.grafica.domain.quote.port.QuoteRepository;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class ApplicationBeanConfiguration {

    @Bean
    Clock systemClock() {
        return Clock.systemUTC();
    }

    @Bean
    CreateCatalogItemUseCase createCatalogItemUseCase(CatalogItemRepository catalogItemRepository, Clock clock) {
        return new CreateCatalogItemUseCase(catalogItemRepository, clock);
    }

    @Bean
    AddCatalogItemMaterialUseCase addCatalogItemMaterialUseCase(
            CatalogItemRepository catalogItemRepository,
            MaterialRepository materialRepository,
            CatalogItemMaterialRepository catalogItemMaterialRepository,
            Clock clock) {
        return new AddCatalogItemMaterialUseCase(
                catalogItemRepository,
                materialRepository,
                catalogItemMaterialRepository,
                clock);
    }

    @Bean
    GetCatalogItemUseCase getCatalogItemUseCase(CatalogItemRepository catalogItemRepository) {
        return new GetCatalogItemUseCase(catalogItemRepository);
    }

    @Bean
    ListCatalogItemMaterialsUseCase listCatalogItemMaterialsUseCase(
            CatalogItemRepository catalogItemRepository,
            CatalogItemMaterialRepository catalogItemMaterialRepository,
            MaterialRepository materialRepository) {
        return new ListCatalogItemMaterialsUseCase(
                catalogItemRepository,
                catalogItemMaterialRepository,
                materialRepository);
    }

    @Bean
    ListCatalogItemsUseCase listCatalogItemsUseCase(CatalogItemRepository catalogItemRepository) {
        return new ListCatalogItemsUseCase(catalogItemRepository);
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
    CreateReceivablesForOrderUseCase createReceivablesForOrderUseCase(
            ReceivableRepository receivableRepository,
            OrderRepository orderRepository,
            Clock clock) {
        return new CreateReceivablesForOrderUseCase(receivableRepository, orderRepository, clock);
    }

    @Bean
    GetReceivableUseCase getReceivableUseCase(ReceivableRepository receivableRepository) {
        return new GetReceivableUseCase(receivableRepository);
    }

    @Bean
    ListReceivablesUseCase listReceivablesUseCase(ReceivableRepository receivableRepository) {
        return new ListReceivablesUseCase(receivableRepository);
    }

    @Bean
    RegisterReceivablePaymentUseCase registerReceivablePaymentUseCase(
            ReceivableRepository receivableRepository,
            Clock clock) {
        return new RegisterReceivablePaymentUseCase(receivableRepository, clock);
    }

    @Bean
    CancelReceivableUseCase cancelReceivableUseCase(ReceivableRepository receivableRepository, Clock clock) {
        return new CancelReceivableUseCase(receivableRepository, clock);
    }

    @Bean
    CreateUserUseCase createUserUseCase(
            UserAccountRepository userAccountRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            Clock clock) {
        return new CreateUserUseCase(userAccountRepository, roleRepository, passwordEncoder, clock);
    }

    @Bean
    GetUserUseCase getUserUseCase(UserAccountRepository userAccountRepository) {
        return new GetUserUseCase(userAccountRepository);
    }

    @Bean
    ListUsersUseCase listUsersUseCase(UserAccountRepository userAccountRepository) {
        return new ListUsersUseCase(userAccountRepository);
    }

    @Bean
    ListRolesUseCase listRolesUseCase(RoleRepository roleRepository) {
        return new ListRolesUseCase(roleRepository);
    }

    @Bean
    CreateMaterialUseCase createMaterialUseCase(MaterialRepository materialRepository, Clock clock) {
        return new CreateMaterialUseCase(materialRepository, clock);
    }

    @Bean
    GetMaterialUseCase getMaterialUseCase(MaterialRepository materialRepository) {
        return new GetMaterialUseCase(materialRepository);
    }

    @Bean
    ListMaterialsUseCase listMaterialsUseCase(MaterialRepository materialRepository) {
        return new ListMaterialsUseCase(materialRepository);
    }

    @Bean
    RegisterInventoryMovementUseCase registerInventoryMovementUseCase(
            MaterialRepository materialRepository,
            InventoryMovementRepository inventoryMovementRepository,
            Clock clock) {
        return new RegisterInventoryMovementUseCase(materialRepository, inventoryMovementRepository, clock);
    }

    @Bean
    CreateQuoteUseCase createQuoteUseCase(
            QuoteRepository quoteRepository,
            CatalogItemRepository catalogItemRepository,
            CustomerRepository customerRepository,
            Clock clock) {
        return new CreateQuoteUseCase(quoteRepository, catalogItemRepository, customerRepository, clock);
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

    @Bean
    CreateProductionJobUseCase createProductionJobUseCase(
            OrderRepository orderRepository,
            ProductionJobRepository productionJobRepository,
            Clock clock) {
        return new CreateProductionJobUseCase(orderRepository, productionJobRepository, clock);
    }

    @Bean
    GetProductionJobUseCase getProductionJobUseCase(ProductionJobRepository productionJobRepository) {
        return new GetProductionJobUseCase(productionJobRepository);
    }

    @Bean
    ListProductionJobsUseCase listProductionJobsUseCase(ProductionJobRepository productionJobRepository) {
        return new ListProductionJobsUseCase(productionJobRepository);
    }

    @Bean
    RegisterProductionProgressUseCase registerProductionProgressUseCase(
            ProductionJobRepository productionJobRepository,
            OrderRepository orderRepository,
            ListCatalogItemMaterialsUseCase listCatalogItemMaterialsUseCase,
            RegisterInventoryMovementUseCase registerInventoryMovementUseCase,
            Clock clock) {
        return new RegisterProductionProgressUseCase(
                productionJobRepository,
                orderRepository,
                listCatalogItemMaterialsUseCase,
                registerInventoryMovementUseCase,
                clock);
    }
}