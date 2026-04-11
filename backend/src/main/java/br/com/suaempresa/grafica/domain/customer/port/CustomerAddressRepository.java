package br.com.suaempresa.grafica.domain.customer.port;

import br.com.suaempresa.grafica.domain.customer.model.CustomerAddress;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomerAddressRepository {

    Optional<CustomerAddress> findById(UUID id);

    List<CustomerAddress> findByCustomerId(UUID customerId);

    CustomerAddress save(CustomerAddress customerAddress);

    CustomerAddress update(CustomerAddress customerAddress);

    void clearPrimaryFlag(UUID customerId);

    void deleteById(UUID id);
}