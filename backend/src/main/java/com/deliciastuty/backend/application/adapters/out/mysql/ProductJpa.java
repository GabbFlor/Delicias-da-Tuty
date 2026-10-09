package com.deliciastuty.backend.application.adapters.out.mysql;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProductJpa extends JpaRepository<ProductEntity, String>, JpaSpecificationExecutor<ProductEntity> {
}
