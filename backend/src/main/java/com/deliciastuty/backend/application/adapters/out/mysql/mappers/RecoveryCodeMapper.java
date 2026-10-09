package com.deliciastuty.backend.application.adapters.out.mysql.mappers;

import com.deliciastuty.backend.application.adapters.out.mysql.RecoveryCodeEntity;
import com.deliciastuty.backend.application.domain.objects.RecoveryCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RecoveryCodeMapper {

    private final UserMapper userMapper;

    public RecoveryCode toDomain(RecoveryCodeEntity entity) {
        if (entity == null) {
            return null;
        }

        RecoveryCode recoveryCode = new RecoveryCode();
        recoveryCode.setId(entity.getId());
        recoveryCode.setUser(userMapper.toDomain(entity.getUser()));
        recoveryCode.setCodeHash(entity.getCodeHash());
        recoveryCode.setUsedAt(entity.getUsedAt());
        recoveryCode.setCreatedAt(entity.getCreatedAt());

        return recoveryCode;
    }

    public RecoveryCodeEntity toEntity(RecoveryCode recoveryCode) {
        if (recoveryCode == null) {
            return null;
        }

        RecoveryCodeEntity entity = new RecoveryCodeEntity();
        entity.setId(recoveryCode.getId());
        entity.setUser(userMapper.toEntity(recoveryCode.getUser()));
        entity.setCodeHash(recoveryCode.getCodeHash());
        entity.setUsedAt(recoveryCode.getUsedAt());
        entity.setCreatedAt(recoveryCode.getCreatedAt());

        return entity;
    }
}
