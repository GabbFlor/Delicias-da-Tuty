package com.deliciastuty.backend.application.adapters.in.DTOs.cart;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record AddCartItemDTO(
        @NotBlank String productId,
        @Min(1) int quantity
) {
}
