package com.deliciastuty.backend.application.domain.valueObjects;

public record Address(
        String label, // ex: casa, trabalho...
        String street,
        String number,
        String complement,
        String neighborhood,
        String city,
        String state,
        String zipCode // cep
) {
}
