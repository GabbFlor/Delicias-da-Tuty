package com.deliciastuty.backend.application.domain.services.usesCases;

import com.deliciastuty.backend.application.adapters.in.DTOs.auth.*;
import com.deliciastuty.backend.application.domain.objects.User;
import dev.samstevens.totp.exceptions.QrGenerationException;

public interface MfaUseCases {
    MFASetupResponseDTO startSetupMFA(User user) throws QrGenerationException;

    MFAConfirmSetupResponseDTO confirmMFASetup(User user, MFAChallengeConfirmDTO body);

    AuthResponseDTO mfaChallenge(MFAChallengeDTO body);

    void disableMFA(MFADisableDTO body, User user);
}
