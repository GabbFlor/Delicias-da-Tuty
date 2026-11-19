package com.deliciastuty.backend.application.domain.ports.in;

import com.deliciastuty.backend.application.adapters.in.DTOs.cart.AddCartItemDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.cart.CartResponseDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.cart.UpdateCartItemDTO;

public interface CartUseCases {
    CartResponseDTO getCart(String userId);
    CartResponseDTO addItem(String userId, AddCartItemDTO dto);
    CartResponseDTO updateItem(String userId, String productId, UpdateCartItemDTO dto);
    CartResponseDTO removeItem(String userId, String productId);
    void clearCart(String userId);
}
