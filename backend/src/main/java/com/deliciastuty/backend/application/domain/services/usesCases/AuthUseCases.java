package com.deliciastuty.backend.application.domain.services.usesCases;

import com.deliciastuty.backend.application.adapters.in.DTOs.AuthResponseDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.LoginResult;
import com.deliciastuty.backend.application.adapters.in.DTOs.LoginUserDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.RegisterUserDTO;

import java.net.URI;

public interface AuthUseCases {
    AuthResponseDTO register(RegisterUserDTO user);

    LoginResult login(LoginUserDTO loginInfo, URI mfaChallengeUri);
}
