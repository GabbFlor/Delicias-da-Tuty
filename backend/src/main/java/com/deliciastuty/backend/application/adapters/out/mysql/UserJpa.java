package com.deliciastuty.backend.application.adapters.out.mysql;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserJpa extends JpaRepository<UserEntity, String> {

    // query usada na hora do login (encontra por email ou cpf)
    Optional<UserEntity> findByEmail(String email);

    Optional<UserEntity> findByCpf(String cpf);
}
