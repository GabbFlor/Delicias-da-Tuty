package com.deliciastuty.backend.application.domain.services;

import com.deliciastuty.backend.application.adapters.in.DTOs.address.AddAddressDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.address.AddAddressResponseDTO;
import com.deliciastuty.backend.application.adapters.out.contracts.AddressOutputPort;
import com.deliciastuty.backend.application.domain.exceptions.AddressNotFoundException;
import com.deliciastuty.backend.application.domain.objects.Address;
import com.deliciastuty.backend.application.domain.objects.User;
import com.deliciastuty.backend.application.domain.services.usesCases.AddressUseCases;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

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
                .postalCode(addressDTO.postalCode())
                .mainAddress(addressDTO.mainAddress())
                .build();

        Address savedAddress = addressOutputPort.save(addressInfo);

        return new AddAddressResponseDTO(savedAddress);
    }

    @Override
    public AddAddressResponseDTO findByIdAndUser(String id, User user) {
        Address address = addressOutputPort.findOneByIdAndUser_id(id, user.getId()).orElseThrow(() ->
                new AddressNotFoundException("The address with these parameters was not found.")
        );

        return new AddAddressResponseDTO(address);
    }

    @Override
    public List<AddAddressResponseDTO> findAllByUser(User user) {
        return addressOutputPort.findAllByUserId(user.getId())
                .stream()
                .map(AddAddressResponseDTO::new)
                .toList();
    }

    private void unsetCurrentMainAddress(String user_id) {
        // verifica se tem outro address marcado como principal, se tiver, desmarca-o
        addressOutputPort.findMainAddressByUserId(user_id).ifPresent(address -> {
            address.setMainAddress(false);
            addressOutputPort.save(address);
        });
    }
}
