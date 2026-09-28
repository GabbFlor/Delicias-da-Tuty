package com.deliciastuty.backend.application.adapters.in.DTOs;

import com.deliciastuty.backend.application.domain.enums.BrazilianState;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AddAddressDTO(
        @NotBlank(message = "Street cannot be null")
        String street,

        @NotBlank(message = "Number cannot be null")
        String number,

        String complement,

        @NotBlank(message = "Neighborhood cannot be null")
        String neighborhood,

        @NotBlank(message = "City cannot be null")
        String city,

        @NotNull(message = "State cannot be null")
        BrazilianState state,

        Boolean mainAddress
) {
        // deixa o padrão como false pra evitar de dar merda dps
        public AddAddressDTO {
                if (mainAddress == null) {
                        mainAddress = false;
                }
        }
}
