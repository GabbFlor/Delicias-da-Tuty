package com.deliciastuty.backend.application.adapters.in.DTOs.cart;

import java.math.BigDecimal;

public record CartItemResponseDTO(
        String productId,
        String name,
        String imageUrl,
        BigDecimal unitPrice,
        int quantity,
        BigDecimal subtotal
) {
}
