package com.deliciastuty.backend.application.adapters.in.DTOs.webhooks;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record AddPaymentWebhookDTO(
        @JsonProperty("event_type") String eventType,
        @JsonProperty("order_nsu") String orderNsu,
        @JsonProperty("transaction_nsu") String transactionNsu,
        @JsonProperty("paid_amount") Integer paidAmount,
        @JsonProperty("amount") Integer amount,
        @JsonProperty("capture_method") String captureMethod,
        @JsonProperty("receipt_url") String receiptUrl,
        @JsonProperty("installments") Integer installments,
        @JsonProperty("invoice_slug") String invoiceSlug,
        List<WebhookItemDTO> items
) {
    public record WebhookItemDTO(
            String description,
            Integer price,
            Integer quantity
    ) {}
}
