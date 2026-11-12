package com.deliciastuty.backend.application.adapters.out.web;

import com.deliciastuty.backend.application.domain.ports.out.HeiGITOutputPort;
import com.deliciastuty.backend.application.domain.ports.out.dto.Coordinates;
import com.deliciastuty.backend.application.domain.ports.out.dto.RouteInformation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class HeiGIT implements HeiGITOutputPort {
    private final RestClient.Builder restClientBuilder;

    @Value("${HEIGIT_BASE_URL}")
    private String heigit_base_url;

    @Value("${HEIGIT_API_KEY}")
    private String heigit_api_key;

    @Value("${LATITUDE_DELIVERY_START_POINT}")
    private String latitude_delivery_start_point;

    @Value("${LONGITUDE_DELIVERY_START_POINT}")
    private String longitude_delivery_start_point;

    @Override
    @SuppressWarnings("unchecked")
    public Coordinates findCoordinatesOfAddress(String searchTerm) {
        try {
            var response = restClientBuilder.build()
                    .post()
                    .uri(heigit_base_url + "/pelias/v1/search", uriBuilder -> uriBuilder
                            .queryParam("api_key", heigit_api_key)
                            .queryParam("text", "{text}")
                            .queryParam("focus.point.lon", -46.53)
                            .queryParam("focus.point.lat", -23.66)
                            .queryParam("boundary.country", "BR")
                            .queryParam("size", 5)
                            .build(searchTerm))
                    .retrieve()
                    .body(Map.class);

            List<Map<String, Object>> features = response != null ? (List<Map<String, Object>>) response.get("features") : null;
            if (features == null || features.isEmpty()) return null;

            List<Number> coords = (List<Number>) ((Map<String, Object>) features.get(0).get("geometry")).get("coordinates");
            return new Coordinates(
                    new BigDecimal(coords.get(1).toString()), // latitude
                    new BigDecimal(coords.get(0).toString())  // longitude
            );
        } catch (RestClientResponseException e) {
            System.out.println("Status HTTP: " + e.getStatusCode());
            System.out.println("Body: " + e.getResponseBodyAsString());
            throw e;
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public RouteInformation getRouteInformation(BigDecimal latitude, BigDecimal longitude) {
        try {
            var response = restClientBuilder.build()
                    .get()
                    .uri(heigit_base_url + "/openrouteservice/v2/directions/driving-car", uriBuilder -> uriBuilder
                            .queryParam("api_key", heigit_api_key)
                            .queryParam("start", longitude_delivery_start_point + "," + latitude_delivery_start_point)
                            .queryParam("end", longitude.toPlainString() + "," + latitude.toPlainString())
                            .build())
                    .retrieve()
                    .body(Map.class);

            List<Map<String, Object>> features = response != null ? (List<Map<String, Object>>) response.get("features") : null;
            if (features == null || features.isEmpty()) return null;

            Map<String, Object> properties = (Map<String, Object>) features.get(0).get("properties");
            Map<String, Object> summary = (Map<String, Object>) properties.get("summary");

            return new RouteInformation(
                    new BigDecimal(summary.get("distance").toString()), // metros
                    new BigDecimal(summary.get("duration").toString())  // segundos
            );
        } catch (RestClientResponseException e) {
            System.out.println("Status HTTP: " + e.getStatusCode());
            System.out.println("Body: " + e.getResponseBodyAsString());
            throw e;
        }
    }
}
