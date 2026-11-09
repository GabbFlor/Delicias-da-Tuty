package com.deliciastuty.backend.application.adapters.in.DTOs.order;

import com.deliciastuty.backend.application.domain.enums.DeliveryType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CreateOrderDTO(
    @NotNull(message = "Order items list is requires")
    @NotEmpty(message = "Order list must contains at last one item")
    @Valid
    List<OrderTemplate> data,

    @NotNull(message = "Delivery type is required")
    DeliveryType deliveryType,

    String address_id
) {
}
