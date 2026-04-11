package br.com.suaempresa.grafica.adapter.out.persistence.jpa.order;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataOrderJpaRepository extends JpaRepository<OrderJpaEntity, UUID> {

    @Override
    @EntityGraph(attributePaths = "items")
    Optional<OrderJpaEntity> findById(UUID id);

    @EntityGraph(attributePaths = "items")
    Optional<OrderJpaEntity> findByQuoteId(UUID quoteId);

    @Override
    @EntityGraph(attributePaths = "items")
    java.util.List<OrderJpaEntity> findAll();
}