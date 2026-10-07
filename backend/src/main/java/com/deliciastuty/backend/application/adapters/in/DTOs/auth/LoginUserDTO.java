package com.deliciastuty.backend.application.adapters.in.DTOs.auth;

import jakarta.validation.constraints.NotBlank;

public record LoginUserDTO(
        @NotBlank(message = "Email cannot be null")
        String email,

        @NotBlank(message = "Password cannot be null")
        String password
) {
}
