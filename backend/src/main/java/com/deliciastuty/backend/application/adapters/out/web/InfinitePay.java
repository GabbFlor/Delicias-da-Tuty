package com.deliciastuty.backend.application.adapters.out.web;

import com.deliciastuty.backend.application.domain.enums.DeliveryType;
import com.deliciastuty.backend.application.domain.objects.Address;
import com.deliciastuty.backend.application.domain.objects.User;
import com.deliciastuty.backend.application.domain.ports.out.InfinitePayOutputPort;
import com.deliciastuty.backend.application.domain.ports.out.dto.PaymentItemParam;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class InfinitePay implements InfinitePayOutputPort {

    @Value("${INFINITE_PAY_API_KEY}")
    private String infinite_pay_api_key;

    @Value("${INFINITE_PAY_BASE_URL}")
    private String infinite_pay_base_url;

    @Value("${MIN_TO_EXPIRE_PAYMENT}")
    private Integer min_to_expire_payment;

    @Value("${INFINITE_PAY_REDIRECT_URL}")
    private String infinite_pay_redirect_url;

    @Value("${INFINITE_PAY_WEBHOOK_URL}")
    private String infinite_pay_webhook_url;

    private final RestClient.Builder restClientBuilder;

    @Override
    public String createPaymentLink(String order_nsu, List<PaymentItemParam> productList, User user, DeliveryType deliveryType, Address address) {
        var costumerPayload = Map.of(
                "name", user.getName(),
                "email", user.getEmail(),
                "phone_number", user.getPhone()
        );

        Map<String, Object> addressPayload = null;
        if (deliveryType == DeliveryType.DELIVERY && address != null) {
            addressPayload = new HashMap<>();
            addressPayload.put("cep", address.getPostalCode());
            addressPayload.put("street", address.getStreet());
            addressPayload.put("number", address.getNumber());
            addressPayload.put("neighborhood", address.getNeighborhood());
            addressPayload.put("city", address.getCity());
            addressPayload.put("state", address.getState() != null ? address.getState().name() : null);
            addressPayload.put("complement", address.getComplement());
        }

        var optionsPayload = Map.of(
                "require_delivery_address", deliveryType == DeliveryType.DELIVERY,
                "single_payment", true,
                "valid_until", OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")).plusMinutes(min_to_expire_payment).toString(),
                "payment_methods_enabled", List.of("credit_card", "pix")
        );

        var webhookPayload = Map.of(
                "url", infinite_pay_webhook_url,
                "events", List.of("paid", "refunded", "canceled")
        );

        // O payload principal precisa aceitar a chave "address" como null se não for entrega
        Map<String, Object> payload = new HashMap<>();
        payload.put("order_nsu", order_nsu);
        payload.put("redirect_url", infinite_pay_redirect_url);
        payload.put("items", productList);
        payload.put("customer", costumerPayload);
        payload.put("address", addressPayload);
        payload.put("options", optionsPayload);
        payload.put("webhook", webhookPayload);

        try {
            var response = restClientBuilder.build()
                    .post()
                    .uri(infinite_pay_base_url + "/links")
                    .header("X-Api-Key", infinite_pay_api_key)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .body(Map.class);

            return response != null ? (String) response.get("url") : null;
        } catch (org.springframework.web.client.RestClientResponseException e) {
            System.out.println("=== ERRO DA API (HTTP STATUS) ===");
            System.out.println("Status HTTP: " + e.getStatusCode());
            System.out.println("Body: " + e.getResponseBodyAsString());
            throw e;
        } catch (org.springframework.web.client.ResourceAccessException e) {
            System.out.println("=== ERRO DE REDE / I/O ===");
            System.out.println("Mensagem: " + e.getMessage());
            System.out.println("Causa raiz: " + (e.getCause() != null ? e.getCause().getMessage() : "Sem causa interna"));
            e.printStackTrace();
            throw e;
        }
    }
}
