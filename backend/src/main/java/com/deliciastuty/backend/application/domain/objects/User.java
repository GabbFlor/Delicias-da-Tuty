package com.deliciastuty.backend.application.domain.objects;

import com.deliciastuty.backend.application.domain.enums.UserRoles;
import com.deliciastuty.backend.application.domain.valueObjects.Address;
import com.deliciastuty.backend.application.domain.valueObjects.Phone;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class User {
    private String id;

    private String name;

    private String cpf;

    private String email;

    // atributos de list estão em phone e address pq no DB vão virar colunas tipo JSON que podem armazenar vários objetos
    private List<Phone> phone;

    private List<Address> address;

    private UserRoles role;

    private String password;
}
