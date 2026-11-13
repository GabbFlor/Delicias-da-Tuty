package com.deliciastuty.backend.application.adapters.out.mysql;

import com.deliciastuty.backend.application.adapters.out.mysql.mappers.OrderMapper;
import com.deliciastuty.backend.application.domain.exceptions.OrderNotFoundException;
import com.deliciastuty.backend.application.domain.objects.Order;
import com.deliciastuty.backend.application.domain.ports.out.OrderOutputPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class OrderRepository implements OrderOutputPort {
    private final OrderJpa orderJpa;
    private final OrderMapper orderMapper;

    @Override
    public Order save(Order order) {
        return orderMapper.toDomain(orderJpa.save(orderMapper.toEntity(order)));
    }

    @Override
    public Optional<Order> findByIdAndUser(String id, String user_id) {
        return orderJpa.findByIdAndUserId(id, user_id).map(orderMapper::toDomain);
    }

    @Override
    public Optional<Order> findById(String id) {
        return orderJpa.findById(id).map(orderMapper::toDomain);
    }

    @Override
    public Optional<Order> findBySecretIdentifier(String secretIdentifier) {
        return orderJpa.findBySecretIdentifier(secretIdentifier).map(orderMapper::toDomain);
    }

    @Override
    public List<Order> findExpiredOrders(LocalDateTime threshold) {
        return orderJpa.findExpiredPendingOrder(threshold)
                .stream()
                .map(orderMapper::toDomain)
                .toList();
    }


}
