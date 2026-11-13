package com.deliciastuty.backend.application.adapters.out.mysql.mappers;

import com.deliciastuty.backend.application.adapters.out.mysql.OrderEntity;
import com.deliciastuty.backend.application.domain.objects.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderMapper {
    private final AddressMapper addressMapper;
    private final UserMapper userMapper;

    public Order toDomain(OrderEntity entity) {
        if (entity == null) return null;

        Order order = new Order();
        order.setId(entity.getId());
        order.setDate(entity.getDate());
        order.setTime(entity.getTime());
        order.setStatus(entity.getStatus());
        order.setPaymentUrl(entity.getPaymentUrl());
        order.setDeliveryType(entity.getDeliveryType());
        order.setAddress(addressMapper.toDomain(entity.getAddress()));
        order.setUser(userMapper.toDomain(entity.getUser()));
        order.setTotalValue(entity.getTotalValue());
        order.setSecretIdentifier(entity.getSecretIdentifier());
        order.setShippingCost(entity.getShippingCost());

        return order;
    }

    public OrderEntity toEntity(Order order) {
        if (order == null) return null;

        OrderEntity entity = new OrderEntity();
        entity.setId(order.getId());
        entity.setDate(order.getDate());
        entity.setTime(order.getTime());
        entity.setStatus(order.getStatus());
        entity.setPaymentUrl(order.getPaymentUrl());
        entity.setDeliveryType(order.getDeliveryType());
        entity.setAddress(addressMapper.toEntity(order.getAddress()));
        entity.setUser(userMapper.toEntity(order.getUser()));
        entity.setTotalValue(order.getTotalValue());
        entity.setSecretIdentifier(order.getSecretIdentifier());
        entity.setShippingCost(order.getShippingCost());

        return entity;
    }
}
