package com.deliciastuty.backend.application.domain.objects;

import com.deliciastuty.backend.application.domain.enums.BrazilianState;
import lombok.*;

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

    private Boolean mainAddress;
}
