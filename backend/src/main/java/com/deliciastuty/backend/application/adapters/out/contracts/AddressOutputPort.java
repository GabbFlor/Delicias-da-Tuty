package com.deliciastuty.backend.application.adapters.out.contracts;

import com.deliciastuty.backend.application.domain.objects.Address;

import java.util.Optional;

public interface AddressOutputPort {
    Address save (Address address);

    Optional<Address> findMainAddressByUserId(String user_id);
}
