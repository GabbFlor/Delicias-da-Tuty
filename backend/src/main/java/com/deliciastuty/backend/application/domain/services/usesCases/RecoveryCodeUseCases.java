package com.deliciastuty.backend.application.domain.services.usesCases;

import com.deliciastuty.backend.application.adapters.in.DTOs.auth.AuthResponseDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.auth.MFARecoveryDTO;
import com.deliciastuty.backend.application.domain.objects.User;

public interface RecoveryCodeUseCases {
    AuthResponseDTO loginWithRecoveryCode(MFARecoveryDTO body);
}
