package br.com.suaempresa.grafica.adapter.out.persistence.jdbc.customer;

import br.com.suaempresa.grafica.domain.customer.model.CustomerAddress;
import br.com.suaempresa.grafica.domain.customer.port.CustomerAddressRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcCustomerAddressRepositoryAdapter implements CustomerAddressRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcCustomerAddressRepositoryAdapter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<CustomerAddress> findById(UUID id) {
        return jdbcTemplate.query(
                """
                select id, customer_id, label, street, number, complement, district, city, state, zip_code,
                       is_primary, created_at, updated_at
                from customer_addresses
                where id = ?
                """,
                (resultSet, rowNum) -> CustomerAddress.restore(
                        resultSet.getObject("id", UUID.class),
                        resultSet.getObject("customer_id", UUID.class),
                        resultSet.getString("label"),
                        resultSet.getString("street"),
                        resultSet.getString("number"),
                        resultSet.getString("complement"),
                        resultSet.getString("district"),
                        resultSet.getString("city"),
                        resultSet.getString("state"),
                        resultSet.getString("zip_code"),
                        resultSet.getBoolean("is_primary"),
                        resultSet.getObject("created_at", java.time.OffsetDateTime.class),
                        resultSet.getObject("updated_at", java.time.OffsetDateTime.class)),
                id).stream().findFirst();
    }

    @Override
    public List<CustomerAddress> findByCustomerId(UUID customerId) {
        return jdbcTemplate.query(
                """
                select id, customer_id, label, street, number, complement, district, city, state, zip_code,
                       is_primary, created_at, updated_at
                from customer_addresses
                where customer_id = ?
                order by is_primary desc, created_at asc, id asc
                """,
                (resultSet, rowNum) -> CustomerAddress.restore(
                        resultSet.getObject("id", UUID.class),
                        resultSet.getObject("customer_id", UUID.class),
                        resultSet.getString("label"),
                        resultSet.getString("street"),
                        resultSet.getString("number"),
                        resultSet.getString("complement"),
                        resultSet.getString("district"),
                        resultSet.getString("city"),
                        resultSet.getString("state"),
                        resultSet.getString("zip_code"),
                        resultSet.getBoolean("is_primary"),
                        resultSet.getObject("created_at", java.time.OffsetDateTime.class),
                        resultSet.getObject("updated_at", java.time.OffsetDateTime.class)),
                customerId);
    }

    @Override
    public CustomerAddress save(CustomerAddress customerAddress) {
        jdbcTemplate.update(
                """
                insert into customer_addresses (
                    id, customer_id, label, street, number, complement, district, city, state, zip_code,
                    is_primary, created_at, updated_at)
                values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                customerAddress.id(),
                customerAddress.customerId(),
                customerAddress.label(),
                customerAddress.street(),
                customerAddress.number(),
                customerAddress.complement().orElse(null),
                customerAddress.district(),
                customerAddress.city(),
                customerAddress.state(),
                customerAddress.zipCode(),
                customerAddress.primary(),
                customerAddress.createdAt(),
                customerAddress.updatedAt());
        return findById(customerAddress.id()).orElseThrow();
    }

    @Override
    public CustomerAddress update(CustomerAddress customerAddress) {
        jdbcTemplate.update(
                """
                update customer_addresses
                set label = ?, street = ?, number = ?, complement = ?, district = ?, city = ?, state = ?, zip_code = ?,
                    is_primary = ?, updated_at = ?
                where id = ?
                """,
                customerAddress.label(),
                customerAddress.street(),
                customerAddress.number(),
                customerAddress.complement().orElse(null),
                customerAddress.district(),
                customerAddress.city(),
                customerAddress.state(),
                customerAddress.zipCode(),
                customerAddress.primary(),
                customerAddress.updatedAt(),
                customerAddress.id());
        return findById(customerAddress.id()).orElseThrow();
    }

    @Override
    public void clearPrimaryFlag(UUID customerId) {
        jdbcTemplate.update(
                """
                update customer_addresses
                set is_primary = false, updated_at = now()
                where customer_id = ? and is_primary = true
                """,
                customerId);
    }

    @Override
    public void deleteById(UUID id) {
        jdbcTemplate.update(
                """
                delete from customer_addresses
                where id = ?
                """,
                id);
    }
}