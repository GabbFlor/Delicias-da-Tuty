package com.deliciastuty.backend.application.domain.exceptions;

public class MfaNotActiveException extends RuntimeException {
    public MfaNotActiveException(String message) {
        super(message);
    }
}
