package br.com.suaempresa.grafica.application.customer.dto;

import java.util.UUID;

public record CreateCustomerAddressCommand(
        UUID customerId,
        String label,
        String street,
        String number,
        String complement,
        String district,
        String city,
        String state,
        String zipCode,
        boolean primary) {
}