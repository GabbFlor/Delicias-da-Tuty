package com.deliciastuty.backend.application.domain.exceptions;

public class MfaChallengeIncorrectException extends RuntimeException {
    public MfaChallengeIncorrectException(String message) {
        super(message);
    }
}
