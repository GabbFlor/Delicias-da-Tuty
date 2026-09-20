package com.deliciastuty.backend.application.adapters.out;

import com.deliciastuty.backend.application.domain.enums.UserRoles;
import com.deliciastuty.backend.application.domain.valueObjects.Address;
import com.deliciastuty.backend.application.domain.valueObjects.Phone;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.List;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

@Data
@Entity
@Table(name = "user")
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

    // atributos de list estão em phone e address pq no DB vão virar colunas tipo JSON que podem armazenar vários objetos
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "phone", columnDefinition = "json")
    private List<Phone> phone;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "address", columnDefinition = "json")
    private List<Address> address;

    // coluna de role com valor padrao em "user"
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private UserRoles role = UserRoles.USER;

    @Column(name = "password", nullable = false, length = 255)
    private String password;
}
