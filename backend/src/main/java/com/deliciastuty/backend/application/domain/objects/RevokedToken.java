package com.deliciastuty.backend.application.domain.objects;

import lombok.*;

import java.time.Instant;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class RevokedToken {
    private String tokenHash;

    private Instant expiresAt;
}
