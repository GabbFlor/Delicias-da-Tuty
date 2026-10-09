package com.deliciastuty.backend.application.adapters.out.mysql;

import com.deliciastuty.backend.application.adapters.out.contracts.UserOutputPort;
import com.deliciastuty.backend.application.adapters.out.mappers.UserMapper;
import com.deliciastuty.backend.application.domain.objects.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserRepository implements UserOutputPort {
    private final UserJpa userJpa;
    private final UserMapper userMapper;

    @Override
    public Optional<UserEntity> findByEmailUserDetails(String email) {
        return userJpa.findByEmail(email);
    }

    @Override
    public Optional<User> findByCpf(String cpf) {
        return userJpa.findByCpf(cpf).map(userMapper::toDomain);
    }

    @Override
    public User save(User user) {
        return userMapper.toDomain(userJpa.save(userMapper.toEntity(user)));
    }

    @Override
    public Optional<User> findById(String user_id) {
        return userJpa.findById(user_id).map(userMapper::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userJpa.findByEmail(email).map(userMapper::toDomain);
    }
}
