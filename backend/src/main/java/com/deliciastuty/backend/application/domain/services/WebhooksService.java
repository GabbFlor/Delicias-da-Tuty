package com.deliciastuty.backend.application.domain.services;

import com.deliciastuty.backend.application.adapters.in.DTOs.webhooks.AddPaymentWebhookDTO;
import com.deliciastuty.backend.application.domain.exceptions.UnprocessableWebhookException;
import com.deliciastuty.backend.application.domain.objects.Order;
import com.deliciastuty.backend.application.domain.ports.in.PaymentUseCases;
import com.deliciastuty.backend.application.domain.ports.in.WebhooksUseCases;
import com.deliciastuty.backend.application.domain.ports.out.OrderOutputPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WebhooksService implements WebhooksUseCases {
    private final OrderOutputPort orderOutputPort;
    private final PaymentUseCases paymentUseCases;


    @Override
    public void processPayment(AddPaymentWebhookDTO bodyDTO) {
        // verifica validade de "order_nsu"
        Order order = orderOutputPort.findBySecretIdentifier(bodyDTO.orderNsu()).orElseThrow(() ->
                new UnprocessableWebhookException("order_nsu is not valid"));

        switch (bodyDTO.eventType()) {
            case "paid":
                Integer shippingValueCents = extractShippingCents(bodyDTO.items());

                paymentUseCases.successfullyPayment(
                        order,
                        bodyDTO.amount(),
                        bodyDTO.paidAmount(),
                        shippingValueCents,
                        bodyDTO.receiptUrl());

                break;
            case "canceled":
                paymentUseCases.cancelledPayment(order);
                break;
            case "refunded":
                paymentUseCases.refundedPayment(order);
                break;
            default:
                throw new UnprocessableWebhookException("metod is not valid");
        }
    }

    private Integer extractShippingCents(List<AddPaymentWebhookDTO.WebhookItemDTO> items) {
        if (items == null || items.isEmpty()) {
            return 0;
        }

        return items.stream()
                .filter(item -> "Frete".equalsIgnoreCase(item.description()))
                .map(AddPaymentWebhookDTO.WebhookItemDTO::price)
                .findFirst()
                .orElse(0);
    }
}
