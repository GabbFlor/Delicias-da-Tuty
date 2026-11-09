package com.deliciastuty.backend.application.adapters.in.DTOs.order;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record OrderTemplate(
        @NotBlank(message = "Product id is required.")
        String id,

        @NotNull(message = "Amount is required.")
        @Min(value = 1, message = "Amount must be at least 1")
        Integer amount
) {
}
