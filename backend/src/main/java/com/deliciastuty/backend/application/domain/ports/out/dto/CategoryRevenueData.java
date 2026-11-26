package com.deliciastuty.backend.application.domain.ports.out.dto;

import com.deliciastuty.backend.application.domain.enums.ProductType;

import java.math.BigDecimal;

public record CategoryRevenueData(
        ProductType type,
        BigDecimal totalValue
) {
}
