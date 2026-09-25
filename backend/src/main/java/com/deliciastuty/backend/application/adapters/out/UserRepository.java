package com.deliciastuty.backend.application.adapters.out;

import com.deliciastuty.backend.application.adapters.out.contracts.UserOutputPort;
import com.deliciastuty.backend.application.domain.objects.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserRepository implements UserOutputPort {
    private final UserJpa userJpa;

    @Override
    public Optional<UserEntity> findByEmailUserDetails(String email) {
        return userJpa.findByEmail(email);
    }

    @Override
    public User save(User user) {
        return toDomain(userJpa.save(toEntity(user)));
    }


    // metodos que passam dados do obj do dominio para entidade e vise-versa
    private User toDomain(UserEntity entity) {
        User user = new User();
        user.setId(entity.getId());
        user.setName(entity.getName());
        user.setCpf(entity.getCpf());
        user.setEmail(entity.getEmail());
        user.setPhone(entity.getPhone());
        user.setRole(entity.getRole());
        user.setMultifactorEnabled(entity.getMultifactorEnabled());
        user.setPassword(entity.getPassword());

        return user;
    }
    private UserEntity toEntity(User user) {
        UserEntity userEntity = new UserEntity();
        userEntity.setId(user.getId());
        userEntity.setName(user.getName());
        userEntity.setCpf(user.getCpf());
        userEntity.setEmail(user.getEmail());
        userEntity.setPhone(user.getPhone());
        userEntity.setRole(user.getRole());
        userEntity.setMultifactorEnabled(user.getMultifactorEnabled());
        userEntity.setPassword(user.getPassword());

        return userEntity;
    }
}
