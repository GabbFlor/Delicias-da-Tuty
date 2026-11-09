package com.deliciastuty.backend.application.adapters.in.DTOs.order;

import com.deliciastuty.backend.application.domain.enums.ProductType;

import java.math.BigDecimal;

public record ItemsOrderTemplate(
        String id,
        String name,
        ProductType type,
        BigDecimal unitValueAtPurchase,
        Integer requestedAmount
) {
}
