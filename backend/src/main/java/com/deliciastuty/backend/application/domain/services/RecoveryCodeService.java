package com.deliciastuty.backend.application.domain.services;

import com.deliciastuty.backend.application.adapters.in.DTOs.auth.AuthResponseDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.auth.MFARecoveryDTO;
import com.deliciastuty.backend.application.adapters.out.redis.RateLimiter;
import com.deliciastuty.backend.application.domain.enums.RateLimitPolicy;
import com.deliciastuty.backend.application.domain.ports.out.RecoveryCodeOutputPort;
import com.deliciastuty.backend.application.domain.ports.out.UserOutputPort;
import com.deliciastuty.backend.application.domain.exceptions.MfaChallengeIncorrectException;
import com.deliciastuty.backend.application.domain.objects.RecoveryCode;
import com.deliciastuty.backend.application.domain.objects.User;
import com.deliciastuty.backend.application.domain.ports.in.RecoveryCodeUseCases;
import com.deliciastuty.backend.application.infra.security.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RecoveryCodeService implements RecoveryCodeUseCases {

    private final RecoveryCodeOutputPort recoveryCodeOutputPort;
    private final TokenService tokenService;
    private final UserOutputPort userOutputPort;
    private final PasswordEncoder passwordEncoder;
    private final RateLimiter rateLimiter;

    @Value("${JWT_EXPIRES_IN}")
    private Long expiresIn;

    @Override
    public AuthResponseDTO loginWithRecoveryCode(MFARecoveryDTO body, String senderIp) {
        // primeiro verifica se o tokenMFA enviado é válido
        String email = tokenService.validateMfaToken(body.mfaToken());
        if(email.isBlank()) {
            throw new MfaChallengeIncorrectException("Invalid MFA token or recovery code.");
        }

        User user = userOutputPort.findByEmail(email).orElseThrow(() ->
                new MfaChallengeIncorrectException("Invalid MFA token or recovery code.")
        );

        rateLimiter.assertNotBlock(RateLimitPolicy.MFA_ATTEMPT, user.getId());

        Optional<RecoveryCode> match = verifyRecoveryCodeMatches(body.recoveryCode(), user);
        if (match.isEmpty()) {
            rateLimiter.recordFailure(RateLimitPolicy.MFA_ATTEMPT, user.getId());
            throw new MfaChallengeIncorrectException("Invalid MFA token or recovery code.");
        }

        rateLimiter.recordSuccess(RateLimitPolicy.MFA_ATTEMPT, user.getId());

        // marca o recovery code como "usado" (uso unico)
        RecoveryCode code = match.get();
        code.setUsedAt(Instant.now());
        recoveryCodeOutputPort.save(code);

        String token = tokenService.generateToken(user);
        return new AuthResponseDTO(token, (expiresIn * 60 * 60), user.getRole());
    }

    public Optional<RecoveryCode> verifyRecoveryCodeMatches(String recoveryCode, User user) {
        return recoveryCodeOutputPort.listUnusedRecoveryCodes(user.getId()).stream()
                .filter(rc -> passwordEncoder.matches(recoveryCode, rc.getCodeHash()))
                .findFirst();
    }
}
