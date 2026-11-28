package com.deliciastuty.backend.application.domain.ports.out.dto;

import com.deliciastuty.backend.application.domain.enums.ProductType;

public record TopProductData(
        String id,
        ProductType type,
        String name,
        Long amount
) {
}
