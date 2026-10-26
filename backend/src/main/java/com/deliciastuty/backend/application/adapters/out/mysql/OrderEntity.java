package com.deliciastuty.backend.application.adapters.out.mysql;


import com.deliciastuty.backend.application.domain.enums.StatusOrder;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder

@Entity
@Table(
        name = "orders",
        indexes = {
                // indice para a pagina de pedidos do cliente
                @Index(name = "idx_orders_user_date_time", columnList = "user_id, date DESC, time DESC"),

                // indice para a pagina de admin de pedidos
                @Index(name = "idx_orders_status_date_time", columnList = "status, date DESC, time DESC")
        }
)
public class OrderEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "date", nullable = false)
    private LocalDate date;

    @Column(name = "time", nullable = false)
    private LocalTime time;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private StatusOrder status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "address_id", nullable = false)
    private AddressEntity address;

    @Column(name = "totalValue", precision = 10, scale = 2)
    private BigDecimal totalValue;
}
