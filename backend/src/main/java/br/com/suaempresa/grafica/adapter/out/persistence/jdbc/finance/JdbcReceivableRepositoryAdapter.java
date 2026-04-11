package br.com.suaempresa.grafica.adapter.out.persistence.jdbc.finance;

import br.com.suaempresa.grafica.domain.finance.model.Receivable;
import br.com.suaempresa.grafica.domain.finance.model.ReceivableStatus;
import br.com.suaempresa.grafica.domain.finance.port.ReceivableRepository;
import br.com.suaempresa.grafica.domain.shared.Money;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class JdbcReceivableRepositoryAdapter implements ReceivableRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcReceivableRepositoryAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Receivable> findById(UUID id) {
        return jdbcTemplate.query(
                """
                select id, order_id, installment_number, status, issue_date, due_date, paid_at, amount, paid_amount,
                       payment_method, notes, created_at, updated_at
                from receivables
                where id = ?
                """,
                (resultSet, rowNum) -> Receivable.restore(
                        resultSet.getObject("id", UUID.class),
                        resultSet.getObject("order_id", UUID.class),
                        resultSet.getInt("installment_number"),
                        ReceivableStatus.valueOf(resultSet.getString("status")),
                        resultSet.getObject("issue_date", java.time.LocalDate.class),
                        resultSet.getObject("due_date", java.time.LocalDate.class),
                        resultSet.getObject("paid_at", java.time.OffsetDateTime.class),
                        new Money(resultSet.getBigDecimal("amount")),
                        new Money(resultSet.getBigDecimal("paid_amount")),
                        resultSet.getString("payment_method"),
                        resultSet.getString("notes"),
                        resultSet.getObject("created_at", java.time.OffsetDateTime.class),
                        resultSet.getObject("updated_at", java.time.OffsetDateTime.class)),
                id).stream().findFirst();
    }

    @Override
    public List<Receivable> findAll() {
        var ids = jdbcTemplate.query(
                """
                select id
                from receivables
                order by created_at asc, installment_number asc
                """,
                (resultSet, rowNum) -> resultSet.getObject("id", UUID.class));
        return ids.stream().map(this::findById).flatMap(Optional::stream).toList();
    }

    @Override
    public List<Receivable> findByOrderId(UUID orderId) {
        var ids = jdbcTemplate.query(
                """
                select id
                from receivables
                where order_id = ?
                order by installment_number asc, created_at asc
                """,
                (resultSet, rowNum) -> resultSet.getObject("id", UUID.class),
                orderId);
        return ids.stream().map(this::findById).flatMap(Optional::stream).toList();
    }

    @Override
    @Transactional
    public List<Receivable> saveAll(List<Receivable> receivables) {
        for (var receivable : receivables) {
            jdbcTemplate.update(
                    """
                    insert into receivables (
                        id, order_id, installment_number, status, issue_date, due_date, paid_at, amount, paid_amount,
                        payment_method, notes, created_at, updated_at)
                    values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """,
                    receivable.id(),
                    receivable.orderId(),
                    receivable.installmentNumber(),
                    receivable.status().name(),
                    receivable.issueDate(),
                    receivable.dueDate(),
                    receivable.paidAt(),
                    receivable.amount().amount(),
                    receivable.paidAmount().amount(),
                    receivable.paymentMethod(),
                    receivable.notes(),
                    receivable.createdAt(),
                    receivable.updatedAt());
        }
        return receivables.stream().map(Receivable::id).map(this::findById).flatMap(Optional::stream).toList();
    }

    @Override
    public Receivable update(Receivable receivable) {
        jdbcTemplate.update(
                """
                update receivables
                set status = ?, issue_date = ?, due_date = ?, paid_at = ?, amount = ?, paid_amount = ?,
                    payment_method = ?, notes = ?, updated_at = ?
                where id = ?
                """,
                receivable.status().name(),
                receivable.issueDate(),
                receivable.dueDate(),
                receivable.paidAt(),
                receivable.amount().amount(),
                receivable.paidAmount().amount(),
                receivable.paymentMethod(),
                receivable.notes(),
                receivable.updatedAt(),
                receivable.id());
        return findById(receivable.id()).orElseThrow();
    }
}