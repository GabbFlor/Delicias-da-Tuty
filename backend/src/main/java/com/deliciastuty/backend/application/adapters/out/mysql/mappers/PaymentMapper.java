package com.deliciastuty.backend.application.adapters.out.mysql.mappers;

import com.deliciastuty.backend.application.adapters.out.mysql.PaymentEntity;
import com.deliciastuty.backend.application.domain.objects.Payment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PaymentMapper {
    private final OrderMapper orderMapper;

    public Payment toDomain(PaymentEntity entity) {
        if (entity == null) return null;

        Payment payment = new Payment();
        payment.setId(entity.getId());
        payment.setOrder(orderMapper.toDomain(entity.getOrder()));
        payment.setReceiptUrl(entity.getReceiptUrl());
        payment.setGrossValue(entity.getGrossValue());
        payment.setNetValue(entity.getNetValue());
        payment.setShippingCost(entity.getShippingCost());
        payment.setCreatedAt(entity.getCreatedAt());

        return payment;
    }

    public PaymentEntity toEntity(Payment payment) {
        if (payment == null) return null;

        PaymentEntity entity = new PaymentEntity();
        entity.setId(payment.getId());
        entity.setOrder(orderMapper.toEntity(payment.getOrder()));
        entity.setReceiptUrl(payment.getReceiptUrl());
        entity.setGrossValue(payment.getGrossValue());
        entity.setNetValue(payment.getNetValue());
        entity.setShippingCost(payment.getShippingCost());
        entity.setCreatedAt(payment.getCreatedAt());

        return entity;
    }
}
