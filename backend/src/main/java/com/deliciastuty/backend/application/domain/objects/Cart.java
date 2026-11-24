package com.deliciastuty.backend.application.domain.objects;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class Cart {
    private String userId;
    private List<CartItem> items;
}
