package com.deliciastuty.backend.application.adapters.in.web;

import com.deliciastuty.backend.application.adapters.in.DTOs.order.CreateOrderDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.order.CreateOrderResponseDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.order.GetOrderResponseDTO;
import com.deliciastuty.backend.application.adapters.in.swaggerDoc.OrderDoc;
import com.deliciastuty.backend.application.domain.objects.User;
import com.deliciastuty.backend.application.domain.ports.in.OrderUseCases;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/v1/order")
@RequiredArgsConstructor
public class OrderController implements OrderDoc {
    private final OrderUseCases orderUseCases;

    @Override
    @PostMapping
    public ResponseEntity<CreateOrderResponseDTO> createNewOrder(
            @RequestBody @Valid CreateOrderDTO bodyDTO,
            @AuthenticationPrincipal(expression = "user") User user
            ) {
        CreateOrderResponseDTO response = orderUseCases.createOrder(bodyDTO, user);

        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(response.orderId())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<GetOrderResponseDTO> searchOrderById(
            @PathVariable("id") String id,
            @AuthenticationPrincipal(expression = "user") User user
    ) {
        GetOrderResponseDTO response = orderUseCases.getOneOrder(id, user);
        return ResponseEntity.status(200).body(response);
    }

    @PatchMapping("/{id}/advance-status")
    public ResponseEntity<CreateOrderResponseDTO> updateOrderStatus(
            @PathVariable("id") String id
    ) {
        CreateOrderResponseDTO response = orderUseCases.advanceOrderStatus(id);

        return ResponseEntity.status(200).body(response);
    }
}
