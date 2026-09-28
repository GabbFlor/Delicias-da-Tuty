package com.deliciastuty.backend.application.domain.services.usesCases;

import com.deliciastuty.backend.application.adapters.in.DTOs.AddAddressDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.AddAddressResponseDTO;
import com.deliciastuty.backend.application.domain.objects.User;

public interface AddressUseCases {
    AddAddressResponseDTO save (AddAddressDTO address, User user);
}
