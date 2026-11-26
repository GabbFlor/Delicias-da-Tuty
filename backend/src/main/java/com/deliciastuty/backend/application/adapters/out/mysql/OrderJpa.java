package com.deliciastuty.backend.application.adapters.out.mysql;

import com.deliciastuty.backend.application.domain.enums.StatusOrder;
import com.deliciastuty.backend.application.domain.ports.out.dto.MonthlyRevenueData;
import com.deliciastuty.backend.application.domain.ports.out.dto.MonthlyStatsData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OrderJpa extends JpaRepository<OrderEntity, String> {
    Optional<OrderEntity> findByIdAndUserId(String id, String userId);

    @Query("""
            SELECT o FROM OrderEntity o
            LEFT JOIN FETCH o.user
            LEFT JOIN FETCH o.address
            WHERE o.status = com.deliciastuty.backend.application.domain.enums.StatusOrder.PENDING_PAYMENT
            AND TIMESTAMP(o.date, o.time) <= :threshold
            """)
    List<OrderEntity> findExpiredPendingOrder(@Param("threshold")LocalDateTime threshold);

    Optional<OrderEntity> findBySecretIdentifier(String secretIdentifier);

    // dashboard: receita, total de pedidos e clientes distintos no periodo
    @Query("""
            SELECT new com.deliciastuty.backend.application.domain.ports.out.dto.MonthlyStatsData(
                SUM(o.totalValue),
                COUNT(o),
                COUNT(DISTINCT o.user.id)
            )
            FROM OrderEntity o
            WHERE o.status IN :statuses
            AND o.date >= :start
            AND o.date < :endExclusive
            """)
    MonthlyStatsData findStatsBetween(
            @Param("start") LocalDate start,
            @Param("endExclusive") LocalDate endExclusive,
            @Param("statuses") Collection<StatusOrder> statuses
    );

    // dashboard: receita agrupada por mes
    @Query("""
            SELECT new com.deliciastuty.backend.application.domain.ports.out.dto.MonthlyRevenueData(
                YEAR(o.date),
                MONTH(o.date),
                SUM(o.totalValue)
            )
            FROM OrderEntity o
            WHERE o.status IN :statuses
            AND o.date >= :start
            AND o.date < :endExclusive
            GROUP BY YEAR(o.date), MONTH(o.date)
            ORDER BY YEAR(o.date), MONTH(o.date)
            """)
    List<MonthlyRevenueData> findMonthlyRevenueBetween(
            @Param("start") LocalDate start,
            @Param("endExclusive") LocalDate endExclusive,
            @Param("statuses") Collection<StatusOrder> statuses
    );
}
