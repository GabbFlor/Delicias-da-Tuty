package com.deliciastuty.backend.application.domain.objects;

import com.deliciastuty.backend.application.domain.enums.BrazilianState;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Address {
    private String id;

    private User user;

    private String street;

    private String number;

    private String complement;

    private String neighborhood;

    private String city;

    private String postalCode;

    private BrazilianState state;

    private BigDecimal latitude;

    private BigDecimal longitude;

    private Boolean mainAddress;
}
