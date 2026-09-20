package com.deliciastuty.backend.application.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum UserRoles {
    ADMIN("admin"),
    USER("user");
    
    private String role;
}
