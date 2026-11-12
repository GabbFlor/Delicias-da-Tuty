package com.deliciastuty.backend.application.domain.services;

import com.deliciastuty.backend.application.domain.enums.StatusOrder;
import com.deliciastuty.backend.application.domain.objects.Order;
import com.deliciastuty.backend.application.domain.objects.OrderItems;
import com.deliciastuty.backend.application.domain.objects.Payment;
import com.deliciastuty.backend.application.domain.ports.in.PaymentUseCases;
import com.deliciastuty.backend.application.domain.ports.out.OrderItemsOutputPort;
import com.deliciastuty.backend.application.domain.ports.out.OrderOutputPort;
import com.deliciastuty.backend.application.domain.ports.out.PaymentOutputPort;
import com.deliciastuty.backend.application.domain.ports.out.ProductOutputPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService implements PaymentUseCases {
    private final OrderOutputPort orderOutputPort;
    private final PaymentOutputPort paymentOutputPort;
    private final OrderItemsOutputPort orderItemsOutputPort;
    private final ProductOutputPort productOutputPort;

    @Override
    @Transactional
    public void successfullyPayment(Order order, Integer grossValueCents, Integer netValueCents, Integer shippingValueCents, String receiptUrl) {
        // garantindo indepondencia
        if (order.getStatus() != StatusOrder.PENDING_PAYMENT) return;


        BigDecimal grossValue = centsToBigDecimal(grossValueCents);
        BigDecimal netValue = centsToBigDecimal(netValueCents);
        BigDecimal shippingCost = centsToBigDecimal(shippingValueCents);

        Payment payment = Payment.builder()
                .order(order)
                .receiptUrl(receiptUrl)
                .grossValue(grossValue)
                .netValue(netValue)
                .shippingCost(shippingCost)
                .build();

        paymentOutputPort.save(payment);

        order.setStatus(StatusOrder.PREPARING);

        orderOutputPort.save(order);
    }

    @Override
    @Transactional
    public void cancelledPayment(Order order) {
        // garantindo indepondencia
        if (order.getStatus() != StatusOrder.PENDING_PAYMENT) return;

        // devolve cada produto envolvido no pedido
        List<OrderItems> items = orderItemsOutputPort.findAllByOrderId(order.getId());
        for (OrderItems item : items) {
            productOutputPort.addProduct(item.getProduct().getId(), item.getAmount());
        }

        order.setStatus(StatusOrder.CANCELLED);
        orderOutputPort.save(order);
    }

    @Override
    @Transactional
    public void refundedPayment(Order order) {
        StatusOrder currentStatus = order.getStatus();

        // garantindo indepondencia
        if (currentStatus == StatusOrder.REFUNDED || currentStatus == StatusOrder.CANCELLED) return;

        // estorno com recontagem do estoque (se ainda nao saiu da cozinha)
        if (currentStatus == StatusOrder.PENDING_PAYMENT || currentStatus == StatusOrder.PREPARING) {
            List<OrderItems> items = orderItemsOutputPort.findAllByOrderId(order.getId());

            for (OrderItems item : items) {
                productOutputPort.addProduct(item.getProduct().getId(), item.getAmount());
            }
        }

        // se tiver saido da cozinha, nao retorna estoque
        order.setStatus(StatusOrder.REFUNDED);
        orderOutputPort.save(order);
    }

    private BigDecimal centsToBigDecimal(Integer cents) {
        if (cents == null) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(cents).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
}
