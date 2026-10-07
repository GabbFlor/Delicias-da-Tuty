package com.deliciastuty.backend.application.adapters.in.DTOs.product;

import com.deliciastuty.backend.application.domain.enums.ProductType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record AddProductDTO(
        @NotBlank(message = "Name cannot be null")
        String name,

        @NotNull(message = "Value cannot be null")
        @Positive(message = "Value must be greater than zero")
        @Digits(integer = 8, fraction = 2, message = "Value must be a valid monetary format (e.g. 12345678.99)")
        BigDecimal value,

        @NotNull(message = "type cannot be null")
        ProductType type,

        @NotNull(message = "Amount cannot be null")
        @Min(value = 0, message = "Amount cannot be negative")
        Integer amount,

        String description
) {
}
