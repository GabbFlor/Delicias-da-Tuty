package com.deliciastuty.backend.application.adapters.in.DTOs.address;

import com.deliciastuty.backend.application.domain.enums.BrazilianState;
import com.deliciastuty.backend.application.domain.objects.Address;

public record AddAddressResponseDTO (
        String id,
        String street,
        String number,
        String complement,
        String neighborhood,
        String city,
        BrazilianState state,
        String postalCode,
        Boolean mainAddress
) {
    // metodo para receber o domain e automaticamente passar para o formato do DTO
    public AddAddressResponseDTO(Address address) {
        this(
                address.getId(),
                address.getStreet(),
                address.getNumber(),
                address.getComplement(),
                address.getNeighborhood(),
                address.getCity(),
                address.getState(),
                address.getPostalCode(),
                address.getMainAddress()
        );
    }
}
