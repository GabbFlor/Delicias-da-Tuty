package com.deliciastuty.backend.application.domain.exceptions;

public class MfaAlreadyActiveException extends RuntimeException {
    public MfaAlreadyActiveException(String message) {
        super(message);
    }
}
