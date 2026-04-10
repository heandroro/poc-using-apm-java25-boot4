package br.com.suaempresa.grafica.adapter.out.persistence.jpa.order;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataOrderJpaRepository extends JpaRepository<OrderJpaEntity, UUID> {

    @EntityGraph(attributePaths = "items")
    Optional<OrderJpaEntity> findByQuoteId(UUID quoteId);
}