package br.com.suaempresa.grafica.infrastructure.config;

import br.com.suaempresa.grafica.application.catalog.usecase.CreateCatalogItemUseCase;
import br.com.suaempresa.grafica.application.catalog.usecase.ActivateCatalogItemUseCase;
import br.com.suaempresa.grafica.application.catalog.usecase.AddCatalogItemMaterialUseCase;
import br.com.suaempresa.grafica.application.catalog.usecase.DeactivateCatalogItemUseCase;
import br.com.suaempresa.grafica.application.catalog.usecase.GetCatalogItemUseCase;
import br.com.suaempresa.grafica.application.catalog.usecase.ListCatalogItemMaterialsUseCase;
import br.com.suaempresa.grafica.application.catalog.usecase.ListCatalogItemsUseCase;
import br.com.suaempresa.grafica.application.catalog.usecase.UpdateCatalogItemUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.ActivateCustomerUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.CreateCustomerAddressUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.CreateCustomerUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.DeactivateCustomerUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.DeleteCustomerAddressUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.GetCustomerUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.ListCustomerAddressesUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.ListCustomersUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.UpdateCustomerUseCase;
import br.com.suaempresa.grafica.application.customer.usecase.UpdateCustomerAddressUseCase;
import br.com.suaempresa.grafica.application.finance.usecase.CancelReceivableUseCase;
import br.com.suaempresa.grafica.application.finance.usecase.CreateReceivablesForOrderUseCase;
import br.com.suaempresa.grafica.application.finance.usecase.GetReceivableUseCase;
import br.com.suaempresa.grafica.application.finance.usecase.ListReceivablesUseCase;
import br.com.suaempresa.grafica.application.finance.usecase.RegisterReceivablePaymentUseCase;
import br.com.suaempresa.grafica.application.identity.usecase.ActivateUserUseCase;
import br.com.suaempresa.grafica.application.identity.usecase.AssignRoleToUserUseCase;
import br.com.suaempresa.grafica.application.identity.usecase.CreateUserUseCase;
import br.com.suaempresa.grafica.application.identity.usecase.DeactivateUserUseCase;
import br.com.suaempresa.grafica.application.identity.usecase.GetUserUseCase;
import br.com.suaempresa.grafica.application.identity.usecase.ListRolesUseCase;
import br.com.suaempresa.grafica.application.identity.usecase.ListUsersUseCase;
import br.com.suaempresa.grafica.application.identity.usecase.RemoveRoleFromUserUseCase;
import br.com.suaempresa.grafica.application.identity.usecase.UpdateUserUseCase;
import br.com.suaempresa.grafica.application.inventory.usecase.CreateMaterialUseCase;
import br.com.suaempresa.grafica.application.inventory.usecase.GetMaterialUseCase;
import br.com.suaempresa.grafica.application.inventory.usecase.ListMaterialMovementsUseCase;
import br.com.suaempresa.grafica.application.inventory.usecase.ListMaterialsUseCase;
import br.com.suaempresa.grafica.application.inventory.usecase.RegisterInventoryMovementUseCase;
import br.com.suaempresa.grafica.application.inventory.usecase.UpdateMaterialUseCase;
import br.com.suaempresa.grafica.application.order.usecase.ConvertQuoteToOrderUseCase;
import br.com.suaempresa.grafica.application.order.usecase.ApproveOrderUseCase;
import br.com.suaempresa.grafica.application.order.usecase.CancelOrderUseCase;
import br.com.suaempresa.grafica.application.order.usecase.CreateOrderUseCase;
import br.com.suaempresa.grafica.application.order.usecase.DeliverOrderUseCase;
import br.com.suaempresa.grafica.application.order.usecase.GetOrderUseCase;
import br.com.suaempresa.grafica.application.order.usecase.ListOrdersUseCase;
import br.com.suaempresa.grafica.application.order.usecase.MarkOrderReadyUseCase;
import br.com.suaempresa.grafica.application.production.usecase.CreateProductionJobUseCase;
import br.com.suaempresa.grafica.application.production.usecase.FinishProductionJobUseCase;
import br.com.suaempresa.grafica.application.production.usecase.GetProductionJobUseCase;
import br.com.suaempresa.grafica.application.production.usecase.ListProductionJobsUseCase;
import br.com.suaempresa.grafica.application.production.usecase.PauseProductionJobUseCase;
import br.com.suaempresa.grafica.application.production.usecase.RegisterProductionProgressUseCase;
import br.com.suaempresa.grafica.application.production.usecase.StartProductionJobUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.ApproveQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.CreateQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.ExpireQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.GetQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.ListQuotesUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.RejectQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.SendQuoteUseCase;
import br.com.suaempresa.grafica.application.quote.usecase.UpdateQuoteUseCase;
import br.com.suaempresa.grafica.domain.catalog.port.CatalogItemRepository;
import br.com.suaempresa.grafica.domain.catalog.port.CatalogItemMaterialRepository;
import br.com.suaempresa.grafica.domain.customer.port.CustomerAddressRepository;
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
    UpdateCatalogItemUseCase updateCatalogItemUseCase(CatalogItemRepository catalogItemRepository, Clock clock) {
        return new UpdateCatalogItemUseCase(catalogItemRepository, clock);
    }

    @Bean
    ActivateCatalogItemUseCase activateCatalogItemUseCase(CatalogItemRepository catalogItemRepository, Clock clock) {
        return new ActivateCatalogItemUseCase(catalogItemRepository, clock);
    }

    @Bean
    DeactivateCatalogItemUseCase deactivateCatalogItemUseCase(CatalogItemRepository catalogItemRepository, Clock clock) {
        return new DeactivateCatalogItemUseCase(catalogItemRepository, clock);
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
    ListCustomersUseCase listCustomersUseCase(CustomerRepository customerRepository) {
        return new ListCustomersUseCase(customerRepository);
    }

    @Bean
    UpdateCustomerUseCase updateCustomerUseCase(CustomerRepository customerRepository, Clock clock) {
        return new UpdateCustomerUseCase(customerRepository, clock);
    }

    @Bean
    ActivateCustomerUseCase activateCustomerUseCase(CustomerRepository customerRepository, Clock clock) {
        return new ActivateCustomerUseCase(customerRepository, clock);
    }

    @Bean
    DeactivateCustomerUseCase deactivateCustomerUseCase(CustomerRepository customerRepository, Clock clock) {
        return new DeactivateCustomerUseCase(customerRepository, clock);
    }

    @Bean
    CreateCustomerAddressUseCase createCustomerAddressUseCase(
            CustomerRepository customerRepository,
            CustomerAddressRepository customerAddressRepository,
            Clock clock) {
        return new CreateCustomerAddressUseCase(customerRepository, customerAddressRepository, clock);
    }

    @Bean
    UpdateCustomerAddressUseCase updateCustomerAddressUseCase(
            CustomerRepository customerRepository,
            CustomerAddressRepository customerAddressRepository,
            Clock clock) {
        return new UpdateCustomerAddressUseCase(customerRepository, customerAddressRepository, clock);
    }

    @Bean
    DeleteCustomerAddressUseCase deleteCustomerAddressUseCase(
            CustomerRepository customerRepository,
            CustomerAddressRepository customerAddressRepository) {
        return new DeleteCustomerAddressUseCase(customerRepository, customerAddressRepository);
    }

    @Bean
    ListCustomerAddressesUseCase listCustomerAddressesUseCase(
            CustomerRepository customerRepository,
            CustomerAddressRepository customerAddressRepository) {
        return new ListCustomerAddressesUseCase(customerRepository, customerAddressRepository);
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
    UpdateUserUseCase updateUserUseCase(UserAccountRepository userAccountRepository, Clock clock) {
        return new UpdateUserUseCase(userAccountRepository, clock);
    }

    @Bean
    ActivateUserUseCase activateUserUseCase(UserAccountRepository userAccountRepository, Clock clock) {
        return new ActivateUserUseCase(userAccountRepository, clock);
    }

    @Bean
    DeactivateUserUseCase deactivateUserUseCase(UserAccountRepository userAccountRepository, Clock clock) {
        return new DeactivateUserUseCase(userAccountRepository, clock);
    }

    @Bean
    AssignRoleToUserUseCase assignRoleToUserUseCase(
            UserAccountRepository userAccountRepository,
            RoleRepository roleRepository,
            Clock clock) {
        return new AssignRoleToUserUseCase(userAccountRepository, roleRepository, clock);
    }

    @Bean
    RemoveRoleFromUserUseCase removeRoleFromUserUseCase(UserAccountRepository userAccountRepository, Clock clock) {
        return new RemoveRoleFromUserUseCase(userAccountRepository, clock);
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
    UpdateMaterialUseCase updateMaterialUseCase(MaterialRepository materialRepository, Clock clock) {
        return new UpdateMaterialUseCase(materialRepository, clock);
    }

    @Bean
    ListMaterialMovementsUseCase listMaterialMovementsUseCase(
            MaterialRepository materialRepository,
            InventoryMovementRepository inventoryMovementRepository) {
        return new ListMaterialMovementsUseCase(materialRepository, inventoryMovementRepository);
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
    ListQuotesUseCase listQuotesUseCase(QuoteRepository quoteRepository) {
        return new ListQuotesUseCase(quoteRepository);
    }

    @Bean
    UpdateQuoteUseCase updateQuoteUseCase(
            QuoteRepository quoteRepository,
            CatalogItemRepository catalogItemRepository,
            CustomerRepository customerRepository,
            Clock clock) {
        return new UpdateQuoteUseCase(quoteRepository, catalogItemRepository, customerRepository, clock);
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
    ExpireQuoteUseCase expireQuoteUseCase(QuoteRepository quoteRepository, Clock clock) {
        return new ExpireQuoteUseCase(quoteRepository, clock);
    }

    @Bean
    RejectQuoteUseCase rejectQuoteUseCase(QuoteRepository quoteRepository, Clock clock) {
        return new RejectQuoteUseCase(quoteRepository, clock);
    }

    @Bean
    ConvertQuoteToOrderUseCase convertQuoteToOrderUseCase(
            QuoteRepository quoteRepository,
            OrderRepository orderRepository,
            Clock clock) {
        return new ConvertQuoteToOrderUseCase(quoteRepository, orderRepository, clock);
    }

    @Bean
    CreateOrderUseCase createOrderUseCase(
            OrderRepository orderRepository,
            CatalogItemRepository catalogItemRepository,
            CustomerRepository customerRepository,
            Clock clock) {
        return new CreateOrderUseCase(orderRepository, catalogItemRepository, customerRepository, clock);
    }

    @Bean
    GetOrderUseCase getOrderUseCase(OrderRepository orderRepository) {
        return new GetOrderUseCase(orderRepository);
    }

    @Bean
    ListOrdersUseCase listOrdersUseCase(OrderRepository orderRepository) {
        return new ListOrdersUseCase(orderRepository);
    }

    @Bean
    ApproveOrderUseCase approveOrderUseCase(OrderRepository orderRepository, Clock clock) {
        return new ApproveOrderUseCase(orderRepository, clock);
    }

    @Bean
    CancelOrderUseCase cancelOrderUseCase(OrderRepository orderRepository, Clock clock) {
        return new CancelOrderUseCase(orderRepository, clock);
    }

    @Bean
    MarkOrderReadyUseCase markOrderReadyUseCase(
            OrderRepository orderRepository,
            ProductionJobRepository productionJobRepository,
            Clock clock) {
        return new MarkOrderReadyUseCase(orderRepository, productionJobRepository, clock);
    }

    @Bean
    DeliverOrderUseCase deliverOrderUseCase(OrderRepository orderRepository, Clock clock) {
        return new DeliverOrderUseCase(orderRepository, clock);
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
    StartProductionJobUseCase startProductionJobUseCase(
            ProductionJobRepository productionJobRepository,
            OrderRepository orderRepository,
            Clock clock) {
        return new StartProductionJobUseCase(productionJobRepository, orderRepository, clock);
    }

    @Bean
    PauseProductionJobUseCase pauseProductionJobUseCase(ProductionJobRepository productionJobRepository, Clock clock) {
        return new PauseProductionJobUseCase(productionJobRepository, clock);
    }

    @Bean
    FinishProductionJobUseCase finishProductionJobUseCase(ProductionJobRepository productionJobRepository, Clock clock) {
        return new FinishProductionJobUseCase(productionJobRepository, clock);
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