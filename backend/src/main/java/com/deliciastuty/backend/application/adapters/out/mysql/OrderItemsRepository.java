package com.deliciastuty.backend.application.adapters.out.mysql;

import com.deliciastuty.backend.application.adapters.out.mysql.mappers.OrderItemsMapper;
import com.deliciastuty.backend.application.domain.objects.OrderItems;
import com.deliciastuty.backend.application.domain.ports.out.OrderItemsOutputPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class OrderItemsRepository implements OrderItemsOutputPort {
    private final OrderItemsJpa orderItensJpa;
    private final OrderItemsMapper orderItensMapper;

    @Override
    public List<OrderItems> saveAll(List<OrderItems> orderItems) {
        List<OrderItemsEntity> orderItemsList = orderItems.stream()
                .map(orderItensMapper::toEntity)
                .toList();

        return orderItensJpa.saveAll(orderItemsList)
                .stream()
                .map(orderItensMapper::toDomain)
                .toList();
    }

    @Override
    public List<OrderItems> findAllByOrderId(String order_id) {
        return orderItensJpa.findAllByOrderId(order_id)
                .stream()
                .map(orderItensMapper::toDomain)
                .toList();
    }
}
