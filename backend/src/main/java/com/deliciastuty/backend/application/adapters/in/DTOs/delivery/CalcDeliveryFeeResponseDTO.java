package com.deliciastuty.backend.application.adapters.in.DTOs.delivery;

import java.math.BigDecimal;

public record CalcDeliveryFeeResponseDTO(
        BigDecimal deliveryFee,
        BigDecimal distance,
        BigDecimal duration
) {
}
