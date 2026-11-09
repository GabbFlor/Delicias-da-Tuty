package com.deliciastuty.backend.application.adapters.out.mysql.mappers;

import com.deliciastuty.backend.application.adapters.out.mysql.RevokedTokenEntity;
import com.deliciastuty.backend.application.domain.objects.RevokedToken;
import org.springframework.stereotype.Component;

@Component
public class RevokedTokenMapper {
    public RevokedToken toDomain(RevokedTokenEntity entity) {
        if (entity == null) return null;

        RevokedToken revokedToken = new RevokedToken();
        revokedToken.setTokenHash(entity.getTokenHash());
        revokedToken.setExpiresAt(entity.getExpiresAt());

        return revokedToken;
    }

    public RevokedTokenEntity toEntity(RevokedToken revokedToken) {
        if (revokedToken == null) return null;

        RevokedTokenEntity revokedTokenEntity = new RevokedTokenEntity();
        revokedTokenEntity.setTokenHash(revokedToken.getTokenHash());
        revokedTokenEntity.setExpiresAt(revokedToken.getExpiresAt());

        return revokedTokenEntity;
    }
}
