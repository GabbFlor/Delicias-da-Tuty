package com.deliciastuty.backend.application.adapters.out.mysql.mappers;

import com.deliciastuty.backend.application.adapters.out.mysql.UserEntity;
import com.deliciastuty.backend.application.domain.objects.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toDomain(UserEntity entity) {
        if (entity == null) {
            return null;
        }

        User user = new User();
        user.setId(entity.getId());
        user.setName(entity.getName());
        user.setCpf(entity.getCpf());
        user.setEmail(entity.getEmail());
        user.setPhone(entity.getPhone());
        user.setRole(entity.getRole());
        user.setMultifactorEnabled(entity.getMultifactorEnabled());
        user.setMultifactorSecret(entity.getMultifactorSecret());
        user.setPassword(entity.getPassword());

        return user;
    }

    public UserEntity toEntity(User domain) {
        if (domain == null) {
            return null;
        }

        UserEntity entity = new UserEntity();
        entity.setId(domain.getId());
        entity.setName(domain.getName());
        entity.setCpf(domain.getCpf());
        entity.setEmail(domain.getEmail());
        entity.setPhone(domain.getPhone());
        entity.setRole(domain.getRole());
        entity.setMultifactorEnabled(domain.getMultifactorEnabled());
        entity.setMultifactorSecret(domain.getMultifactorSecret());
        entity.setPassword(domain.getPassword());

        return entity;
    }
}