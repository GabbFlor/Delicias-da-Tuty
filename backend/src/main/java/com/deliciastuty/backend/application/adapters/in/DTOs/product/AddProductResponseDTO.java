package com.deliciastuty.backend.application.adapters.in.DTOs.product;

import com.deliciastuty.backend.application.domain.enums.ProductType;
import com.deliciastuty.backend.application.domain.objects.Product;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AddProductResponseDTO(
        String id,
        String name,
        BigDecimal value,
        ProductType type,
        Integer amount,
        String description,
        Boolean active,
        String imageUrl,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public AddProductResponseDTO(Product product) {
        this(
                product.getId(),
                product.getName(),
                product.getValue(),
                product.getType(),
                product.getAmount(),
                product.getDescription(),
                product.getActive(),
                product.getImageUrl(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
