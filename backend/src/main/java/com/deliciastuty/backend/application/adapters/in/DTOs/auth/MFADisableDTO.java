package com.deliciastuty.backend.application.adapters.in.DTOs.auth;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Pattern;

public record MFADisableDTO(
        @Pattern(regexp = "\\d{6}", message = "Code must be exactly 6 digits")
        String code,

        @Pattern(regexp = "[A-Z0-9]{4}-[A-Z0-9]{4}", message = "Invalid recovery code format")
        String recoveryCode
        ) {
    @AssertTrue(message = "Provide exactly one of 'code' or 'recoveryCode'")
    @JsonIgnore
    public boolean isExacltyOneProvided() {
        return (code != null) ^ (recoveryCode != null);
    }
}
