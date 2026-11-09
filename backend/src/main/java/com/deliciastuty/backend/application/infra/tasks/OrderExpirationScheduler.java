package com.deliciastuty.backend.application.infra.tasks;

import com.deliciastuty.backend.application.domain.objects.Order;
import com.deliciastuty.backend.application.domain.objects.OrderItems;
import com.deliciastuty.backend.application.domain.ports.in.PaymentUseCases;
import com.deliciastuty.backend.application.domain.ports.out.OrderOutputPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderExpirationScheduler {
    private final PaymentUseCases paymentUseCases;
    private final OrderOutputPort orderOutputPort;

    @Value("${MIN_TO_EXPIRE_PAYMENT}")
    private Integer minToExpirePayment;

    // de minuto a minuto
    @Scheduled(fixedDelay = 60000)
    public void checkExpiredOrders() {
        log.info("--------- Task checagem de pedidos expirados ---------");
        int totalToleranceMinutes = minToExpirePayment + 2;
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(totalToleranceMinutes);

        List<Order> expiredOrders = orderOutputPort.findExpiredOrders(threshold);

        if (expiredOrders.isEmpty()) {
            return;
        }

        for (Order order : expiredOrders) {
            log.info("Cancelando order com o id {}.", order.getId());

            paymentUseCases.cancelledPayment(order);
        }
    }
}
