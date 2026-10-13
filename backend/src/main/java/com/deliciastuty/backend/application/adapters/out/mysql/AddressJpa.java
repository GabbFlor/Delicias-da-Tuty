package com.deliciastuty.backend.application.adapters.out.mysql;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AddressJpa extends JpaRepository<AddressEntity, String> {
    Optional<AddressEntity> findByUserIdAndMainAddressTrue(String user_id);

    List<AddressEntity> findAllByUserId(String user_id);

    Optional<AddressEntity> findByIdAndUserId(String id, String userId);
}
