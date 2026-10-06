package com.deliciastuty.backend.application.domain.services.usesCases;

import com.deliciastuty.backend.application.adapters.in.DTOs.MFAChallengeDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.MFAConfirmSetupResponseDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.MFASetupResponseDTO;
import com.deliciastuty.backend.application.domain.objects.User;
import dev.samstevens.totp.exceptions.QrGenerationException;

public interface MfaUseCases {
    MFASetupResponseDTO startSetupMFA(User user) throws QrGenerationException;

    MFAConfirmSetupResponseDTO confirmMFASetup(User user, MFAChallengeDTO body);
}
