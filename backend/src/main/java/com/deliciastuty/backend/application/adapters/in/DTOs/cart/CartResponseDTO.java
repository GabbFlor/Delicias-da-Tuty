package com.deliciastuty.backend.application.adapters.in.DTOs.cart;

import java.math.BigDecimal;
import java.util.List;

public record CartResponseDTO(
        List<CartItemResponseDTO> items,
        BigDecimal total
) {
}
