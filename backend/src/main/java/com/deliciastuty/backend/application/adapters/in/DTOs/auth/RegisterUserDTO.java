package com.deliciastuty.backend.application.adapters.in.DTOs.auth;

import jakarta.validation.constraints.NotBlank;

public record RegisterUserDTO(
        @NotBlank(message = "Name cannot be null")
        String name,

        @NotBlank(message = "Cpf cannot be null")
        String cpf,

        @NotBlank(message = "Email cannot be null")
        String email,

        @NotBlank(message = "Phone cannot be null")
        String phone,

        @NotBlank(message = "Password cannot be null")
        String password
) {
}
