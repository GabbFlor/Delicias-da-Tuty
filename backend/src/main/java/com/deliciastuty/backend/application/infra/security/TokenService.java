package com.deliciastuty.backend.application.infra.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class TokenService {
    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expires-in}")
    private Long expiresIn;
}
