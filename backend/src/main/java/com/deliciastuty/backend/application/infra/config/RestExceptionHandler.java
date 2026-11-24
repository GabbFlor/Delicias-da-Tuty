package com.deliciastuty.backend.application.infra.config;

import com.deliciastuty.backend.application.adapters.in.DTOs.RestErrorMessageDTO;
import com.deliciastuty.backend.application.domain.exceptions.*;
import tools.jackson.core.JacksonException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tools.jackson.databind.exc.InvalidFormatException;

import java.util.*;
import java.util.stream.Collectors;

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
        if (ex.getCause() instanceof InvalidFormatException ife
                && ife.getTargetType() != null
                && ife.getTargetType().isEnum()) {

            String field = ife.getPath().stream()
                    .map(JacksonException.Reference::getPropertyName)
                    .filter(Objects::nonNull)
                    .collect(Collectors.joining("."));

            List<String> allowedValues = Arrays.stream(ife.getTargetType().getEnumConstants())
                    .map(constant -> ((Enum<?>) constant).name())
                    .toList();

            Map<String, Object> details = new LinkedHashMap<>();
            details.put("field", field);
            details.put("invalidValue", String.valueOf(ife.getValue()));
            details.put("allowedValues", allowedValues);

            return ResponseEntity.status(400).body(
                    new RestErrorMessageDTO(400, "Invalid field value", details)
            );
        }

        return ResponseEntity.status(400).body(
                new RestErrorMessageDTO(400, "Bad Request", "Request body is required or is malformed.")
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<RestErrorMessageDTO> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        Class<?> requiredType = ex.getRequiredType();
        String invalidValue = String.valueOf(ex.getValue());

        if (requiredType != null && requiredType.isEnum()) {
            List<String> allowedValues = Arrays.stream(requiredType.getEnumConstants())
                    .map(constant -> ((Enum<?>) constant).name())
                    .toList();

            return ResponseEntity.status(400).body(
                    new RestErrorMessageDTO(
                            400,
                            "Invalid parameter value",
                            Map.of(
                                    "parameter", ex.getName(),
                                    "invalidValue", invalidValue,
                                    "allowedValues", allowedValues
                            )
                    )
            );
        }

        return ResponseEntity.status(400).body(
                new RestErrorMessageDTO(
                        400,
                        "Invalid parameter value",
                        "Invalid value '%s' for parameter '%s'.".formatted(invalidValue, ex.getName())
                )
        );
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<RestErrorMessageDTO> badCredentialsException(BadCredentialsException e) {
        return ResponseEntity.status(400).body(
                new RestErrorMessageDTO(400, "Bad credentials", "Incorrect email or password.")
        );
    }

    @ExceptionHandler(MfaChallengeIncorrectException.class)
    public ResponseEntity<RestErrorMessageDTO> mfaCodeIncorrect(MfaChallengeIncorrectException e) {
        return ResponseEntity.status(400).body(
                new RestErrorMessageDTO(400, "Bad request", e.getMessage())
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<RestErrorMessageDTO> IllegalArgument(IllegalArgumentException e) {
        return ResponseEntity.status(400).body(
                new RestErrorMessageDTO(400, "Bad request", e.getMessage())
        );
    }

    @ExceptionHandler(MfaNotActiveException.class)
    public ResponseEntity<RestErrorMessageDTO> mfaIsNotActive(MfaNotActiveException e) {
        return ResponseEntity.status(409).body(
                new RestErrorMessageDTO(409, "Bad request", e.getMessage())
        );
    }

    @ExceptionHandler(MfaSetupNotStartedException.class)
    public ResponseEntity<RestErrorMessageDTO> mfaSetupNotStarted(MfaSetupNotStartedException e) {
        return ResponseEntity.status(400).body(
                new RestErrorMessageDTO(400, "Bad request", e.getMessage())
        );
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<RestErrorMessageDTO> IllegalStateException(IllegalStateException e) {
        return ResponseEntity.status(409).body(
                new RestErrorMessageDTO(409, "Conflict", e.getMessage())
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

    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<RestErrorMessageDTO> orderNotFound(OrderNotFoundException e) {
        return ResponseEntity.status(404).body(
                new RestErrorMessageDTO(404, "Not found", e.getMessage())
        );
    }

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<RestErrorMessageDTO> exceptionUserExistente(UserAlreadyExistsException e) {
        return ResponseEntity.status(409).body(
                new RestErrorMessageDTO(409, "Conflict", e.getMessage())
        );
    }

    @ExceptionHandler(MfaAlreadyActiveException.class)
    public ResponseEntity<RestErrorMessageDTO> exceptionUserExistente(MfaAlreadyActiveException e) {
        return ResponseEntity.status(409).body(
                new RestErrorMessageDTO(409, "Conflict", e.getMessage())
        );
    }

    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<RestErrorMessageDTO> exceptionInsufficientStock(InsufficientStockException e) {
        return ResponseEntity.status(422).body(
                new RestErrorMessageDTO(422, "Unprocessable entity", e.getMessage())
        );
    }

    @ExceptionHandler(AddressRequiredException.class)
    public ResponseEntity<RestErrorMessageDTO> userHasNoAddressRegistered(AddressRequiredException e) {
        return ResponseEntity.status(422).body(
                new RestErrorMessageDTO(422, "Unprocessable entity", e.getMessage())
        );
    }

    @ExceptionHandler(UnprocessableWebhookException.class)
    public ResponseEntity<RestErrorMessageDTO> unprocessableWebhook(UnprocessableWebhookException e) {
        return ResponseEntity.status(422).body(
                new RestErrorMessageDTO(422, "Unprocessable entity", e.getMessage())
        );
    }

    @ExceptionHandler(TooManyAttemptsException.class)
    public ResponseEntity<RestErrorMessageDTO> tooManyAttemptsException(TooManyAttemptsException e) {
        return ResponseEntity.status(429).body(
                new RestErrorMessageDTO(429, "Too many requests", e.getMessage())
        );
    }

    @ExceptionHandler(PaymentGatewayException.class)
    public ResponseEntity<RestErrorMessageDTO> paymentLinkError(PaymentGatewayException e) {
        System.err.println(e.toString());

        return ResponseEntity.status(500).body(
                new RestErrorMessageDTO(500, "Internal server error", e.getMessage())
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
