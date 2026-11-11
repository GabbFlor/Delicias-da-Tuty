package com.deliciastuty.backend.application.adapters.in.DTOs.delivery;

import java.math.BigDecimal;

public record CalcDeliveryFeeResponseDTO(
        BigDecimal DeliveryFee,
        BigDecimal distance,
        BigDecimal duration
) {
}
