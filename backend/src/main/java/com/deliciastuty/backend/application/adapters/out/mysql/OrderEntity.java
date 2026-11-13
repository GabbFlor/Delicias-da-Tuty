package com.deliciastuty.backend.application.adapters.out.mysql;


import com.deliciastuty.backend.application.domain.enums.DeliveryType;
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
    @Column(name = "id", length = 36, nullable = false)
    private String id;

    @Column(name = "date", nullable = false)
    private LocalDate date;

    @Column(name = "time", nullable = false)
    private LocalTime time;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private StatusOrder status;

    @Column(name = "payment_url", length = 512)
    private String paymentUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "deliveryType", nullable = true)
    private DeliveryType deliveryType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "address_id", nullable = true)
    private AddressEntity address;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = true)
    private UserEntity user;

    @Column(name = "totalValue", precision = 10, scale = 2)
    private BigDecimal totalValue;

    @Column(name = "secretIdentifier", nullable = false)
    private String secretIdentifier;

    @Column(name = "shippingCost", precision = 10, scale = 2)
    private BigDecimal shippingCost;
}
