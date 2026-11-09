package com.deliciastuty.backend.application.adapters.in.web;

import com.deliciastuty.backend.application.adapters.in.DTOs.auth.*;
import com.deliciastuty.backend.application.adapters.in.swaggerDoc.AuthDoc;
import com.deliciastuty.backend.application.domain.objects.User;
import com.deliciastuty.backend.application.domain.ports.in.AuthUseCases;
import com.deliciastuty.backend.application.domain.ports.in.MfaUseCases;
import com.deliciastuty.backend.application.domain.ports.in.RecoveryCodeUseCases;
import dev.samstevens.totp.exceptions.QrGenerationException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/v1/auth")
@RequiredArgsConstructor
public class AuthController implements AuthDoc {

    private final AuthUseCases authUseCases;
    private final MfaUseCases mfaUseCases;
    private final RecoveryCodeUseCases recoveryCodeUseCases;

    @Override
    @PostMapping("/register")
    public ResponseEntity<AuthResponseDTO> registroUsuario(@RequestBody @Valid RegisterUserDTO body) {
        AuthResponseDTO response = authUseCases.register(body);
        return ResponseEntity.status(201).body(response);
    }

    @Override
    @PostMapping("/login")
    public ResponseEntity<?> loginUsuario(
            @RequestBody @Valid LoginUserDTO body,
            HttpServletRequest request
    ) {
        URI mfaChallengeLocation = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/mfa/challenge")
                .build()
                .toUri();

        String senderIp = request.getRemoteAddr();

        LoginResult result = authUseCases.login(body, mfaChallengeLocation, senderIp);

        return switch (result) {
            case AuthResponseDTO auth -> ResponseEntity.status(200).body(result);
            case MFARequiredResponseDTO mfa -> ResponseEntity.status(202).body(result);
        };
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logoutUser(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        authUseCases.logout(token);

        return ResponseEntity.status(204).body(null);
    }

    @Override
    @PostMapping("/mfa/setup")
    public ResponseEntity<MFASetupResponseDTO> ativandoMFA(@AuthenticationPrincipal(expression = "user") User user) throws QrGenerationException {
        MFASetupResponseDTO response = mfaUseCases.startSetupMFA(user);
        return ResponseEntity.status(200).body(response);
    }

    @Override
    @PostMapping("/mfa/confirm")
    public ResponseEntity<MFAConfirmSetupResponseDTO> confirmandoMFA(
            @AuthenticationPrincipal(expression = "user") User user,
            @RequestBody @Valid MFAChallengeConfirmDTO bodyDTO,
            HttpServletRequest request
    ) {
        MFAConfirmSetupResponseDTO response = mfaUseCases.confirmMFASetup(user, bodyDTO, request.getRemoteAddr());
        return ResponseEntity.status(200).body(response);
    }

    @Override
    @PostMapping("/login/mfa/challenge")
    public ResponseEntity<AuthResponseDTO> mfaChallenge(
            @RequestBody @Valid MFAChallengeDTO body,
            HttpServletRequest request
    ) {
        AuthResponseDTO response = mfaUseCases.mfaChallenge(body, request.getRemoteAddr());
        return ResponseEntity.status(200).body(response);
    }

    @Override
    @PostMapping("/mfa/recovery")
    public ResponseEntity<AuthResponseDTO> useRecoveryToken(
            @RequestBody @Valid MFARecoveryDTO body,
            HttpServletRequest request
    ) {
        AuthResponseDTO response = recoveryCodeUseCases.loginWithRecoveryCode(body, request.getRemoteAddr());
        return ResponseEntity.status(200).body(response);
    }

    @Override
    @PostMapping("/mfa/disable")
    public ResponseEntity<Void> disableMfa(
            @AuthenticationPrincipal(expression = "user") User user,
            @RequestBody @Valid MFADisableDTO body,
            HttpServletRequest request
    ) {
        mfaUseCases.disableMFA(body, user, request.getRemoteAddr());
        return ResponseEntity.status(204).build();
    }
}
