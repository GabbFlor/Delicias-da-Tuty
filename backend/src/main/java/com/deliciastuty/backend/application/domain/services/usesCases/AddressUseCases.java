package com.deliciastuty.backend.application.domain.services.usesCases;

import com.deliciastuty.backend.application.adapters.in.DTOs.address.AddAddressDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.address.AddAddressResponseDTO;
import com.deliciastuty.backend.application.domain.objects.User;

import java.util.List;

public interface AddressUseCases {
    AddAddressResponseDTO save (AddAddressDTO address, User user);

    AddAddressResponseDTO findByIdAndUser(String id, User user);

    List<AddAddressResponseDTO> findAllByUser(User user);
}
