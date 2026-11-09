package com.deliciastuty.backend.application.adapters.out.mysql;

import com.deliciastuty.backend.application.adapters.out.mysql.mappers.RevokedTokenMapper;
import com.deliciastuty.backend.application.domain.objects.RevokedToken;
import com.deliciastuty.backend.application.domain.ports.out.RevokedTokenOutputPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class RevokedTokenRepository implements RevokedTokenOutputPort {
    private final RevokedTokenJpa revokedTokenJpa;
    private final RevokedTokenMapper revokedTokenMapper;

    @Override
    public RevokedToken save(RevokedToken revokedToken) {
        return revokedTokenMapper.toDomain(revokedTokenJpa.save(revokedTokenMapper.toEntity(revokedToken)));
    }

    @Override
    public Optional<RevokedToken> findByToken(String hashedToken) {
        return revokedTokenJpa.findById(hashedToken).map(revokedTokenMapper::toDomain);
    }

    @Override
    @Transactional
    public Integer cleanOldRevokeTokens() {
        return revokedTokenJpa.deleteAllExpiredTokens(Instant.now());
    }
}
