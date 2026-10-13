package com.deliciastuty.backend.application.domain.objects;

import lombok.*;

import java.time.Instant;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder
public class RecoveryCode {
    private String id;

    private User user;

    private String codeHash;

    private Instant usedAt;

    private LocalDateTime createdAt;
}
