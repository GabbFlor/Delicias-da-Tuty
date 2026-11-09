package com.deliciastuty.backend.application.adapters.out.mysql.mappers;

import com.deliciastuty.backend.application.adapters.out.mysql.OrderItemsEntity;
import com.deliciastuty.backend.application.domain.objects.OrderItems;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderItemsMapper {
    private final ProductMapper productMapper;
    private final OrderMapper orderMapper;

    public OrderItems toDomain(OrderItemsEntity entity) {
        if(entity == null) return null;

        OrderItems orderItens = new OrderItems();
        orderItens.setId(entity.getId());
        orderItens.setOrder(orderMapper.toDomain(entity.getOrder()));
        orderItens.setProduct(productMapper.toDomain(entity.getProduct()));
        orderItens.setAmount(entity.getAmount());
        orderItens.setUnitValue(entity.getUnitValue());

        return orderItens;
    }

    public OrderItemsEntity toEntity(OrderItems orderItens) {
        if(orderItens == null) return null;

        OrderItemsEntity entity = new OrderItemsEntity();
        entity.setId(orderItens.getId());
        entity.setOrder(orderMapper.toEntity(orderItens.getOrder()));
        entity.setProduct(productMapper.toEntity(orderItens.getProduct()));
        entity.setAmount(orderItens.getAmount());
        entity.setUnitValue(orderItens.getUnitValue());

        return entity;
    }
}
