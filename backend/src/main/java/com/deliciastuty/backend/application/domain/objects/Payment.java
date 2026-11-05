package com.deliciastuty.backend.application.domain.objects;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class Payment {
    private String id;

    private Order order;

    private String receiptUrl;

    // valor bruto
    private BigDecimal grossValue;

    // valor liquido
    private BigDecimal netValue;

    // frete
    private BigDecimal shippingCost;

    private LocalDateTime createdAt;
}
