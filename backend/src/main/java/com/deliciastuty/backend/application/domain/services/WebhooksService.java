package com.deliciastuty.backend.application.domain.services;

import com.deliciastuty.backend.application.adapters.in.DTOs.webhooks.AddPaymentWebhookDTO;
import com.deliciastuty.backend.application.domain.enums.DeliveryType;
import com.deliciastuty.backend.application.domain.enums.StatusOrder;
import com.deliciastuty.backend.application.domain.exceptions.UnprocessableWebhookException;
import com.deliciastuty.backend.application.domain.objects.Order;
import com.deliciastuty.backend.application.domain.objects.OrderItems;
import com.deliciastuty.backend.application.domain.objects.Payment;
import com.deliciastuty.backend.application.domain.ports.in.WebhooksUseCases;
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
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class WebhooksService implements WebhooksUseCases {
    private final OrderOutputPort orderOutputPort;
    private final PaymentOutputPort paymentOutputPort;
    private final OrderItemsOutputPort orderItemsOutputPort;
    private final ProductOutputPort productOutputPort;

    @Override
    public void processPayment(AddPaymentWebhookDTO bodyDTO) {
        // verifica validade de "order_nsu"
        Order order = orderOutputPort.findById(bodyDTO.orderNsu()).orElseThrow(() ->
                new UnprocessableWebhookException("order_nsu is not valid"));

        switch (bodyDTO.eventType()) {
            case "paid":
                successfullyPayment(order, bodyDTO.amount(), bodyDTO.paidAmount(), bodyDTO.receiptUrl());
                break;
            case "canceled":
                cancelledPayment(order);
                break;
            case "refunded":
                break;
            default:
                throw new UnprocessableWebhookException("metod is not valid");
        }
    }

    @Transactional
    private void successfullyPayment(Order order, Integer grossValueCents, Integer netValueCents, String receiptUrl) {
        // garantindo indepondencia
        if (order.getStatus() != StatusOrder.PENDING_PAYMENT) return;


        BigDecimal grossValue = centsToBigDecimal(grossValueCents);
        BigDecimal netValue = centsToBigDecimal(netValueCents);

        Payment payment = Payment.builder()
                .order(order)
                .receiptUrl(receiptUrl)
                .grossValue(grossValue)
                .netValue(netValue)
                .build();

        paymentOutputPort.save(payment);

        order.setStatus(StatusOrder.PREPARING);

        orderOutputPort.save(order);
    }

    @Transactional
    private void cancelledPayment(Order order) {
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


    private BigDecimal centsToBigDecimal(Integer cents) {
        if (cents == null) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(cents).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
}
