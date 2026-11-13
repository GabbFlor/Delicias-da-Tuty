package com.deliciastuty.backend.application.domain.ports.out;

import com.deliciastuty.backend.application.domain.objects.Order;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrderOutputPort {
    Order save (Order order);

    Optional<Order> findByIdAndUser(String id, String user_id);

    Optional<Order> findById(String id);

    Optional<Order> findBySecretIdentifier(String secretIdentifier);

    List<Order> findExpiredOrders(LocalDateTime threshold);
}
