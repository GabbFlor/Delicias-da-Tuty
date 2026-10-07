package com.deliciastuty.backend.application.adapters.in.DTOs;

public record MfaRequiredResponseDTO(
        boolean mfaRequired,
        String mfaToken,
        Long expires_in,
        // aqui fica a url que o user deve requisitar para fazer o multipactor
        String nextStep
) implements LoginResult {
}
