package com.deliciastuty.backend.application.infra.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.encrypt.BytesEncryptor;
import org.springframework.security.crypto.encrypt.Encryptors;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Component
public class SecretCipherMFA {
    private final BytesEncryptor encryptor;

    public SecretCipherMFA(
            @Value("${MFA_ENCRYPTION_KEY}") String password,
            @Value("${MFA_ENCRYPTION_SALT}") String saltHex
    ) {
        this.encryptor = Encryptors.stronger(password, saltHex);
    }

    public String encrypt(String plain) {
        return Base64.getEncoder().encodeToString(
                encryptor.encrypt(plain.getBytes(StandardCharsets.UTF_8)));
    }

    public String decrypt(String stored) {
        return new String(
                encryptor.decrypt(Base64.getDecoder().decode(stored)),
                StandardCharsets.UTF_8);
    }
}
