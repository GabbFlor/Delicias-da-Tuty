package com.deliciastuty.backend.application.adapters.out.mysql;

import com.deliciastuty.backend.application.domain.ports.out.AddressOutputPort;
import com.deliciastuty.backend.application.adapters.out.mysql.mappers.AddressMapper;
import com.deliciastuty.backend.application.domain.objects.Address;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AddressRepository implements AddressOutputPort {
    private final AddressJpa addressJpa;
    private final AddressMapper addressMapper;

    @Override
    public Address save(Address address) {
        return addressMapper.toDomain(addressJpa.save(addressMapper.toEntity(address)));
    }

    // usa-se o transational por causa do bgl do LAZY lá na entidade de address
    @Transactional(readOnly = true)
    @Override
    public Optional<Address> findMainAddressByUserId(String user_id) {
        return addressJpa.findByUserIdAndMainAddressTrue(user_id)
                .map(addressMapper::toDomain);
    }

    @Override
    public Optional<Address> findOneByIdAndUser_id(String id, String user_id) {
        return addressJpa.findByIdAndUserId(id, user_id).map(addressMapper::toDomain);
    }

    @Override
    public List<Address> findAllByUserId(String user_id) {
        // mapeia um por um da lista para o objeto de domínio
        return addressJpa.findAllByUserId(user_id)
                .stream()
                .map(addressMapper::toDomain)
                .toList();
    }

    @Override
    public Boolean userHasAddress(String user_id) {
        List<Address> userAddresses = addressJpa.findAllByUserId(user_id).stream().map(addressMapper::toDomain).toList();

        // se nao estiver vazio = true
        // se tiver vazio = false
        return !userAddresses.isEmpty();
    }


}
