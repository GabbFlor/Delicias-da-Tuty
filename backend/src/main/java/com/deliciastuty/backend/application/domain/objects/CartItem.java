package com.deliciastuty.backend.application.domain.objects;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CartItem {
    private String productId;
    private int quantity;
}
