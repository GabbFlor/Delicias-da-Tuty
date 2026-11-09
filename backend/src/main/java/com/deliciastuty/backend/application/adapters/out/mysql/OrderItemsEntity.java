package com.deliciastuty.backend.application.adapters.out.mysql;


import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder

@Entity
@Table(
        name = "orderItens",
        indexes = {
                // ajuda a buscar informacoes de um pedido em especifico
                @Index(name = "idx_order_items_order_id", columnList = "order_id"),

                // util se for fazer um relatorio de vendas no futuro talvez
                @Index(name = "idx_order_items_product_id", columnList = "product_id")
        }
)
public class OrderItemsEntity {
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
