package com.deliciastuty.backend.application.adapters.out.mysql;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

import java.time.Instant;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder

@Data
@Entity
@Table(
        name = "revoked_tokens"
        // sem indexes pq o hash vira unique, q consequentemente ja vira um indice
)
public class RevokedTokenEntity {
    @Id
    @Column(length = 64, nullable = false, unique = true)
    private String tokenHash;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;
}
