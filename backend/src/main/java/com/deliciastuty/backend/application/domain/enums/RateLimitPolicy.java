package com.deliciastuty.backend.application.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.time.Duration;

@Getter
@RequiredArgsConstructor
public enum RateLimitPolicy {
    MFA_ATTEMPT(5, Duration.ofMinutes(15)),
    LOGIN_ATTEMPT(10, Duration.ofMinutes(10)),

    // tentando tratar ataque de brute force com vários ips
    LOGIN_ATTEMPT_GLOBAL(50, Duration.ofHours(1));

    private final int capacity;
    private final Duration window;
}
