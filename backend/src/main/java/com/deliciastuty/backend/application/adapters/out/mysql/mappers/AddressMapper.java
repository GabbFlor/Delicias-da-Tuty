package com.deliciastuty.backend.application.adapters.out.mysql.mappers;

import com.deliciastuty.backend.application.adapters.out.mysql.AddressEntity;
import com.deliciastuty.backend.application.domain.objects.Address;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AddressMapper {

    private final UserMapper userMapper;

    public Address toDomain(AddressEntity entity) {
        if (entity == null) {
            return null;
        }

        Address address = new Address();
        address.setId(entity.getId());
        address.setUser(userMapper.toDomain(entity.getUser()));
        address.setStreet(entity.getStreet());
        address.setNumber(entity.getNumber());
        address.setComplement(entity.getComplement());
        address.setNeighborhood(entity.getNeighborhood());
        address.setCity(entity.getCity());
        address.setPostalCode(entity.getPostalCode());
        address.setState(entity.getState());
        address.setLatitude(entity.getLatitude());
        address.setLongitude(entity.getLongitude());
        address.setMainAddress(entity.getMainAddress());

        return address;
    }

    public AddressEntity toEntity(Address domain) {
        if (domain == null) {
            return null;
        }

        AddressEntity entity = new AddressEntity();
        entity.setId(domain.getId());
        entity.setUser(userMapper.toEntity(domain.getUser()));
        entity.setStreet(domain.getStreet());
        entity.setNumber(domain.getNumber());
        entity.setComplement(domain.getComplement());
        entity.setNeighborhood(domain.getNeighborhood());
        entity.setCity(domain.getCity());
        entity.setPostalCode(domain.getPostalCode());
        entity.setState(domain.getState());
        entity.setLatitude(domain.getLatitude());
        entity.setLongitude(domain.getLongitude());
        entity.setMainAddress(domain.getMainAddress());

        return entity;
    }
}