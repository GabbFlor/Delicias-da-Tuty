package com.deliciastuty.backend.application.adapters.in.DTOs.auth;

import java.net.URI;

public record MFARequiredResponseDTO(
        boolean mfaRequired,
        String mfaToken,
        Long expires_in,
        // aqui fica a url que o user deve requisitar para fazer o multipactor
        URI nextStep
) implements LoginResult {
}
