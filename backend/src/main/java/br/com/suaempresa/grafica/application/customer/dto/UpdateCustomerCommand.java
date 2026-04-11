package br.com.suaempresa.grafica.application.customer.dto;

import br.com.suaempresa.grafica.domain.customer.model.CustomerType;
import java.util.UUID;

public record UpdateCustomerCommand(
        UUID customerId,
        CustomerType type,
        String name,
        String tradeName,
        String document) {
}