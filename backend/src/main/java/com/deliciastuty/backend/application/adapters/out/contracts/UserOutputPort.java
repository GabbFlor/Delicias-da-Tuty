package com.deliciastuty.backend.application.adapters.out.contracts;

import com.deliciastuty.backend.application.adapters.out.UserEntity;

import java.util.Optional;

public interface UserOutputPort {
    Optional<UserEntity> findByEmailUserDetails(String email);
}
