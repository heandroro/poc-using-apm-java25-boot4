package br.com.suaempresa.grafica.adapter.out.persistence.jdbc.inventory;

import br.com.suaempresa.grafica.domain.inventory.model.InventoryMovement;
import br.com.suaempresa.grafica.domain.inventory.model.InventoryMovementType;
import br.com.suaempresa.grafica.domain.inventory.port.InventoryMovementRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcInventoryMovementRepositoryAdapter implements InventoryMovementRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcInventoryMovementRepositoryAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public InventoryMovement save(InventoryMovement inventoryMovement) {
        jdbcTemplate.update(
                """
                insert into inventory_movements (id, material_id, type, quantity, unit_cost, reference_type, reference_id, occurred_at, notes, created_at)
                values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                inventoryMovement.id(),
                inventoryMovement.materialId(),
                inventoryMovement.type().name(),
                inventoryMovement.quantity(),
                inventoryMovement.unitCost(),
                inventoryMovement.referenceType(),
                inventoryMovement.referenceId(),
                inventoryMovement.occurredAt(),
                inventoryMovement.notes(),
                inventoryMovement.createdAt());
        return inventoryMovement;
    }

    @Override
    public List<InventoryMovement> findByMaterialId(UUID materialId) {
        return jdbcTemplate.query(
                """
                select id, material_id, type, quantity, unit_cost, reference_type, reference_id, occurred_at, notes, created_at
                from inventory_movements
                where material_id = ?
                order by occurred_at desc, created_at desc
                """,
                (resultSet, rowNum) -> new InventoryMovement(
                        resultSet.getObject("id", UUID.class),
                        resultSet.getObject("material_id", UUID.class),
                        InventoryMovementType.valueOf(resultSet.getString("type")),
                        resultSet.getBigDecimal("quantity"),
                        resultSet.getBigDecimal("unit_cost"),
                        resultSet.getString("reference_type"),
                        resultSet.getObject("reference_id", UUID.class),
                        resultSet.getObject("occurred_at", java.time.OffsetDateTime.class),
                        resultSet.getString("notes"),
                        resultSet.getObject("created_at", java.time.OffsetDateTime.class)),
                materialId);
    }
}