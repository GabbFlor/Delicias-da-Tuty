package com.deliciastuty.backend.application.adapters.out.mysql;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemsJpa extends JpaRepository<OrderItemsEntity, String> {
}
