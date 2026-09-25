package com.deliciastuty.backend.application.domain.services;

import com.deliciastuty.backend.application.adapters.in.DTOs.AuthResponseDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.RegisterUserDTO;
import com.deliciastuty.backend.application.adapters.out.contracts.UserOutputPort;
import com.deliciastuty.backend.application.domain.enums.UserRoles;
import com.deliciastuty.backend.application.domain.exceptions.UserAlreadyExistsException;
import com.deliciastuty.backend.application.domain.objects.User;
import com.deliciastuty.backend.application.domain.services.usesCases.AuthUseCases;
import com.deliciastuty.backend.application.infra.security.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService implements AuthUseCases {

    @Value("${JWT_EXPIRES_IN}")
    private Long expiresIn;

    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;
    private final UserOutputPort userOutputPort;

    @Override
    public AuthResponseDTO register(RegisterUserDTO user) {
        // verifica existencia do user no banco de dados
        var userExists = userOutputPort.findByEmailUserDetails(user.email()).isPresent();
        if(userExists) {
            throw new UserAlreadyExistsException("Já existe um usuário com esse email cadastrado.");
        }

        UserRoles role = UserRoles.USER;
        Boolean multifactorState = false;
        String encryptedPassword = passwordEncoder.encode(user.password());

        User newUser = User.builder()
                .name(user.name())
                .cpf(user.cpf())
                .email(user.email())
                .phone(user.phone())
                .role(role)
                .multifactorEnabled(multifactorState)
                .password(encryptedPassword)
                .build();

        userOutputPort.save(newUser);

        var token = tokenService.generateToken(newUser);

        return new AuthResponseDTO(token, (expiresIn * 60 * 60), role);
    }
}
