package com.deliciastuty.backend.application.adapters.out.contracts;

import com.deliciastuty.backend.application.adapters.out.mysql.UserEntity;
import com.deliciastuty.backend.application.domain.objects.User;

import java.util.Optional;

public interface UserOutputPort {
    Optional<UserEntity> findByEmailUserDetails(String email);

    Optional<User> findByCpf(String cpf);

    User save(User user);

    Optional<User> findById(String user_id);

    Optional<User> findByEmail(String email);
}
