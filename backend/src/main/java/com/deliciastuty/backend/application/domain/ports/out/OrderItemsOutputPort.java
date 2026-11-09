package com.deliciastuty.backend.application.domain.ports.out;

import com.deliciastuty.backend.application.domain.objects.OrderItems;

import java.util.List;

public interface OrderItemsOutputPort {
    List<OrderItems> saveAll(List<OrderItems> orderItems);

    List<OrderItems> findAllByOrderId(String order_id);
}
