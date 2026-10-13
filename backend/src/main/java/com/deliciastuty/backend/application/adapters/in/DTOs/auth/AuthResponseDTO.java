package com.deliciastuty.backend.application.adapters.in.DTOs.auth;

import com.deliciastuty.backend.application.domain.enums.UserRoles;

public record AuthResponseDTO(
        String token,
        Long expires_in,
        UserRoles role
) implements LoginResult {
}
