package com.deliciastuty.backend.application.adapters.out;

import com.deliciastuty.backend.application.domain.objects.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(
        name = "recoveryCode",
        indexes = {
                @Index(name = "idx_recovery_code_user", columnList = "user_id")
        }
)
public class RecoveryCodeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Column(name = "codeHash", nullable = false)
    private String codeHash;

    // null = nao usado
    @Column(name = "usedAt")
    private Instant usedAt;

    @CreationTimestamp
    @Column(name = "createdAt", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
