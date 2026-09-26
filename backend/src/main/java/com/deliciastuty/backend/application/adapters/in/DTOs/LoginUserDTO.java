package com.deliciastuty.backend.application.adapters.in.DTOs;

import jakarta.validation.constraints.NotBlank;

public record LoginUserDTO(
        @NotBlank(message = "Email cannot be null")
        String email,

        @NotBlank(message = "Password cannot be null")
        String password
) {
}
