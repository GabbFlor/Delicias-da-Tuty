package com.deliciastuty.backend.application.domain.ports.in;

import com.deliciastuty.backend.application.adapters.in.DTOs.dashboard.DashboardResponseDTO;

import java.time.LocalDate;

public interface DashboardUseCases {
    DashboardResponseDTO getDashboard(LocalDate date, Integer months);
}
