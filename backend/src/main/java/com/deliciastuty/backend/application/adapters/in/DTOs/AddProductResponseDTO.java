package com.deliciastuty.backend.application.adapters.in.DTOs;

import com.deliciastuty.backend.application.domain.objects.Product;

import java.math.BigDecimal;

public record AddProductResponseDTO(
        String id,
        String name,
        BigDecimal value,
        String type,
        Integer amount,
        String description
) {
    public AddProductResponseDTO(Product product) {
        this(
                product.getId(),
                product.getName(),
                product.getValue(),
                product.getType(),
                product.getAmount(),
                product.getDescription()
        );
    }
}
