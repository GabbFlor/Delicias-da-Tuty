package com.deliciastuty.backend.application.adapters.out.mysql;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RevokedTokenJpa extends JpaRepository<RevokedTokenEntity, String> {
}
