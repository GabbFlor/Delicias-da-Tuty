package com.deliciastuty.backend.application.adapters.in.DTOs;

public record RestErrorMessageDTO(
        int status,
        String message,
        Object details
) {
}
