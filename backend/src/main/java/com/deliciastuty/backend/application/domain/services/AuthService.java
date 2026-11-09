package com.deliciastuty.backend.application.domain.services;

import com.deliciastuty.backend.application.adapters.in.DTOs.auth.*;
import com.deliciastuty.backend.application.adapters.out.redis.RateLimiter;
import com.deliciastuty.backend.application.domain.enums.RateLimitPolicy;
import com.deliciastuty.backend.application.domain.objects.RevokedToken;
import com.deliciastuty.backend.application.domain.ports.out.RevokedTokenOutputPort;
import com.deliciastuty.backend.application.domain.ports.out.UserOutputPort;
import com.deliciastuty.backend.application.domain.enums.UserRoles;
import com.deliciastuty.backend.application.domain.exceptions.UserAlreadyExistsException;
import com.deliciastuty.backend.application.domain.objects.User;
import com.deliciastuty.backend.application.domain.ports.in.AuthUseCases;
import com.deliciastuty.backend.application.infra.security.TokenService;
import com.deliciastuty.backend.application.infra.security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuthService implements AuthUseCases {

    @Value("${JWT_EXPIRES_IN}")
    private Long expiresIn;

    @Value("${MFA_TOKEN_EXPIRES_IN}")
    private Long expiresInMfaToken;

    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;
    private final UserOutputPort userOutputPort;
    private final RateLimiter rateLimiter;
    private final RevokedTokenOutputPort revokedTokenOutputPort;

    @Override
    public AuthResponseDTO register(RegisterUserDTO user) {
        // verifica existencia do user no banco de dados
        var existsUserWithEmail = userOutputPort.findByEmailUserDetails(user.email()).isPresent();
        var existsUserWithCpf = userOutputPort.findByCpf(user.cpf()).isPresent();
        if(existsUserWithEmail || existsUserWithCpf) {
            throw new UserAlreadyExistsException("Já existe um usuário com esse email ou cpf cadastrado.");
        }

        UserRoles role = UserRoles.USER;
        Boolean multifactorState = false;
        String encryptedPassword = passwordEncoder.encode(user.password());

        User newUser = User.builder()
                .name(user.name())
                .cpf(user.cpf())
                .email(user.email())
                .phone(user.phone())
                .role(role)
                .multifactorEnabled(multifactorState)
                .password(encryptedPassword)
                .build();

        userOutputPort.save(newUser);

        var token = tokenService.generateToken(newUser);

        return new AuthResponseDTO(token, (expiresIn * 60 * 60), role);
    }

    @Override
    public LoginResult login(LoginUserDTO loginInfo, URI mfaChallengeUri, String senderIp) {
        String ipKey = RateLimiter.loginKey(loginInfo.email(), senderIp);
        String emailKey = RateLimiter.emailKey(loginInfo.email());

        rateLimiter.assertNotBlock(RateLimitPolicy.LOGIN_ATTEMPT, ipKey);
        rateLimiter.assertNotBlock(RateLimitPolicy.LOGIN_ATTEMPT_GLOBAL, emailKey);

        var usernamePassword = new UsernamePasswordAuthenticationToken(loginInfo.email(), loginInfo.password());

        Authentication auth;
        try {
            auth = authenticationManager.authenticate(usernamePassword);
        } catch (BadCredentialsException e) {
            rateLimiter.recordFailure(RateLimitPolicy.LOGIN_ATTEMPT, ipKey);
            rateLimiter.recordFailure(RateLimitPolicy.LOGIN_ATTEMPT_GLOBAL, emailKey);

            throw e;
        }

        rateLimiter.recordSuccess(RateLimitPolicy.LOGIN_ATTEMPT, ipKey);

        UserDetailsImpl userDetails =  (UserDetailsImpl) auth.getPrincipal();

        // evita nullpointer exception
        assert userDetails != null;
        User user = userDetails.getUser();

        if (user.getMultifactorEnabled()) {
            String mfaToken = tokenService.generateMfaToken(user);

            return new MFARequiredResponseDTO(
                    true,
                    mfaToken,
                    (expiresInMfaToken * 60),
                    mfaChallengeUri
            );
        }

        var token = tokenService.generateToken(user);

        return new AuthResponseDTO(token, (expiresIn * 60 * 60), user.getRole());
    }

    @Override
    public void logout(String token) {
        // puxa a validade do token
        Instant tokenExpiresAt = tokenService.extractExpirationDateOfToken(token);

        // gera o hash do token
        String hashedToken = tokenService.hashToken(token);

        // cria o obj. de revoked tokenn
        RevokedToken revokedToken = RevokedToken.builder()
                .tokenHash(hashedToken)
                .expiresAt(tokenExpiresAt)
                .build();

        // armazena o obj. na entidade usando a porta de saída
        revokedTokenOutputPort.save(revokedToken);
    }
}
