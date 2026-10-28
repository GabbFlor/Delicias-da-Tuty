package com.deliciastuty.backend.application.domain.ports.out;

import com.deliciastuty.backend.application.domain.objects.Order;

public interface OrderOutputPort {
    Order save (Order order);
}
