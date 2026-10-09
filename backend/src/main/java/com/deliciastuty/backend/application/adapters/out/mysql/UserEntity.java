package com.deliciastuty.backend.application.adapters.out.mysql;

import com.deliciastuty.backend.application.domain.enums.UserRoles;
import jakarta.persistence.*;
import lombok.*;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder

@Entity
@Table(
        name = "user",
        indexes = {
                @Index(name = "idx_user_name", columnList = "name")
        }
)
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "cpf", nullable = false, unique = true)
    private String cpf;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "phone", nullable = false)
    private String phone;

    // coluna de role com valor padrao em "user"
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private UserRoles role;

    @Column(name = "multifactorEnabled", nullable = false)
    private Boolean multifactorEnabled;

    @Column(name = "multifactorSecret")
    private String multifactorSecret;

    @Column(name = "password", nullable = false, length = 255)
    private String password;
}
