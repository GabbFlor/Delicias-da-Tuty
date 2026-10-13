package com.deliciastuty.backend.application.adapters.in.DTOs.auth;

public sealed interface LoginResult permits AuthResponseDTO, MFARequiredResponseDTO {}
