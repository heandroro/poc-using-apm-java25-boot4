package br.com.suaempresa.grafica.adapter.out.persistence.jdbc.catalog;

import br.com.suaempresa.grafica.domain.catalog.model.CatalogItemMaterial;
import br.com.suaempresa.grafica.domain.catalog.port.CatalogItemMaterialRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcCatalogItemMaterialRepositoryAdapter implements CatalogItemMaterialRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcCatalogItemMaterialRepositoryAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<CatalogItemMaterial> findByCatalogItemIdAndMaterialId(UUID catalogItemId, UUID materialId) {
        return jdbcTemplate.query(
                """
                select id, catalog_item_id, material_id, default_quantity, created_at
                from catalog_item_materials
                where catalog_item_id = ? and material_id = ?
                """,
                (resultSet, rowNum) -> new CatalogItemMaterial(
                        resultSet.getObject("id", UUID.class),
                        resultSet.getObject("catalog_item_id", UUID.class),
                        resultSet.getObject("material_id", UUID.class),
                        resultSet.getBigDecimal("default_quantity"),
                        resultSet.getObject("created_at", java.time.OffsetDateTime.class)),
                catalogItemId,
                materialId).stream().findFirst();
    }

    @Override
    public List<CatalogItemMaterial> findByCatalogItemId(UUID catalogItemId) {
        return jdbcTemplate.query(
                """
                select id, catalog_item_id, material_id, default_quantity, created_at
                from catalog_item_materials
                where catalog_item_id = ?
                order by created_at asc, id asc
                """,
                (resultSet, rowNum) -> new CatalogItemMaterial(
                        resultSet.getObject("id", UUID.class),
                        resultSet.getObject("catalog_item_id", UUID.class),
                        resultSet.getObject("material_id", UUID.class),
                        resultSet.getBigDecimal("default_quantity"),
                        resultSet.getObject("created_at", java.time.OffsetDateTime.class)),
                catalogItemId);
    }

    @Override
    public CatalogItemMaterial save(CatalogItemMaterial catalogItemMaterial) {
        jdbcTemplate.update(
                """
                insert into catalog_item_materials (id, catalog_item_id, material_id, default_quantity, created_at)
                values (?, ?, ?, ?, ?)
                """,
                catalogItemMaterial.id(),
                catalogItemMaterial.catalogItemId(),
                catalogItemMaterial.materialId(),
                catalogItemMaterial.defaultQuantity(),
                catalogItemMaterial.createdAt());
        return findByCatalogItemIdAndMaterialId(catalogItemMaterial.catalogItemId(), catalogItemMaterial.materialId())
                .orElseThrow();
    }
}