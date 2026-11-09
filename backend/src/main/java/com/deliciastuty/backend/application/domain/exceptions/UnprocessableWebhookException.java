package com.deliciastuty.backend.application.domain.exceptions;

public class UnprocessableWebhookException extends RuntimeException {
    public UnprocessableWebhookException(String message) {
        super("Unable to process this webhook, cause: '" + message + "'.");
    }

}
