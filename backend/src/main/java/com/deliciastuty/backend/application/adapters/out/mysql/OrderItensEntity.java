package com.deliciastuty.backend.application.adapters.out.mysql;


import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder

@Data
@Entity
@Table(name = "orderItens")
public class OrderItensEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private OrderEntity order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private ProductEntity product;

    @Column(name = "amount", nullable = false)
    private Integer amount;

    @Column(name = "unitValue", precision = 10, scale = 2)
    private BigDecimal unitValue;
}
