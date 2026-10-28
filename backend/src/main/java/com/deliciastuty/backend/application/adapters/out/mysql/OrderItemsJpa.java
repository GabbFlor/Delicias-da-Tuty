package com.deliciastuty.backend.application.adapters.out.mysql;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderItemsJpa extends JpaRepository<OrderItemsEntity, String> {
    List<OrderItemsEntity> findAllByOrderId(String orderId);
}
