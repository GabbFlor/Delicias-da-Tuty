package com.deliciastuty.backend.application.adapters.in.DTOs.auth;

import java.util.List;

public record MFAConfirmSetupResponseDTO(
    List<String> recoveryCodes
) {
}
