package com.deliciastuty.backend.application.adapters.in;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1")
public class AuthController {

    @GetMapping("/health")
    public ResponseEntity<?> verificarFuncionamento() {
        return ResponseEntity.status(200).body("Funcionando! :b");
    }
}
