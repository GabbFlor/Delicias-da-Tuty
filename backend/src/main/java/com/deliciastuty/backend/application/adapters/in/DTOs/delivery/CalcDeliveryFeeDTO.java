package com.deliciastuty.backend.application.adapters.in.DTOs.delivery;

import jakarta.validation.constraints.NotBlank;

public record CalcDeliveryFeeDTO(
        @NotBlank(message = "AddressId cannot be null")
        String addressId
) {
}
