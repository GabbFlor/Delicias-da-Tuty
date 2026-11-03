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
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class InfinitePay implements InfinitePayOutputPort {

    @Value("${INFINITE_PAY_API_KEY}")
    private String infinite_pay_api_key;

    private final RestClient.Builder restClientBuilder;

    // todo: mudar o link do infinite pay de String para variavel de ambiente
    private final String infinite_pay_base_url = "https://api.checkout.infinitepay.io";


    @Override
    public String createPaymentLink(String order_nsu, List<PaymentItemParam> productList, User user, DeliveryType deliveryType, Address address) {
        var costumerPayload = Map.of(
                "name", user.getName(),
                "email", user.getEmail(),
                "phone_number", user.getPhone()
        );

        var addressPayload = Map.of(
                "cep", address.getPostalCode(),
                "street", address.getStreet(),
                "number", address.getNumber(),
                "neighborhood", address.getNeighborhood(),
                "city", address.getCity(),
                "state", address.getState(),
                "complement", address.getComplement()
        );

        var optionsPayload = Map.of(
                "require_delivery_address", deliveryType == DeliveryType.DELIVERY,
                "single_payment", true,
                "valid_until", OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")).plusMinutes(15).toString(),
                "payment_methods_enabled", List.of("credit_card", "pix")
        );

        var payload = Map.of(
                "order_nsu", order_nsu,
                "redirect_url", "https://youtube.com",
                "items", productList,
                "customer", costumerPayload,
                "address", deliveryType == DeliveryType.DELIVERY ? addressPayload : null,
                "options", optionsPayload
                // todo = adicionar a chave relacionada ao webhook com "url" e "events"
        );

        var response = restClientBuilder.build()
                .post()
                .uri(infinite_pay_base_url + "/links")
                .header("X-Api-Key", infinite_pay_api_key)
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .body(Map.class);

        return response != null ? (String) response.get("url") : null;
    }
}
