package com.deliciastuty.backend.application.domain.objects;

import com.deliciastuty.backend.application.domain.enums.UserRoles;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class User {
    private String id;

    private String name;

    private String cpf;

    private String email;

    private String phone;

    private UserRoles role;

    private String password;
}
