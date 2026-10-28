package com.deliciastuty.backend.application.adapters.out.mysql;

import com.deliciastuty.backend.application.adapters.out.mysql.mappers.OrderMapper;
import com.deliciastuty.backend.application.domain.objects.Order;
import com.deliciastuty.backend.application.domain.ports.out.OrderOutputPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderRepository implements OrderOutputPort {
    private final OrderJpa orderJpa;
    private final OrderMapper orderMapper;

    @Override
    public Order save(Order order) {
        return orderMapper.toDomain(orderJpa.save(orderMapper.toEntity(order)));
    }
}
