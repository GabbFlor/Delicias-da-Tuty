package com.deliciastuty.backend.application.adapters.in.DTOs.cart;

import jakarta.validation.constraints.PositiveOrZero;

public record UpdateCartItemDTO(
        @PositiveOrZero int quantity
) {
}
