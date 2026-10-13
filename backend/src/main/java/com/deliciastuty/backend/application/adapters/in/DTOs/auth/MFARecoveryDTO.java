package com.deliciastuty.backend.application.adapters.in.DTOs.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record MFARecoveryDTO(
        @NotBlank
        String mfaToken,

        @NotBlank
        @Pattern(regexp = "[A-Z0-9]{4}-[A-Z0-9]{4}", message = "Invalid recovery code format")
        String recoveryCode
) {
}
