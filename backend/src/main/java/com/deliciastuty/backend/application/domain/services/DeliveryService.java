package com.deliciastuty.backend.application.domain.services;

import com.deliciastuty.backend.application.adapters.in.DTOs.delivery.CalcDeliveryFeeResponseDTO;
import com.deliciastuty.backend.application.domain.exceptions.AddressNotFoundException;
import com.deliciastuty.backend.application.domain.objects.Address;
import com.deliciastuty.backend.application.domain.ports.in.DeliveryUseCases;
import com.deliciastuty.backend.application.domain.ports.out.AddressOutputPort;
import com.deliciastuty.backend.application.domain.ports.out.HeiGITOutputPort;
import com.deliciastuty.backend.application.domain.ports.out.dto.Coordinates;
import com.deliciastuty.backend.application.domain.ports.out.dto.RouteInformation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class DeliveryService implements DeliveryUseCases {
    private final AddressOutputPort addressOutputPort;
    private final HeiGITOutputPort heiGITOutputPort;

    @Value("${MIN_DELIVERY_FEE}")
    private BigDecimal minDeliveryFee;

    @Value("${DELIVERY_MINUTE_TAX}")
    private BigDecimal minTax;

    @Value("${DELIVERY_KM_TAX}")
    private BigDecimal kmTax;

    @Value("${DELIVERY_BASE_TAX}")
    private BigDecimal baseTax;

    @Override
    public CalcDeliveryFeeResponseDTO calculateDeliveryFee(String addressId, String userId) {
        // puxa o registro do endereço do banco de dados
        Address address = addressOutputPort.findOneByIdAndUser_id(addressId, userId).orElseThrow(() ->
                new AddressNotFoundException("The address with these parameters was not found."));

        // verifica se tem latitude e longitude, se nao, usa a porta de saida para o metodo da API para buscar os parametros  (armazenar os parametros dps se n tiver)
        if (address.getLatitude() == null || address.getLongitude() == null) {
            String searchTerm = Stream.of(
                            address.getStreet(),
                            address.getNumber(),
                            address.getNeighborhood(),
                            address.getCity(),
                            address.getState() != null ? address.getState().name() : null)
                    .filter(s -> s != null && !s.isBlank())
                    .collect(Collectors.joining(", "));

            Coordinates coordinatesAddress = heiGITOutputPort.findCoordinatesOfAddress(searchTerm);
            if (coordinatesAddress == null) {
                throw new IllegalStateException("Não foi possível localizar o endereço informado");
            }

            address.setLatitude(coordinatesAddress.latitude());
            address.setLongitude(coordinatesAddress.longitude());

            addressOutputPort.save(address);
        }

        // usa a porta de saida puxar distancia e tempo de trajeto
        RouteInformation routeInformation = heiGITOutputPort.getRouteInformation(address.getLatitude(), address.getLongitude());

        BigDecimal distanceInKm = routeInformation.distance()
                .divide(new BigDecimal("1000"), 4, RoundingMode.HALF_UP);

        BigDecimal timeInMinutes = routeInformation.estimateTime()
                .divide(new BigDecimal("60"), 4, RoundingMode.HALF_UP);

        BigDecimal deliveryFee = baseTax
                .add(distanceInKm.multiply(kmTax))
                .add(timeInMinutes.multiply(minTax))
                .setScale(2, RoundingMode.HALF_UP);

        // retorna -1 se deliveryFee for menor, 0 se forem iguais, 1 se delivery fee for maior
        if(deliveryFee.compareTo(minDeliveryFee) < 0) {
            System.out.println("Entrou no if");
            deliveryFee = minDeliveryFee;
        }

        // monta o body de resposta
        return new CalcDeliveryFeeResponseDTO(
                deliveryFee,
                distanceInKm,
                timeInMinutes.setScale(0, RoundingMode.HALF_UP)
        );
    }
}
