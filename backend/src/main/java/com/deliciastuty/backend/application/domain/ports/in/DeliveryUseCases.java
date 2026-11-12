package com.deliciastuty.backend.application.domain.ports.in;

import com.deliciastuty.backend.application.adapters.in.DTOs.delivery.CalcDeliveryFeeResponseDTO;

public interface DeliveryUseCases {
    CalcDeliveryFeeResponseDTO calculateDeliveryFee(String addressId, String userId);
}
