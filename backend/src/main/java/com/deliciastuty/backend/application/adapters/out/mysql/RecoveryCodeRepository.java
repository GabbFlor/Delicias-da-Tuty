package com.deliciastuty.backend.application.adapters.out.mysql;

import com.deliciastuty.backend.application.domain.ports.out.RecoveryCodeOutputPort;
import com.deliciastuty.backend.application.adapters.out.mysql.mappers.RecoveryCodeMapper;
import com.deliciastuty.backend.application.domain.objects.RecoveryCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class RecoveryCodeRepository implements RecoveryCodeOutputPort {
    private final RecoveryCodeJpa recoveryCodeJpa;
    private final RecoveryCodeMapper recoveryCodeMapper;


    @Override
    public void deleteAllByUserId(String userId) {
        recoveryCodeJpa.deleteAllByUserId(userId);
    }

    @Override
    public void saveAllRecoveryCodes(List<RecoveryCode> codes, String userId) {
        List<RecoveryCodeEntity> entities = codes.stream()
                .map(recoveryCodeMapper::toEntity)
                .toList();

        recoveryCodeJpa.saveAll(entities);
    }

    @Override
    public List<RecoveryCode> listUnusedRecoveryCodes(String user_id) {
        return recoveryCodeJpa.findByUserIdAndUsedAtIsNull(user_id)
                .stream()
                .map(recoveryCodeMapper::toDomain)
                .toList();
    }

    @Override
    public void save(RecoveryCode code) {
        recoveryCodeJpa.save(recoveryCodeMapper.toEntity(code));
    }
}
