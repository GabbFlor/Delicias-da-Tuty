package com.deliciastuty.backend.application.adapters.in.web;

import com.deliciastuty.backend.application.adapters.in.DTOs.webhooks.AddPaymentWebhookDTO;
import com.deliciastuty.backend.application.adapters.in.swaggerDoc.WebhooksDoc;
import com.deliciastuty.backend.application.domain.ports.in.WebhooksUseCases;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/webhooks")
@RequiredArgsConstructor
public class WebhooksController implements WebhooksDoc {
    private final WebhooksUseCases webhooksUseCases;

    @Override
    @PostMapping("/payment")
    public ResponseEntity<Void> receivePaymentWebhook(
            @RequestBody AddPaymentWebhookDTO bodyDTO
    ) {
        webhooksUseCases.processPayment(bodyDTO);

        return ResponseEntity.status(200).body(null);
    }
}
