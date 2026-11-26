package com.deliciastuty.backend.application.domain.ports.out;

import com.deliciastuty.backend.application.domain.enums.StatusOrder;
import com.deliciastuty.backend.application.domain.ports.out.dto.CategoryRevenueData;
import com.deliciastuty.backend.application.domain.ports.out.dto.MonthlyRevenueData;
import com.deliciastuty.backend.application.domain.ports.out.dto.MonthlyStatsData;
import com.deliciastuty.backend.application.domain.ports.out.dto.TopProductData;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

// todos os periodos seguem o formato [start, endExclusive)
public interface DashboardOutputPort {
    // receita, quantidade de pedidos e quantidade de clientes distintos do periodo
    MonthlyStatsData findStats(LocalDate start, LocalDate endExclusive, Collection<StatusOrder> statuses);

    // receita agrupada por mes (meses sem nenhum pedido nao vem na lista)
    List<MonthlyRevenueData> findMonthlyRevenue(LocalDate start, LocalDate endExclusive, Collection<StatusOrder> statuses);

    // produtos mais vendidos (soma das quantidades), do maior para o menor
    List<TopProductData> findTopSellingProducts(LocalDate start, LocalDate endExclusive, Collection<StatusOrder> statuses, int limit);

    // faturamento dos itens agrupado por categoria, do maior para o menor
    List<CategoryRevenueData> findRevenueByCategory(LocalDate start, LocalDate endExclusive, Collection<StatusOrder> statuses);
}
