package com.deliciastuty.backend.application.domain.services;

import com.deliciastuty.backend.application.adapters.in.DTOs.dashboard.DashboardResponseDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.dashboard.DashboardResponseDTO.*;
import com.deliciastuty.backend.application.domain.enums.StatusOrder;
import com.deliciastuty.backend.application.domain.ports.in.DashboardUseCases;
import com.deliciastuty.backend.application.domain.ports.out.DashboardOutputPort;
import com.deliciastuty.backend.application.domain.ports.out.dto.CategoryRevenueData;
import com.deliciastuty.backend.application.domain.ports.out.dto.MonthlyRevenueData;
import com.deliciastuty.backend.application.domain.ports.out.dto.MonthlyStatsData;
import com.deliciastuty.backend.application.domain.ports.out.dto.TopProductData;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService implements DashboardUseCases {
    private static final int DEFAULT_MONTHS = 5;
    private static final int MAX_MONTHS = 24;
    private static final int TOP_PRODUCTS_LIMIT = 10;
    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);

    // so conta como venda o pedido que ja foi pago e nao foi cancelado/estornado
    private static final List<StatusOrder> SALE_STATUSES = List.of(
            StatusOrder.PREPARING,
            StatusOrder.DELIVERING,
            StatusOrder.FINISHED
    );

    private final DashboardOutputPort dashboardOutputPort;

    @Override
    @Transactional(readOnly = true)
    public DashboardResponseDTO getDashboard(LocalDate date, Integer months) {
        LocalDate referenceDate = (date != null) ? date : LocalDate.now();
        int monthsAmount = (months != null) ? months : DEFAULT_MONTHS;

        if (monthsAmount < 1 || monthsAmount > MAX_MONTHS) {
            throw new IllegalArgumentException("The 'months' parameter must be between 1 and " + MAX_MONTHS + ".");
        }

        YearMonth currentMonth = YearMonth.from(referenceDate);
        YearMonth previousMonth = currentMonth.minusMonths(1);
        YearMonth firstHistoryMonth = currentMonth.minusMonths(monthsAmount - 1L);

        // janela do historico: do 1o dia do primeiro mes ate o fim do mes de referencia
        LocalDate historyStart = firstHistoryMonth.atDay(1);
        LocalDate historyEndExclusive = currentMonth.plusMonths(1).atDay(1);

        MonthlyStatsData currentStats = dashboardOutputPort.findStats(
                currentMonth.atDay(1), currentMonth.plusMonths(1).atDay(1), SALE_STATUSES);
        MonthlyStatsData previousStats = dashboardOutputPort.findStats(
                previousMonth.atDay(1), currentMonth.atDay(1), SALE_STATUSES);

        // top produtos e categorias usam a mesma janela do grafico de receita mensal
        List<TopProductData> topProducts = dashboardOutputPort.findTopSellingProducts(
                historyStart, historyEndExclusive, SALE_STATUSES, TOP_PRODUCTS_LIMIT);
        List<CategoryRevenueData> categories = dashboardOutputPort.findRevenueByCategory(
                historyStart, historyEndExclusive, SALE_STATUSES);
        List<MonthlyRevenueData> monthlyRevenue = dashboardOutputPort.findMonthlyRevenue(
                historyStart, historyEndExclusive, SALE_STATUSES);

        return new DashboardResponseDTO(
                buildSummary(currentStats, previousStats),
                buildTopSellingProducts(topProducts),
                buildRevenueByCategory(categories),
                buildMonthlyHistory(monthlyRevenue, firstHistoryMonth, monthsAmount)
        );
    }

    private SummaryDTO buildSummary(MonthlyStatsData current, MonthlyStatsData previous) {
        BigDecimal currentTicket = averageTicket(current);
        BigDecimal previousTicket = averageTicket(previous);

        return new SummaryDTO(
                new ValueCardDTO(
                        money(current.revenue()),
                        growth(current.revenue(), previous.revenue())
                ),
                new AmountCardDTO(
                        current.orders(),
                        growth(BigDecimal.valueOf(current.orders()), BigDecimal.valueOf(previous.orders()))
                ),
                new ValueCardDTO(
                        currentTicket,
                        growth(currentTicket, previousTicket)
                ),
                new AmountCardDTO(
                        current.customers(),
                        growth(BigDecimal.valueOf(current.customers()), BigDecimal.valueOf(previous.customers()))
                )
        );
    }

    private List<TopSellingProductDTO> buildTopSellingProducts(List<TopProductData> products) {
        return products.stream()
                .map(p -> new TopSellingProductDTO(p.id(), p.type(), p.name(), p.amount()))
                .toList();
    }

    private List<CategoryRevenueDTO> buildRevenueByCategory(List<CategoryRevenueData> categories) {
        BigDecimal total = categories.stream()
                .map(CategoryRevenueData::totalValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return categories.stream()
                .map(c -> new CategoryRevenueDTO(
                        c.type(),
                        money(c.totalValue()),
                        percentage(c.totalValue(), total)
                ))
                .toList();
    }

    // devolve sempre 'monthsAmount' pontos, preenchendo com zero os meses sem vendas
    private List<MonthlyRevenuePointDTO> buildMonthlyHistory(List<MonthlyRevenueData> data, YearMonth firstMonth, int monthsAmount) {
        Map<YearMonth, BigDecimal> revenueByMonth = new HashMap<>();
        for (MonthlyRevenueData item : data) {
            revenueByMonth.put(YearMonth.of(item.year(), item.month()), item.totalValue());
        }

        List<MonthlyRevenuePointDTO> history = new ArrayList<>();
        for (int i = 0; i < monthsAmount; i++) {
            YearMonth month = firstMonth.plusMonths(i);
            history.add(new MonthlyRevenuePointDTO(
                    month.atDay(1),
                    money(revenueByMonth.getOrDefault(month, BigDecimal.ZERO))
            ));
        }

        return history;
    }

    private BigDecimal averageTicket(MonthlyStatsData stats) {
        if (stats.orders() == 0) return money(BigDecimal.ZERO);

        return stats.revenue().divide(BigDecimal.valueOf(stats.orders()), 2, RoundingMode.HALF_UP);
    }

    // variacao percentual em relacao ao mes anterior (null quando nao existe base de comparacao)
    private BigDecimal growth(BigDecimal current, BigDecimal previous) {
        if (previous == null || previous.signum() == 0) return null;

        return current.subtract(previous)
                .multiply(ONE_HUNDRED)
                .divide(previous, 1, RoundingMode.HALF_UP);
    }

    private BigDecimal percentage(BigDecimal value, BigDecimal total) {
        if (total.signum() == 0) return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        return value.multiply(ONE_HUNDRED).divide(total, 2, RoundingMode.HALF_UP);
    }

    private BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
