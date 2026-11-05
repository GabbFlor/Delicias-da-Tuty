package com.deliciastuty.backend.application.adapters.out.mysql;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder

@Data
@Entity
@Table(
        name = "payments",
        indexes = {
            @Index(name = "idx_payments_order_id", columnList = "order_id"),
            @Index(name = "idx_payments_gross_net", columnList = "gross_value, net_value")
        }
)
public class PaymentEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", referencedColumnName = "id", nullable = false, unique = true)
    private OrderEntity order;

    @Column(name = "receipt_url")
    private String receiptUrl;

    @Column(name = "gross_value", precision = 10, scale = 2, nullable = false)
    private BigDecimal grossValue;

    @Column(name = "net_value", precision = 10, scale = 2, nullable = false)
    private BigDecimal netValue;

    @Column(name = "shippingCost", precision = 10, scale = 2)
    private BigDecimal shippingCost;

    @CreationTimestamp
    @Column(name = "createdAt", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
