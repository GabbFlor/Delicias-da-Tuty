package com.deliciastuty.backend.application.domain.ports.out;

import com.deliciastuty.backend.application.domain.objects.Payment;

import java.util.Optional;

public interface PaymentOutputPort {
    Payment save(Payment payment);

    Optional<Payment> findByOrderId(String id);
}
