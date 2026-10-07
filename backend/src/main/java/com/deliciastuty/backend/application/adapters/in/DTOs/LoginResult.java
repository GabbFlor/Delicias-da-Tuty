package com.deliciastuty.backend.application.adapters.in.DTOs;

public sealed interface LoginResult permits AuthResponseDTO, MfaRequiredResponseDTO {}
