package com.deliciastuty.backend.application.adapters.in;

import com.deliciastuty.backend.application.adapters.in.DTOs.AuthResponseDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.LoginUserDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.RegisterUserDTO;
import com.deliciastuty.backend.application.domain.services.usesCases.AuthUseCases;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthUseCases useCases;

    @GetMapping("/health")
    public ResponseEntity<?> verificarFuncionamento() {
        return ResponseEntity.status(200).body("Funcionando! :b");
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponseDTO> registroUsuario(@RequestBody @Valid RegisterUserDTO body) {
        AuthResponseDTO response = useCases.register(body);
        return ResponseEntity.status(201).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> loginUsuario(@RequestBody @Valid LoginUserDTO body) {
        AuthResponseDTO response = useCases.login(body);
        return ResponseEntity.status(200).body(response);
    }
}
