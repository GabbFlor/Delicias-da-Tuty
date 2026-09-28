package com.deliciastuty.backend.application.adapters.out.contracts;

import com.deliciastuty.backend.application.domain.objects.Address;

import java.util.List;
import java.util.Optional;

public interface AddressOutputPort {
    Address save (Address address);

    Optional<Address> findMainAddressByUserId(String user_id);

    Optional<Address> findOneById(String id);

    List<Address> findAllByUserId(String user_id);
}
