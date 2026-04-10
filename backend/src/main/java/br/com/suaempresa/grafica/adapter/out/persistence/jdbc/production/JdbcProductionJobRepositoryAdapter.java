package br.com.suaempresa.grafica.adapter.out.persistence.jdbc.production;

import br.com.suaempresa.grafica.domain.production.model.ProductionJob;
import br.com.suaempresa.grafica.domain.production.model.ProductionJobItem;
import br.com.suaempresa.grafica.domain.production.model.ProductionJobItemStatus;
import br.com.suaempresa.grafica.domain.production.model.ProductionJobStatus;
import br.com.suaempresa.grafica.domain.production.port.ProductionJobRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class JdbcProductionJobRepositoryAdapter implements ProductionJobRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcProductionJobRepositoryAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<ProductionJob> findById(UUID id) {
        return jdbcTemplate.query(
                """
                select id, order_id, status, planned_start_at, planned_end_at, started_at, finished_at, notes, created_at, updated_at
                from production_jobs
                where id = ?
                """,
                (resultSet, rowNum) -> ProductionJob.restore(
                        resultSet.getObject("id", UUID.class),
                        resultSet.getObject("order_id", UUID.class),
                        ProductionJobStatus.valueOf(resultSet.getString("status")),
                        resultSet.getObject("planned_start_at", java.time.OffsetDateTime.class),
                        resultSet.getObject("planned_end_at", java.time.OffsetDateTime.class),
                        resultSet.getObject("started_at", java.time.OffsetDateTime.class),
                        resultSet.getObject("finished_at", java.time.OffsetDateTime.class),
                        resultSet.getString("notes"),
                        resultSet.getObject("created_at", java.time.OffsetDateTime.class),
                        resultSet.getObject("updated_at", java.time.OffsetDateTime.class),
                        loadItems(resultSet.getObject("id", UUID.class))),
                id).stream().findFirst();
    }

    @Override
    public Optional<ProductionJob> findByOrderId(UUID orderId) {
        return jdbcTemplate.query(
                """
                select id
                from production_jobs
                where order_id = ?
                order by created_at desc
                limit 1
                """,
                (resultSet, rowNum) -> resultSet.getObject("id", UUID.class),
                orderId).stream().findFirst().flatMap(this::findById);
    }

    @Override
    public List<ProductionJob> findAll() {
        var ids = jdbcTemplate.query(
                """
                select id
                from production_jobs
                order by created_at asc, id asc
                """,
                (resultSet, rowNum) -> resultSet.getObject("id", UUID.class));
        return ids.stream().map(this::findById).flatMap(Optional::stream).toList();
    }

    @Override
    @Transactional
    public ProductionJob save(ProductionJob productionJob) {
        jdbcTemplate.update(
                """
                insert into production_jobs (id, order_id, status, planned_start_at, planned_end_at, started_at, finished_at, notes, created_at, updated_at)
                values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                productionJob.id(),
                productionJob.orderId(),
                productionJob.status().name(),
                productionJob.plannedStartAt(),
                productionJob.plannedEndAt(),
                productionJob.startedAt(),
                productionJob.finishedAt(),
                productionJob.notes(),
                productionJob.createdAt(),
                productionJob.updatedAt());

        for (var item : productionJob.items()) {
            jdbcTemplate.update(
                    """
                    insert into production_job_items (id, production_job_id, order_item_id, status, quantity_planned, quantity_done, notes)
                    values (?, ?, ?, ?, ?, ?, ?)
                    """,
                    item.id(),
                    productionJob.id(),
                    item.orderItemId(),
                    item.status().name(),
                    item.quantityPlanned(),
                    item.quantityDone(),
                    item.notes());
        }

        return findById(productionJob.id()).orElseThrow();
    }

    @Override
    @Transactional
    public ProductionJob update(ProductionJob productionJob) {
        jdbcTemplate.update(
                """
                update production_jobs
                set status = ?, planned_start_at = ?, planned_end_at = ?, started_at = ?, finished_at = ?, notes = ?, updated_at = ?
                where id = ?
                """,
                productionJob.status().name(),
                productionJob.plannedStartAt(),
                productionJob.plannedEndAt(),
                productionJob.startedAt(),
                productionJob.finishedAt(),
                productionJob.notes(),
                productionJob.updatedAt(),
                productionJob.id());

        for (var item : productionJob.items()) {
            jdbcTemplate.update(
                    """
                    update production_job_items
                    set status = ?, quantity_planned = ?, quantity_done = ?, notes = ?
                    where id = ?
                    """,
                    item.status().name(),
                    item.quantityPlanned(),
                    item.quantityDone(),
                    item.notes(),
                    item.id());
        }

        return findById(productionJob.id()).orElseThrow();
    }

    private List<ProductionJobItem> loadItems(UUID productionJobId) {
        return jdbcTemplate.query(
                """
                select id, order_item_id, status, quantity_planned, quantity_done, notes
                from production_job_items
                where production_job_id = ?
                order by id asc
                """,
                (resultSet, rowNum) -> new ProductionJobItem(
                        resultSet.getObject("id", UUID.class),
                        resultSet.getObject("order_item_id", UUID.class),
                        ProductionJobItemStatus.valueOf(resultSet.getString("status")),
                        resultSet.getBigDecimal("quantity_planned"),
                        resultSet.getBigDecimal("quantity_done"),
                        resultSet.getString("notes")),
                productionJobId);
    }
}