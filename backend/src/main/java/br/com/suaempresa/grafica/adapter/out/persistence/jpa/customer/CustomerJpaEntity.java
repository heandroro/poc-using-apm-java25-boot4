package br.com.suaempresa.grafica.adapter.out.persistence.jpa.customer;

import br.com.suaempresa.grafica.domain.customer.model.CustomerType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "customers")
class CustomerJpaEntity {

    @Id
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private CustomerType type;

    @Column(name = "name", nullable = false, length = 160)
    private String name;

    @Column(name = "trade_name", length = 160)
    private String tradeName;

    @Column(name = "document", length = 20)
    private String document;

    @Column(name = "active", nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    protected CustomerJpaEntity() {
    }

    CustomerJpaEntity(
            UUID id,
            CustomerType type,
            String name,
            String tradeName,
            String document,
            boolean active,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt) {
        this.id = id;
        this.type = type;
        this.name = name;
        this.tradeName = tradeName;
        this.document = document;
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    UUID getId() {
        return id;
    }

    CustomerType getType() {
        return type;
    }

    String getName() {
        return name;
    }

    String getTradeName() {
        return tradeName;
    }

    String getDocument() {
        return document;
    }

    boolean isActive() {
        return active;
    }

    OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }
}