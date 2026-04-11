package br.com.suaempresa.grafica.adapter.out.persistence.jpa.quote;

import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataQuoteJpaRepository extends JpaRepository<QuoteJpaEntity, UUID> {

    @Override
    @EntityGraph(attributePaths = "items")
    java.util.Optional<QuoteJpaEntity> findById(UUID id);

    @Override
    @EntityGraph(attributePaths = "items")
    java.util.List<QuoteJpaEntity> findAll();
}