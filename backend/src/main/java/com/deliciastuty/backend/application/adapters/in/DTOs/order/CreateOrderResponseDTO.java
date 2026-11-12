package com.deliciastuty.backend.application.adapters.in.DTOs.order;

import com.deliciastuty.backend.application.adapters.in.DTOs.address.AddAddressResponseDTO;
import com.deliciastuty.backend.application.domain.enums.DeliveryType;
import com.deliciastuty.backend.application.domain.enums.StatusOrder;
import com.deliciastuty.backend.application.domain.objects.Address;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record CreateOrderResponseDTO(
        String orderId,
        StatusOrder status,
        BigDecimal totalAmount,
        BigDecimal shippingValue,
        String paymentUrl,
        DeliveryType deliveryType,
        AddAddressResponseDTO addressSelected,
        LocalDate date,
        LocalTime time
) {
}
