package com.deliciastuty.backend.application.domain.ports.in;

import com.deliciastuty.backend.application.adapters.in.DTOs.auth.AuthResponseDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.auth.LoginResult;
import com.deliciastuty.backend.application.adapters.in.DTOs.auth.LoginUserDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.auth.RegisterUserDTO;

import java.net.URI;

public interface AuthUseCases {
    AuthResponseDTO register(RegisterUserDTO user);

    LoginResult login(LoginUserDTO loginInfo, URI mfaChallengeUri, String senderIp);

    void logout(String token);
}
