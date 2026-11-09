package com.deliciastuty.backend.application.domain.ports.out;

import com.deliciastuty.backend.application.domain.objects.RevokedToken;

import java.util.Optional;

public interface RevokedTokenOutputPort {
    RevokedToken save (RevokedToken revokedToken);

    Optional<RevokedToken> findByToken(String hashedToken);

    Integer cleanOldRevokeTokens();
}
