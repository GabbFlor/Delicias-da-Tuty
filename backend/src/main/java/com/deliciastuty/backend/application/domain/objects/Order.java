package com.deliciastuty.backend.application.domain.objects;

import com.deliciastuty.backend.application.domain.enums.DeliveryType;
import com.deliciastuty.backend.application.domain.enums.StatusOrder;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class Order {
    private String id;

    private LocalDate date;

    private LocalTime time;

    private StatusOrder status;

    private String paymentUrl;

    private DeliveryType deliveryType;

    private Address address;

    private User user;

    private BigDecimal totalValue;

    private String secretIdentifier;

    private BigDecimal shippingCost;
}
