package com.deliciastuty.backend.application.adapters.out.mysql;

import com.deliciastuty.backend.application.adapters.out.mysql.mappers.PaymentMapper;
import com.deliciastuty.backend.application.domain.objects.Payment;
import com.deliciastuty.backend.application.domain.ports.out.PaymentOutputPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PaymentRepository implements PaymentOutputPort {
    private final PaymentJpa paymentJpa;
    private final PaymentMapper paymentMapper;

    @Override
    public Payment save(Payment payment) {
        return paymentMapper.toDomain(paymentJpa.save(paymentMapper.toEntity(payment)));
    }

    @Override
    public Optional<Payment> findByOrderId(String id) {
        return paymentJpa.findByOrderId(id).map(paymentMapper::toDomain);
    }
}
