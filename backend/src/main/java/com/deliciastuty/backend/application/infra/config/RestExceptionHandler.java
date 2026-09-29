package com.deliciastuty.backend.application.infra.config;

import com.deliciastuty.backend.application.adapters.in.DTOs.RestErrorMessageDTO;
import com.deliciastuty.backend.application.domain.exceptions.AddressNotFoundException;
import com.deliciastuty.backend.application.domain.exceptions.ProductNotFoundException;
import com.deliciastuty.backend.application.domain.exceptions.UserAlreadyExistsException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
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

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<RestErrorMessageDTO> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        return ResponseEntity.status(400).body(
                new RestErrorMessageDTO(400, "Bad Request", "Request body is required or is malformed.")
        );
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<RestErrorMessageDTO> badCredentialsException(BadCredentialsException e) {
        return ResponseEntity.status(401).body(
                new RestErrorMessageDTO(401, "Bad credentials", "Incorrect email or password.")
        );
    }

    @ExceptionHandler(AddressNotFoundException.class)
    public ResponseEntity<RestErrorMessageDTO> addressNotFound(AddressNotFoundException e) {
        return ResponseEntity.status(404).body(
                new RestErrorMessageDTO(404, "Not found", e.getMessage())
        );
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<RestErrorMessageDTO> productNotFound(ProductNotFoundException e) {
        return ResponseEntity.status(404).body(
                new RestErrorMessageDTO(404, "Not found", e.getMessage())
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
