package br.com.suaempresa.grafica.adapter.out.persistence.jdbc.inventory;

import br.com.suaempresa.grafica.domain.inventory.model.Material;
import br.com.suaempresa.grafica.domain.inventory.port.MaterialRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcMaterialRepositoryAdapter implements MaterialRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcMaterialRepositoryAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Material> findById(UUID id) {
        return jdbcTemplate.query(
                """
                select id, sku, name, unit, current_stock, minimum_stock, average_cost, active, created_at, updated_at
                from materials
                where id = ?
                """,
                (resultSet, rowNum) -> Material.restore(
                        resultSet.getObject("id", UUID.class),
                        resultSet.getString("sku"),
                        resultSet.getString("name"),
                        resultSet.getString("unit"),
                        resultSet.getBigDecimal("current_stock"),
                        resultSet.getBigDecimal("minimum_stock"),
                        resultSet.getBigDecimal("average_cost"),
                        resultSet.getBoolean("active"),
                        resultSet.getObject("created_at", java.time.OffsetDateTime.class),
                        resultSet.getObject("updated_at", java.time.OffsetDateTime.class)),
                id).stream().findFirst();
    }

    @Override
    public Optional<Material> findBySku(String sku) {
        return jdbcTemplate.query(
                """
                select id
                from materials
                where sku = ?
                """,
                (resultSet, rowNum) -> resultSet.getObject("id", UUID.class),
                sku).stream().findFirst().flatMap(this::findById);
    }

    @Override
    public List<Material> findAll() {
        var ids = jdbcTemplate.query(
                """
                select id
                from materials
                order by created_at asc, name asc
                """,
                (resultSet, rowNum) -> resultSet.getObject("id", UUID.class));
        return ids.stream().map(this::findById).flatMap(Optional::stream).toList();
    }

    @Override
    public Material save(Material material) {
        jdbcTemplate.update(
                """
                insert into materials (id, sku, name, unit, current_stock, minimum_stock, average_cost, active, created_at, updated_at)
                values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                material.id(),
                material.sku(),
                material.name(),
                material.unit(),
                material.currentStock(),
                material.minimumStock(),
                material.averageCost(),
                material.active(),
                material.createdAt(),
                material.updatedAt());
        return findById(material.id()).orElseThrow();
    }

    @Override
    public Material update(Material material) {
        jdbcTemplate.update(
                """
                update materials
                set sku = ?, name = ?, unit = ?, current_stock = ?, minimum_stock = ?, average_cost = ?, active = ?, updated_at = ?
                where id = ?
                """,
                material.sku(),
                material.name(),
                material.unit(),
                material.currentStock(),
                material.minimumStock(),
                material.averageCost(),
                material.active(),
                material.updatedAt(),
                material.id());
        return findById(material.id()).orElseThrow();
    }
}