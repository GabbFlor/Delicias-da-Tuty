package com.deliciastuty.backend.application.adapters.out;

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
@Table(
        name = "products",
        indexes = {
                @Index(name = "idx_product_type", columnList = "type"),
                @Index(name = "idx_product_name", columnList = "name"),
                @Index(name = "idx_product_type_name", columnList = "type, name")
        }
)
public class ProductEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "value", precision = 10, scale = 2)
    private BigDecimal value;

    @Column(name = "type", nullable = false)
    private String type;

    @Column(name = "amount", nullable = false)
    private Integer amount;

    @Column(name = "description", columnDefinition = "TEXT", nullable = true)
    private String description;
}
