package br.com.suaempresa.grafica.adapter.out.persistence.jpa.customer;

import br.com.suaempresa.grafica.domain.customer.model.Customer;
import br.com.suaempresa.grafica.domain.customer.port.CustomerRepository;
import br.com.suaempresa.grafica.domain.shared.DocumentNumber;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class CustomerJpaRepositoryAdapter implements CustomerRepository {

    private final SpringDataCustomerJpaRepository repository;

    public CustomerJpaRepositoryAdapter(SpringDataCustomerJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Customer> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Customer> findByDocumentNumber(DocumentNumber documentNumber) {
        return repository.findByDocument(documentNumber.value())
                .map(this::toDomain);
    }

    @Override
    public List<Customer> findAll() {
        return repository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public Customer save(Customer customer) {
        var saved = repository.save(toEntity(customer));
        return toDomain(saved);
    }

    @Override
    public Customer update(Customer customer) {
        return save(customer);
    }

    private CustomerJpaEntity toEntity(Customer customer) {
        return new CustomerJpaEntity(
                customer.id(),
                customer.type(),
                customer.name(),
                customer.tradeName().orElse(null),
                customer.documentNumber().map(DocumentNumber::value).orElse(null),
                customer.active(),
                customer.createdAt(),
                customer.updatedAt());
    }

    private Customer toDomain(CustomerJpaEntity entity) {
        return Customer.restore(
                entity.getId(),
                entity.getType(),
                entity.getName(),
                entity.getTradeName(),
                entity.getDocument() == null ? null : new DocumentNumber(entity.getDocument()),
                entity.isActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }
}