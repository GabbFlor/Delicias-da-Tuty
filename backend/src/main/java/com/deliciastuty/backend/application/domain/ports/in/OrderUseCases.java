package com.deliciastuty.backend.application.domain.ports.in;

import com.deliciastuty.backend.application.adapters.in.DTOs.order.CreateOrderDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.order.CreateOrderResponseDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.order.GetOrderResponseDTO;
import com.deliciastuty.backend.application.domain.objects.User;

public interface OrderUseCases {
    CreateOrderResponseDTO createOrder(CreateOrderDTO body, User user);

    GetOrderResponseDTO getOneOrder(String id, User user);

    CreateOrderResponseDTO advanceOrderStatus(String orderId);
}
