package com.deliciastuty.backend.application.domain.ports.out;

import com.deliciastuty.backend.application.domain.objects.Cart;

public interface CartOutputPort {
    void addItem(String userId, String productId, int quantity);      // soma à quantidade atual
    void updateQuantity(String userId, String productId, int quantity); // define; <= 0 remove
    void removeItem(String userId, String productId);
    Cart getCart(String userId);
    void clear(String userId);
}
