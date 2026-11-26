package com.deliciastuty.backend.application.adapters.out.mysql;

import com.deliciastuty.backend.application.domain.enums.StatusOrder;
import com.deliciastuty.backend.application.domain.ports.out.DashboardOutputPort;
import com.deliciastuty.backend.application.domain.ports.out.dto.CategoryRevenueData;
import com.deliciastuty.backend.application.domain.ports.out.dto.MonthlyRevenueData;
import com.deliciastuty.backend.application.domain.ports.out.dto.MonthlyStatsData;
import com.deliciastuty.backend.application.domain.ports.out.dto.TopProductData;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DashboardRepository implements DashboardOutputPort {
    private final OrderJpa orderJpa;
    private final OrderItemsJpa orderItemsJpa;

    @Override
    public MonthlyStatsData findStats(LocalDate start, LocalDate endExclusive, Collection<StatusOrder> statuses) {
        return orderJpa.findStatsBetween(start, endExclusive, statuses);
    }

    @Override
    public List<MonthlyRevenueData> findMonthlyRevenue(LocalDate start, LocalDate endExclusive, Collection<StatusOrder> statuses) {
        return orderJpa.findMonthlyRevenueBetween(start, endExclusive, statuses);
    }

    @Override
    public List<TopProductData> findTopSellingProducts(LocalDate start, LocalDate endExclusive, Collection<StatusOrder> statuses, int limit) {
        return orderItemsJpa.findTopSellingProducts(start, endExclusive, statuses, PageRequest.of(0, limit));
    }

    @Override
    public List<CategoryRevenueData> findRevenueByCategory(LocalDate start, LocalDate endExclusive, Collection<StatusOrder> statuses) {
        return orderItemsJpa.findRevenueByCategory(start, endExclusive, statuses);
    }
}
