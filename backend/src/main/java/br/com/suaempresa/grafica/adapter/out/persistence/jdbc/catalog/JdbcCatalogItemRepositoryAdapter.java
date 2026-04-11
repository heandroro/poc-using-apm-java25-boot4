package br.com.suaempresa.grafica.adapter.out.persistence.jdbc.catalog;

import br.com.suaempresa.grafica.domain.catalog.model.CatalogItem;
import br.com.suaempresa.grafica.domain.catalog.model.CatalogItemType;
import br.com.suaempresa.grafica.domain.catalog.port.CatalogItemRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcCatalogItemRepositoryAdapter implements CatalogItemRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcCatalogItemRepositoryAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<CatalogItem> findById(UUID id) {
        return jdbcTemplate.query(
                """
                select id, type, sku, name, description, unit, base_price, production_lead_days, active, created_at, updated_at
                from catalog_items
                where id = ?
                """,
                (resultSet, rowNum) -> CatalogItem.restore(
                        resultSet.getObject("id", UUID.class),
                        CatalogItemType.valueOf(resultSet.getString("type")),
                        resultSet.getString("sku"),
                        resultSet.getString("name"),
                        resultSet.getString("description"),
                        resultSet.getString("unit"),
                        resultSet.getBigDecimal("base_price"),
                        resultSet.getInt("production_lead_days"),
                        resultSet.getBoolean("active"),
                        resultSet.getObject("created_at", java.time.OffsetDateTime.class),
                        resultSet.getObject("updated_at", java.time.OffsetDateTime.class)),
                id).stream().findFirst();
    }

    @Override
    public Optional<CatalogItem> findBySku(String sku) {
        return jdbcTemplate.query(
                """
                select id
                from catalog_items
                where sku = ?
                """,
                (resultSet, rowNum) -> resultSet.getObject("id", UUID.class),
                sku).stream().findFirst().flatMap(this::findById);
    }

    @Override
    public List<CatalogItem> findAll() {
        var ids = jdbcTemplate.query(
                """
                select id
                from catalog_items
                order by created_at asc, name asc
                """,
                (resultSet, rowNum) -> resultSet.getObject("id", UUID.class));
        return ids.stream().map(this::findById).flatMap(Optional::stream).toList();
    }

    @Override
    public CatalogItem save(CatalogItem catalogItem) {
        jdbcTemplate.update(
                """
                insert into catalog_items (id, type, sku, name, description, unit, base_price, production_lead_days, active, created_at, updated_at)
                values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                catalogItem.id(),
                catalogItem.type().name(),
                catalogItem.sku(),
                catalogItem.name(),
                catalogItem.description(),
                catalogItem.unit(),
                catalogItem.basePrice(),
                catalogItem.productionLeadDays(),
                catalogItem.active(),
                catalogItem.createdAt(),
                catalogItem.updatedAt());
        return findById(catalogItem.id()).orElseThrow();
    }

    @Override
    public CatalogItem update(CatalogItem catalogItem) {
        jdbcTemplate.update(
                """
                update catalog_items
                set type = ?, sku = ?, name = ?, description = ?, unit = ?, base_price = ?,
                    production_lead_days = ?, active = ?, updated_at = ?
                where id = ?
                """,
                catalogItem.type().name(),
                catalogItem.sku(),
                catalogItem.name(),
                catalogItem.description(),
                catalogItem.unit(),
                catalogItem.basePrice(),
                catalogItem.productionLeadDays(),
                catalogItem.active(),
                catalogItem.updatedAt(),
                catalogItem.id());
        return findById(catalogItem.id()).orElseThrow();
    }
}