package com.deliciastuty.backend.application.domain.ports.in;

import com.deliciastuty.backend.application.adapters.in.DTOs.auth.AuthResponseDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.auth.MFARecoveryDTO;

public interface RecoveryCodeUseCases {
    AuthResponseDTO loginWithRecoveryCode(MFARecoveryDTO body, String senderIp);
}
