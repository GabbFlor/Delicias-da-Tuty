package com.deliciastuty.backend.application.adapters.in.DTOs.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record MFAChallengeConfirmDTO(
        @NotBlank(message = "Code cannot be null")
        @Pattern(regexp = "\\d{6}", message = "Code must be exactly 6 digits")
        String code
) {
}
