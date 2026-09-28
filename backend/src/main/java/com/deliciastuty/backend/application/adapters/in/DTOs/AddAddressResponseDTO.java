package com.deliciastuty.backend.application.adapters.in.DTOs;

import com.deliciastuty.backend.application.domain.enums.BrazilianState;

public record AddAddressResponseDTO (
        String id,
        String street,
        String number,
        String complement,
        String neighborhood,
        String city,
        BrazilianState state,
        Boolean mainAddress
) {}
