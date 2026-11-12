package com.deliciastuty.backend.application.domain.ports.out;

import com.deliciastuty.backend.application.domain.ports.out.dto.Coordinates;
import com.deliciastuty.backend.application.domain.ports.out.dto.RouteInformation;

import java.math.BigDecimal;

public interface HeiGITOutputPort {
    Coordinates findCoordinatesOfAddress(String searchTerm);

    RouteInformation getRouteInformation(BigDecimal latitude, BigDecimal longitude);
}
