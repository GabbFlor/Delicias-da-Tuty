package com.deliciastuty.backend.application.domain.ports.out;

import com.deliciastuty.backend.application.domain.objects.Address;

import java.util.List;
import java.util.Optional;

public interface AddressOutputPort {
    Address save (Address address);

    Optional<Address> findMainAddressByUserId(String user_id);

    Optional<Address> findOneByIdAndUser_id(String id, String user_id);

    List<Address> findAllByUserId(String user_id);

    Boolean userHasAddress(String user_id);
}
