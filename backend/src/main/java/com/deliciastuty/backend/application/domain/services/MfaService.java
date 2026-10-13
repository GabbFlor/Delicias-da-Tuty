package com.deliciastuty.backend.application.domain.services;

import com.deliciastuty.backend.application.adapters.in.DTOs.auth.*;
import com.deliciastuty.backend.application.adapters.out.redis.RateLimiter;
import com.deliciastuty.backend.application.domain.enums.RateLimitPolicy;
import com.deliciastuty.backend.application.domain.ports.out.RecoveryCodeOutputPort;
import com.deliciastuty.backend.application.domain.ports.out.UserOutputPort;
import com.deliciastuty.backend.application.domain.exceptions.MfaAlreadyActiveException;
import com.deliciastuty.backend.application.domain.exceptions.MfaChallengeIncorrectException;
import com.deliciastuty.backend.application.domain.exceptions.MfaSetupNotStartedException;
import com.deliciastuty.backend.application.domain.objects.RecoveryCode;
import com.deliciastuty.backend.application.domain.objects.User;
import com.deliciastuty.backend.application.domain.ports.in.MfaUseCases;
import com.deliciastuty.backend.application.infra.security.SecretCipherMFA;
import com.deliciastuty.backend.application.infra.security.TokenService;
import dev.samstevens.totp.code.*;
import dev.samstevens.totp.exceptions.QrGenerationException;
import dev.samstevens.totp.qr.QrData;
import dev.samstevens.totp.qr.QrGenerator;
import dev.samstevens.totp.qr.ZxingPngQrGenerator;
import dev.samstevens.totp.secret.DefaultSecretGenerator;
import dev.samstevens.totp.secret.SecretGenerator;
import dev.samstevens.totp.time.SystemTimeProvider;
import dev.samstevens.totp.time.TimeProvider;
import dev.samstevens.totp.util.Utils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MfaService implements MfaUseCases {
    // informação para geração dos recovery codes
    private static final String ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    private static final int CODE_COUNT = 6;
    private static final int GROUP_SIZE = 4;
    private final SecureRandom random = new SecureRandom();

    private final UserOutputPort userOutputPort;
    private final RecoveryCodeOutputPort recoveryCodeOutputPort;
    private final PasswordEncoder passwordEncoder;
    private final SecretCipherMFA secretCipherMFA;
    private final TokenService tokenService;
    private final RecoveryCodeService recoveryCodeService;
    private final RateLimiter rateLimiter;

    @Value("${JWT_EXPIRES_IN}")
    private Long expiresInJWT;

    @Override
    public MFASetupResponseDTO startSetupMFA(User user) throws QrGenerationException {
        // verifica se user já possui MFA ativo e rejeita com cod 409
        User userDB = userOutputPort.findById(user.getId()).orElseThrow(() -> new UsernameNotFoundException("User was not found with this id."));
        if(userDB.getMultifactorEnabled()) {
            throw new MfaAlreadyActiveException("The user already activate MFA.");
        }

        // gera uma secret
        SecretGenerator secretGenerator = new DefaultSecretGenerator();
        String plainSecret = secretGenerator.generate();

        String encryptSecret = secretCipherMFA.encrypt(plainSecret);

        // insere a secret criptografada no registro do usuário no DB
        userDB.setMultifactorSecret(encryptSecret);
        userOutputPort.save(userDB);

        // gera o QR code e retorna para o usuário usando o DTO de resposta
        QrData data = new QrData.Builder()
                .label(userDB.getEmail())
                .secret(plainSecret)
                .issuer("Delicias da tuty")
                .algorithm(HashingAlgorithm.SHA1)
                .digits(6)
                .period(30)
                .build();

        QrGenerator generator = new ZxingPngQrGenerator();
        byte[] imageData = generator.generate(data);
        String qrCode = Utils.getDataUriForImage(imageData, generator.getImageMimeType());

        return new MFASetupResponseDTO(qrCode);
    }

    @Override
    @Transactional
    public MFAConfirmSetupResponseDTO confirmMFASetup(User user, MFAChallengeConfirmDTO body, String senderIp) {
        rateLimiter.assertNotBlock(RateLimitPolicy.MFA_ATTEMPT, user.getId());

        User userDB = userOutputPort.findById(user.getId()).orElseThrow(() -> new UsernameNotFoundException("User was not found with this id."));

        if(userDB.getMultifactorEnabled()) {
            throw new MfaAlreadyActiveException("The user already activate MFA.");
        }
        else if (userDB.getMultifactorSecret() == null) {
            throw new MfaSetupNotStartedException("Mfa setup was not started");
        }

        boolean codeVerified = verifyTotpCode(userDB, body.code());

        if (!codeVerified) {
            rateLimiter.recordFailure(RateLimitPolicy.MFA_ATTEMPT, user.getId());
            throw new MfaChallengeIncorrectException("MFA challenge is incorrect.");
        }

        rateLimiter.recordSuccess(RateLimitPolicy.MFA_ATTEMPT, user.getId());

        List<String> recoveryCodes = generateRecoveryCodes(user);

        // marca como active após ter concluído o processo do MFA
        userDB.setMultifactorEnabled(true);
        User savedUser = userOutputPort.save(userDB);

        return new MFAConfirmSetupResponseDTO(recoveryCodes);
    }

    @Override
    public AuthResponseDTO mfaChallenge(MFAChallengeDTO body, String senderIp) {
        String email = tokenService.validateMfaToken(body.mfaToken());
        if(email.isBlank()) {
            throw new MfaChallengeIncorrectException("Invalid code or recovery code.");
        }

        User user = userOutputPort.findByEmail(email).orElseThrow(() ->
                new MfaChallengeIncorrectException("Invalid code or recovery code.")
        );

        rateLimiter.assertNotBlock(RateLimitPolicy.MFA_ATTEMPT, user.getId());

        if(!user.getMultifactorEnabled() || user.getMultifactorSecret() == null) {
            throw new MfaChallengeIncorrectException("Invalid code or recovery code.");
        }

        verifyTotpCode(user, body.code());

        rateLimiter.recordSuccess(RateLimitPolicy.MFA_ATTEMPT, user.getId());
        String token = tokenService.generateToken(user);
        return new AuthResponseDTO(token, (expiresInJWT * 60 * 60), user.getRole());
    }

    @Override
    @Transactional
    public void disableMFA(MFADisableDTO body, User user, String senderIp) {
        User userDB = userOutputPort.findByEmail(user.getEmail()).orElseThrow(() ->
            new MfaChallengeIncorrectException("Invalid code or recovery code."));

        rateLimiter.assertNotBlock(RateLimitPolicy.MFA_ATTEMPT, userDB.getId());

        if(!userDB.getMultifactorEnabled() || userDB.getMultifactorSecret() == null) {
            throw new MfaChallengeIncorrectException("Invalid code or recovery code.");
        }

        // verifica validade do code ou do recovery code
        boolean valid = (body.code() != null)
                ? verifyTotpCode(userDB, body.code())
                : recoveryCodeService.verifyRecoveryCodeMatches(body.recoveryCode(), userDB).isPresent();

        if(!valid) {
            rateLimiter.recordFailure(RateLimitPolicy.MFA_ATTEMPT, userDB.getId());

            throw new MfaChallengeIncorrectException("Invalid code or recovery code.");
        }

        rateLimiter.recordSuccess(RateLimitPolicy.MFA_ATTEMPT, userDB.getId());

        // deleta todos os recovery codes do usuario no banco de dados
        recoveryCodeOutputPort.deleteAllByUserId(userDB.getId());

        // marca os campos da tabelas de user relacionados ao MFA como desativados e salva no banco
        userDB.setMultifactorEnabled(false);
        userDB.setMultifactorSecret(null);
        userOutputPort.save(userDB);
    }


    private List<String> generateRecoveryCodes(User user) {
        // deleta toda a vez que reativar MFA
        recoveryCodeOutputPort.deleteAllByUserId(user.getId());

        // um para retornar para o usuario e um para salvar no DB
        List<String> plainCodes = new ArrayList<>();
        List<RecoveryCode> toSave = new ArrayList<>();

        for (int i = 0; i < CODE_COUNT; i++) {
            String plain = generateRandomCode();
            plainCodes.add(plain);

            toSave.add(RecoveryCode.builder()
                            .user(user)
                            .codeHash(passwordEncoder.encode(plain))
                    .build());
        }

        recoveryCodeOutputPort.saveAllRecoveryCodes(toSave, user.getId());
        return plainCodes;
    }

    private String generateRandomCode() {
        StringBuilder sb = new StringBuilder();
        // 1 codigo possui 2 grupos (xxxx-xxxx), por isso GROUP_SIZE * 2
        for (int i = 0; i < GROUP_SIZE * 2; i++) {
            if (i == GROUP_SIZE) sb.append("-");

            sb.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }

        return sb.toString();
    }

    private boolean verifyTotpCode(User user, String code) {
        TimeProvider timeProvider = new SystemTimeProvider();
        CodeGenerator codeGenerator = new DefaultCodeGenerator();
        CodeVerifier verifier = new DefaultCodeVerifier(codeGenerator, timeProvider);

        String plainSecret = secretCipherMFA.decrypt(user.getMultifactorSecret());

        if(!verifier.isValidCode(plainSecret, code)) {
            rateLimiter.recordFailure(RateLimitPolicy.MFA_ATTEMPT, user.getId());
            throw new MfaChallengeIncorrectException("Invalid code or recovery code.");
        }

        return true;
    }
}
