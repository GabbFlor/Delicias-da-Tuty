package com.deliciastuty.backend.application.adapters.out.contracts;

import com.deliciastuty.backend.application.domain.objects.RecoveryCode;

import java.util.List;

public interface RecoveryCodeOutputPort {
    void deleteAllByUserId(String userId);

    void saveAllRecoveryCodes(List<RecoveryCode> codes, String userId);

    List<RecoveryCode> listUnusedRecoveryCodes(String user_id);

    void save(RecoveryCode code);
}
