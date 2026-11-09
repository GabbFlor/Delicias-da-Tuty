package com.deliciastuty.backend.application.domain.ports.in;

import com.deliciastuty.backend.application.adapters.in.DTOs.webhooks.AddPaymentWebhookDTO;

public interface WebhooksUseCases {
    void processPayment(AddPaymentWebhookDTO bodyDTO);
}
