package com.deliciastuty.backend.application.adapters.in.DTOs.order;

import com.deliciastuty.backend.application.adapters.in.DTOs.address.AddAddressResponseDTO;
import com.deliciastuty.backend.application.domain.enums.DeliveryType;
import com.deliciastuty.backend.application.domain.enums.StatusOrder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public record GetOrderResponseDTO(
        String id,
        StatusOrder status,
        DeliveryType deliveryType,
        BigDecimal totalValue,
        BigDecimal shippingValue,
        String paymentUrl,
        LocalDate date,
        LocalTime time,
        AddAddressResponseDTO selectedAddress,
        List<ItemsOrderTemplate> items
) {
}
