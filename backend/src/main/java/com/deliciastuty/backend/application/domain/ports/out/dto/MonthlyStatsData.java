package com.deliciastuty.backend.application.domain.ports.out.dto;

import java.math.BigDecimal;

public record MonthlyStatsData(
        BigDecimal revenue,
        Long orders,
        Long customers
) {
    // SUM() devolve null quando nao existe nenhum pedido no periodo
    public MonthlyStatsData {
        revenue = revenue != null ? revenue : BigDecimal.ZERO;
        orders = orders != null ? orders : 0L;
        customers = customers != null ? customers : 0L;
    }
}
