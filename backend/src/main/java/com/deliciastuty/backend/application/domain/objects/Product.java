package com.deliciastuty.backend.application.domain.objects;

import com.deliciastuty.backend.application.domain.enums.ProductType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class Product {
    private String id;

    private String name;

    private BigDecimal value;

    private ProductType type;

    private Integer amount;

    private String description;

    private Boolean active;

    private String imageUrl;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
