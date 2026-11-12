package com.deliciastuty.backend.application.domain.ports.out.dto;

import java.math.BigDecimal;

public record Coordinates(
        BigDecimal latitude,
        BigDecimal longitude
) {
}
