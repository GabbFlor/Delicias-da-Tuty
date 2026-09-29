package com.deliciastuty.backend.application.adapters.in.DTOs;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record AddProductDTO(
        @NotBlank(message = "Street cannot be null")
        String name,

        @NotNull(message = "Value cannot be null")
        @Positive(message = "Value must be greater than zero")
        @Digits(integer = 8, fraction = 2, message = "Value must be a valid monetary format (e.g. 12345678.99)")
        BigDecimal value,

        @NotBlank(message = "Street cannot be null")
        String type,

        @NotNull(message = "Amount cannot be null")
        @Min(value = 0, message = "Amount cannot be negative")
        Integer amount,

        String description
) {
}
