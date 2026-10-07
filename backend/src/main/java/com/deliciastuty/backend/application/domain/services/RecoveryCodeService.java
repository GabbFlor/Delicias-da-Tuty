package com.deliciastuty.backend.application.domain.services;

import com.deliciastuty.backend.application.adapters.in.DTOs.auth.AuthResponseDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.auth.MFARecoveryDTO;
import com.deliciastuty.backend.application.adapters.out.contracts.RecoveryCodeOutputPort;
import com.deliciastuty.backend.application.adapters.out.contracts.UserOutputPort;
import com.deliciastuty.backend.application.domain.exceptions.MfaChallengeIncorrectException;
import com.deliciastuty.backend.application.domain.objects.RecoveryCode;
import com.deliciastuty.backend.application.domain.objects.User;
import com.deliciastuty.backend.application.domain.services.usesCases.RecoveryCodeUseCases;
import com.deliciastuty.backend.application.infra.security.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RecoveryCodeService implements RecoveryCodeUseCases {

    private final RecoveryCodeOutputPort recoveryCodeOutputPort;
    private final TokenService tokenService;
    private final UserOutputPort userOutputPort;
    private final PasswordEncoder passwordEncoder;

    @Value("${JWT_EXPIRES_IN}")
    private Long expiresIn;

    @Override
    public AuthResponseDTO loginWithRecoveryCode(MFARecoveryDTO body) {
        // primeiro verifica se o tokenMFA enviado é válido
        String email = tokenService.validateMfaToken(body.mfaToken());
        if(email.isBlank()) {
            throw new MfaChallengeIncorrectException("Invalid MFA token or recovery code.");
        }

        User user = userOutputPort.findByEmail(email).orElseThrow(() ->
                new MfaChallengeIncorrectException("Invalid MFA token or recovery code.")
        );

        List<RecoveryCode> avaible = recoveryCodeOutputPort.listUnusedRecoveryCodes(user.getId());

        RecoveryCode match = avaible.stream()
                .filter(rc -> passwordEncoder.matches(body.recoveryCode(), rc.getCodeHash()))
                .findFirst()
                .orElseThrow(() -> new MfaChallengeIncorrectException("Invalid MFA token or recovery code."));

        // marca o recovery code como "usado" (uso unico)
        match.setUsedAt(Instant.now());
        recoveryCodeOutputPort.save(match);

        String token = tokenService.generateToken(user);
        return new AuthResponseDTO(token, (expiresIn * 60 * 60), user.getRole());
    }
}
