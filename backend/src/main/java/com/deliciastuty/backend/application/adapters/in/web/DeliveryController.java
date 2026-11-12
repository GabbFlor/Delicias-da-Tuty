package com.deliciastuty.backend.application.adapters.in.web;

import com.deliciastuty.backend.application.adapters.in.DTOs.delivery.CalcDeliveryFeeDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.delivery.CalcDeliveryFeeResponseDTO;
import com.deliciastuty.backend.application.adapters.in.swaggerDoc.DeliveryDoc;
import com.deliciastuty.backend.application.domain.objects.User;
import com.deliciastuty.backend.application.domain.ports.in.DeliveryUseCases;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/shipping")
@RequiredArgsConstructor
public class DeliveryController implements DeliveryDoc {
    private final DeliveryUseCases deliveryUseCases;

    @Override
    @PostMapping("/calculate")
    public ResponseEntity<CalcDeliveryFeeResponseDTO> calcShipping(
            @RequestBody @Valid CalcDeliveryFeeDTO bodyDTO,
            @AuthenticationPrincipal(expression = "user") User user
    ) {
        CalcDeliveryFeeResponseDTO response = deliveryUseCases.calculateDeliveryFee(bodyDTO.addressId(), user.getId());

        return ResponseEntity.status(200).body(response);
    }
}
