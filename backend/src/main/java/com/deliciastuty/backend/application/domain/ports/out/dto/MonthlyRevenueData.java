package com.deliciastuty.backend.application.domain.ports.out.dto;

import java.math.BigDecimal;

public record MonthlyRevenueData(
        Integer year,
        Integer month,
        BigDecimal totalValue
) {
}
