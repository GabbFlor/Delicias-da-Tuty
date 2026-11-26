package com.deliciastuty.backend.application.adapters.in.web;

import com.deliciastuty.backend.application.adapters.in.DTOs.dashboard.DashboardResponseDTO;
import com.deliciastuty.backend.application.adapters.in.swaggerDoc.DashboardDoc;
import com.deliciastuty.backend.application.domain.ports.in.DashboardUseCases;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController implements DashboardDoc {
    private final DashboardUseCases dashboardUseCases;

    @Override
    @GetMapping
    public ResponseEntity<DashboardResponseDTO> getDashboard(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false, defaultValue = "5") Integer months
    ) {
        DashboardResponseDTO response = dashboardUseCases.getDashboard(date, months);
        return ResponseEntity.status(200).body(response);
    }
}
