package com.deliciastuty.backend.application.adapters.out;

import com.deliciastuty.backend.application.adapters.out.contracts.AddressOutputPort;
import com.deliciastuty.backend.application.adapters.out.mappers.AddressMapper;
import com.deliciastuty.backend.application.domain.objects.Address;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AddressRepository implements AddressOutputPort {
    private final AddressJpa addressJpa;
    private final AddressMapper addressMapper;

    @Override
    public Address save(Address address) {
        return addressMapper.toDomain(addressJpa.save(addressMapper.toEntity(address)));
    }
}
