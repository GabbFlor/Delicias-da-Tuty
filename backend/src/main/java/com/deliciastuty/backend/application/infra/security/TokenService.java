package com.deliciastuty.backend.application.infra.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.deliciastuty.backend.application.domain.objects.User;
import com.deliciastuty.backend.application.domain.ports.out.RevokedTokenOutputPort;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class TokenService {
    @Value("${JWT_SECRET}")
    private String secret;

    @Value("${JWT_EXPIRES_IN}")
    private Long expiresIn;

    @Value("${MFA_TOKEN_SECRET}")
    private String secretMfaToken;

    @Value("${MFA_TOKEN_EXPIRES_IN}")
    private Long expiresInMfaToken;

    private final RevokedTokenOutputPort revokedTokenOutputPort;

    public String generateToken(User user) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(secret);

            String token = JWT.create()
                    .withIssuer("auth")
                    .withSubject(user.getEmail())
                    .withExpiresAt(genExpirationDate())
                    .sign(algorithm);

            return token;
        } catch (JWTCreationException e) {
            throw new RuntimeException("Error during create JWT auth: " + e.getMessage());
        }
    }

    public String validadeToken(String token) {
        try {
            // gera o hash do token
            String tokenHash = this.hashToken(token);

            // consulta se o token ta na tabela (black list)
            if (revokedTokenOutputPort.findByToken(tokenHash).isPresent()) {
                return "";
            }

            Algorithm algorithm = Algorithm.HMAC256(secret);

            return JWT.require(algorithm)
                    .withIssuer("auth")
                    .build()
                    .verify(token)
                    .getSubject();
        } catch (JWTVerificationException e) {
            return "";
        }
    }

    public String generateMfaToken(User user) {
        try {
            return JWT.create()
                    .withIssuer("auth-mfa")
                    .withSubject(user.getEmail())
                    .withClaim("type", "MFA_PENDING")
                    .withExpiresAt(Instant.now().plus(expiresInMfaToken, ChronoUnit.MINUTES))
                    .sign(Algorithm.HMAC256(secretMfaToken));
        } catch (JWTCreationException e) {
            throw new RuntimeException("Error during create MFA token: " + e.getMessage());
        }
    }

    public String validateMfaToken(String token) {
        try {
            return JWT.require(Algorithm.HMAC256(secretMfaToken))
                    .withIssuer("auth-mfa")
                    .withClaim("type", "MFA_PENDING")
                    .build()
                    .verify(token)
                    .getSubject();
        } catch (JWTVerificationException e) {
            return "";
        }
    }

    public Instant extractExpirationDateOfToken(String token) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(secret);

            DecodedJWT decodedJWT = JWT.require(algorithm)
                    .withIssuer("auth")
                    .build()
                    .verify(token);

            return decodedJWT.getExpiresAtAsInstant();
        } catch (JWTVerificationException e) {
            throw new RuntimeException("Invalid or expired token: ", e);
        }
    }

    public String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodeHash = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(encodeHash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error while generate token", e);
        }
    }

    public Instant genExpirationDate() {
        return LocalDateTime.now().plusHours(expiresIn).toInstant(ZoneOffset.of("-03:00"));
    }
}
