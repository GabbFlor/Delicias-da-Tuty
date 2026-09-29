package com.deliciastuty.backend.application.adapters.out;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductJpa extends JpaRepository<ProductEntity, String> {
}
