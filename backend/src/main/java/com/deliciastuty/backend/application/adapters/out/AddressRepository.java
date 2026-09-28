package com.deliciastuty.backend.application.adapters.out;

import com.deliciastuty.backend.application.adapters.out.contracts.AddressOutputPort;
import com.deliciastuty.backend.application.domain.objects.Address;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AddressRepository implements AddressOutputPort {
    private final AddressJpa addressJpa;

    @Override
    public Address save(Address address) {
        return toDomain(addressJpa.save(toEntity(address)));
    }

    private Address toDomain(AddressEntity entity) {
        Address address = new Address();
        address.setId(entity.getId());
        address.setUser_id(entity.getUser_id());
        address.setStreet(entity.getStreet());
        address.setNumber(entity.getNumber());
        address.setComplement(entity.getComplement());
        address.setNeighborhood(entity.getNeighborhood());
        address.setCity(entity.getCity());
        address.setState(entity.getState());
        address.setMainAddress(entity.getMainAddress());
        return address;
    }
    private AddressEntity toEntity(Address address) {
        AddressEntity entity = new AddressEntity();
        entity.setId(address.getId());
        entity.setUser_id(address.getUser_id());
        entity.setStreet(address.getStreet());
        entity.setNumber(address.getNumber());
        entity.setComplement(address.getComplement());
        entity.setNeighborhood(address.getNeighborhood());
        entity.setCity(address.getCity());
        entity.setState(address.getState());
        entity.setMainAddress(address.getMainAddress());
        return entity;
    }
}
