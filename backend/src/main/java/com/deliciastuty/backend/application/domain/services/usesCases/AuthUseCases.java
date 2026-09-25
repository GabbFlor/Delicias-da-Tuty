package com.deliciastuty.backend.application.domain.services.usesCases;

import com.deliciastuty.backend.application.adapters.in.DTOs.AuthResponseDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.RegisterUserDTO;
import com.deliciastuty.backend.application.domain.objects.User;

public interface AuthUseCases {
    AuthResponseDTO register(RegisterUserDTO user);
}
