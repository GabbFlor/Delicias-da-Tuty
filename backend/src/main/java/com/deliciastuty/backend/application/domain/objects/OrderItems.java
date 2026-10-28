package com.deliciastuty.backend.application.domain.objects;

import lombok.*;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class OrderItems {
    private String id;

    private Order order;

    private Product product;

    private Integer amount;

    // snapshot de preco
    // evita inconsistencia se o valor do produto mudar no dia seguinte por exemplo
    private BigDecimal unitValue;
}
