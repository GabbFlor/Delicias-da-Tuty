package com.deliciastuty.backend.application.domain.ports.in;

import com.deliciastuty.backend.application.domain.objects.Order;

public interface PaymentUseCases {
    void successfullyPayment(Order order, Integer grossValueCents, Integer netValueCents, Integer shippingValueCents, String receiptUrl);

    void cancelledPayment(Order order);

    void refundedPayment(Order order);
}
