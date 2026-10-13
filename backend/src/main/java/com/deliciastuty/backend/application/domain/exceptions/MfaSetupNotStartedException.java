package com.deliciastuty.backend.application.domain.exceptions;

public class MfaSetupNotStartedException extends RuntimeException {
    public MfaSetupNotStartedException(String message) {
        super(message);
    }
}
