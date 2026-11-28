package com.deliciastuty.backend.application.adapters.out.mysql;

import com.deliciastuty.backend.application.domain.enums.StatusOrder;
import com.deliciastuty.backend.application.domain.ports.out.dto.CategoryRevenueData;
import com.deliciastuty.backend.application.domain.ports.out.dto.TopProductData;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface OrderItemsJpa extends JpaRepository<OrderItemsEntity, String> {
    List<OrderItemsEntity> findAllByOrderId(String orderId);

    // dashboard: produtos mais vendidos (o limite vem pelo Pageable)
    @Query("""
            SELECT new com.deliciastuty.backend.application.domain.ports.out.dto.TopProductData(
                p.id,
                p.type,
                p.name,
                SUM(i.amount)
            )
            FROM OrderItemsEntity i
            JOIN i.product p
            JOIN i.order o
            WHERE o.status IN :statuses
            AND o.date >= :start
            AND o.date < :endExclusive
            GROUP BY p.id, p.type, p.name
            ORDER BY SUM(i.amount) DESC, p.name ASC
            """)
    List<TopProductData> findTopSellingProducts(
            @Param("start") LocalDate start,
            @Param("endExclusive") LocalDate endExclusive,
            @Param("statuses") Collection<StatusOrder> statuses,
            Pageable pageable
    );

    // dashboard: faturamento dos itens por categoria (usa o preco no momento da compra)
    @Query("""
            SELECT new com.deliciastuty.backend.application.domain.ports.out.dto.CategoryRevenueData(
                p.type,
                SUM(i.unitValue * i.amount)
            )
            FROM OrderItemsEntity i
            JOIN i.product p
            JOIN i.order o
            WHERE o.status IN :statuses
            AND o.date >= :start
            AND o.date < :endExclusive
            GROUP BY p.type
            ORDER BY SUM(i.unitValue * i.amount) DESC
            """)
    List<CategoryRevenueData> findRevenueByCategory(
            @Param("start") LocalDate start,
            @Param("endExclusive") LocalDate endExclusive,
            @Param("statuses") Collection<StatusOrder> statuses
    );
}
