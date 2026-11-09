package com.deliciastuty.backend.application.domain.ports.out.dto;

public record PaymentItemParam(
        Integer quantity,
        // valor em centavos
        Integer price,
        String description
) {
}
