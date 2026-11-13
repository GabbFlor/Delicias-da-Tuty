package com.deliciastuty.backend.application.adapters.out.mysql;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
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
}
