package com.deliciastuty.backend.application.adapters.in.DTOs.dashboard;

import com.deliciastuty.backend.application.domain.enums.ProductType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record DashboardResponseDTO(
        SummaryDTO summary,
        List<TopSellingProductDTO> topSellingProducts,
        List<CategoryRevenueDTO> revenueByCategory,
        List<MonthlyRevenuePointDTO> monthlyRevenueHistory
) {
    public record SummaryDTO(
            ValueCardDTO monthlyRevenue,
            AmountCardDTO monthlyOrders,
            ValueCardDTO averageTicket,
            AmountCardDTO monthlyCustomers
    ) {
    }

    // card com valor monetario (receita e ticket medio)
    public record ValueCardDTO(
            BigDecimal totalValue,
            BigDecimal growthPercentage
    ) {
    }

    // card com quantidade (pedidos e clientes)
    public record AmountCardDTO(
            Long amount,
            BigDecimal growthPercentage
    ) {
    }

    public record TopSellingProductDTO(
            String id,
            ProductType type,
            String name,
            Long amount
    ) {
    }

    public record CategoryRevenueDTO(
            ProductType type,
            BigDecimal totalValue,
            BigDecimal percentage
    ) {
    }

    public record MonthlyRevenuePointDTO(
            LocalDate date,
            BigDecimal totalValue
    ) {
    }
}
