package com.deliciastuty.backend.application.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum UserRoles {
    ADMIN("ADMIN"),
    USER("USER");
    
    private String role;
}
