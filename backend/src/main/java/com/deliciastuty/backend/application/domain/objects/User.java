package com.deliciastuty.backend.application.domain.objects;

import com.deliciastuty.backend.application.domain.enums.UserRoles;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class User {
    private String id;

    private String name;

    private String cpf;

    private String email;

    private String phone;

    private UserRoles role;

    private Boolean multifactorEnabled;

    private String multifactorSecret;

    private String password;
}
