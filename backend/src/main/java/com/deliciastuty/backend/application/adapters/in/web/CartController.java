package com.deliciastuty.backend.application.adapters.in.web;

import com.deliciastuty.backend.application.adapters.in.DTOs.cart.AddCartItemDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.cart.CartResponseDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.cart.UpdateCartItemDTO;
import com.deliciastuty.backend.application.adapters.in.swaggerDoc.CartDoc;
import com.deliciastuty.backend.application.domain.objects.User;
import com.deliciastuty.backend.application.domain.ports.in.CartUseCases;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/cart")
@RequiredArgsConstructor
public class CartController implements CartDoc {
    private final CartUseCases cartUseCases;

    @Override
    @GetMapping
    public ResponseEntity<CartResponseDTO> getCart(
            @AuthenticationPrincipal(expression = "user") User user
    ) {
        CartResponseDTO response = cartUseCases.getCart(user.getId());
        return ResponseEntity.status(200).body(response);
    }

    @Override
    @PostMapping("/items")
    public ResponseEntity<CartResponseDTO> addItem(
            @RequestBody @Valid AddCartItemDTO bodyDTO,
            @AuthenticationPrincipal(expression = "user") User user
    ) {
        CartResponseDTO response = cartUseCases.addItem(user.getId(), bodyDTO);
        return ResponseEntity.status(200).body(response);
    }

    @Override
    @PutMapping("/items/{productId}")
    public ResponseEntity<CartResponseDTO> updateItem(
            @PathVariable("productId") String productId,
            @RequestBody @Valid UpdateCartItemDTO bodyDTO,
            @AuthenticationPrincipal(expression = "user") User user
    ) {
        CartResponseDTO response = cartUseCases.updateItem(user.getId(), productId, bodyDTO);
        return ResponseEntity.status(200).body(response);
    }

    @Override
    @DeleteMapping("/items/{productId}")
    public ResponseEntity<CartResponseDTO> removeItem(
            @PathVariable("productId") String productId,
            @AuthenticationPrincipal(expression = "user") User user
    ) {
        CartResponseDTO response = cartUseCases.removeItem(user.getId(), productId);
        return ResponseEntity.status(200).body(response);
    }

    @Override
    @DeleteMapping
    public ResponseEntity<Void> clearCart(
            @AuthenticationPrincipal(expression = "user") User user
    ) {
        cartUseCases.clearCart(user.getId());
        return ResponseEntity.noContent().build();
    }
}
