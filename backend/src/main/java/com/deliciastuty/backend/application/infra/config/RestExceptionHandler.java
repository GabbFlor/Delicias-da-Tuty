package com.deliciastuty.backend.application.infra.config;

import com.deliciastuty.backend.application.adapters.in.DTOs.RestErrorMessageDTO;
import com.deliciastuty.backend.application.domain.exceptions.UserAlreadyExistsException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class RestExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<RestErrorMessageDTO> retornarErroValidacao(MethodArgumentNotValidException ex) {
        var details = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .toList();

        return ResponseEntity.status(400).body(
                new RestErrorMessageDTO(400, "Validation Error", details)
        );
    }

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<RestErrorMessageDTO> exceptionUserExistente(Exception e) {
        return ResponseEntity.status(409).body(
                new RestErrorMessageDTO(409, "Conflict", e.getMessage())
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<RestErrorMessageDTO> exceptionGenerica(Exception e) {
        System.err.println(e.toString());

        return ResponseEntity.status(500).body(
                new RestErrorMessageDTO(500, "Internal server error", e.getMessage())
        );
    }
}
