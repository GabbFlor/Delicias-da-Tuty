package com.deliciastuty.backend.application.domain.exceptions;

public class AddressRequiredException extends RuntimeException {
    public AddressRequiredException(String message) {
        super(message);
    }

    public AddressRequiredException() {
        super("User has no registered address.");
    }
}
