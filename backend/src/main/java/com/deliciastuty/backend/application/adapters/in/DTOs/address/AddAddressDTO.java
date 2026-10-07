package com.deliciastuty.backend.application.adapters.in.DTOs.address;

import com.deliciastuty.backend.application.domain.enums.BrazilianState;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record AddAddressDTO(
        @NotBlank(message = "Street cannot be null")
        String street,

        @NotBlank(message = "Number cannot be null")
        @Pattern(regexp = "^[a-zA-Z0-9\\s-/]+$", message = "Number must be a valid text string")
        String number,

        String complement,

        @NotBlank(message = "Neighborhood cannot be null")
        String neighborhood,

        @NotBlank(message = "City cannot be null")
        String city,

        @NotNull(message = "State cannot be null")
        BrazilianState state,

        @NotBlank(message = "Postal code cannot be blank")
        @Pattern(regexp = "^\\d{1,11}$", message = "Postal code must contain only numbers and be up to 11 digits")
        String postalCode,

        Boolean mainAddress
) {
        // deixa o padrão como false pra evitar de dar merda dps
        public AddAddressDTO {
                if (mainAddress == null) {
                        mainAddress = false;
                }
        }
}