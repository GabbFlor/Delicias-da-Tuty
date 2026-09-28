package com.deliciastuty.backend.application.adapters.out;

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
    public User save(User user) {
        return userMapper.toDomain(userJpa.save(userMapper.toEntity(user)));
    }
}
