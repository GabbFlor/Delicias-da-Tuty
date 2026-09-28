package com.deliciastuty.backend.application.domain.services;

import com.deliciastuty.backend.application.adapters.in.DTOs.AddAddressDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.AddAddressResponseDTO;
import com.deliciastuty.backend.application.adapters.out.contracts.AddressOutputPort;
import com.deliciastuty.backend.application.domain.objects.Address;
import com.deliciastuty.backend.application.domain.objects.User;
import com.deliciastuty.backend.application.domain.services.usesCases.AddressUseCases;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AddressService implements AddressUseCases {
    private final AddressOutputPort addressOutputPort;

    @Override
    public AddAddressResponseDTO save(AddAddressDTO addressDTO, User user) {
        if(Boolean.TRUE.equals(addressDTO.mainAddress())) {
            unsetCurrentMainAddress(user.getId());
        }

        Address addressInfo = Address.builder()
                .user(user)
                .street(addressDTO.street())
                .number(addressDTO.number())
                .complement(addressDTO.complement())
                .neighborhood(addressDTO.neighborhood())
                .city(addressDTO.city())
                .state(addressDTO.state())
                .mainAddress(addressDTO.mainAddress())
                .build();

        Address savedAddress = addressOutputPort.save(addressInfo);

        return new AddAddressResponseDTO(
                savedAddress.getId(),
                savedAddress.getStreet(),
                savedAddress.getNumber(),
                savedAddress.getComplement(),
                savedAddress.getNeighborhood(),
                savedAddress.getCity(),
                savedAddress.getState(),
                savedAddress.getMainAddress()
        );
    }

    private void unsetCurrentMainAddress(String user_id) {
        // verifica se tem outro address marcado como principal, se tiver, desmarca-o
        addressOutputPort.findMainAddressByUserId(user_id).ifPresent(address -> {
            address.setMainAddress(false);
            addressOutputPort.save(address);
        });
    }
}
