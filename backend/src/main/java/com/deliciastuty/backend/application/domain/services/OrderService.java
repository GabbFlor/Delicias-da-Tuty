package com.deliciastuty.backend.application.domain.services;

import com.deliciastuty.backend.application.adapters.in.DTOs.address.AddAddressResponseDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.order.CreateOrderDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.order.CreateOrderResponseDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.order.OrderTemplate;
import com.deliciastuty.backend.application.domain.enums.DeliveryType;
import com.deliciastuty.backend.application.domain.enums.StatusOrder;
import com.deliciastuty.backend.application.domain.exceptions.AddressNotFoundException;
import com.deliciastuty.backend.application.domain.exceptions.AddressRequiredException;
import com.deliciastuty.backend.application.domain.exceptions.InsufficientStockException;
import com.deliciastuty.backend.application.domain.exceptions.ProductNotFoundException;
import com.deliciastuty.backend.application.domain.objects.*;
import com.deliciastuty.backend.application.domain.ports.in.OrderUseCases;
import com.deliciastuty.backend.application.domain.ports.out.AddressOutputPort;
import com.deliciastuty.backend.application.domain.ports.out.OrderItemsOutputPort;
import com.deliciastuty.backend.application.domain.ports.out.OrderOutputPort;
import com.deliciastuty.backend.application.domain.ports.out.ProductOutputPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService implements OrderUseCases {
    private final ProductOutputPort productOutputPort;
    private final AddressOutputPort addressOutputPort;
    private final OrderOutputPort orderOutputPort;
    private final OrderItemsOutputPort orderItemsOutputPort;


    @Override
    @Transactional
    public CreateOrderResponseDTO createOrder(CreateOrderDTO body, User user) {
        Address userAddress = null;

        if (body.deliveryType() == DeliveryType.DELIVERY) {
            if (!addressOutputPort.userHasAddress(user.getId())) throw new AddressRequiredException();

            userAddress = addressOutputPort.findOneByIdAndUser_id(body.address_id(), user.getId()).orElseThrow(() ->
                    new AddressNotFoundException("The address with these parameters was not found."));
        }

        BigDecimal totalValue = BigDecimal.ZERO;

        List<OrderItems> orderItemsToSave = new ArrayList<>();

        // verifica um por um se existe e se tem estoque
        for (OrderTemplate item : body.data()) {
            String productId = item.id();
            Integer amountRequested = item.amount();

            Product product = productOutputPort.findOneById(productId).orElseThrow(() ->
                    new ProductNotFoundException("The produch with this id: '" + productId + "' was no found."));

            if (product.getAmount() < amountRequested) {
                throw new InsufficientStockException(product.getName(), amountRequested, product.getAmount());
            }

            productOutputPort.subtractProduct(productId, amountRequested);

            BigDecimal itemTotal = product.getValue().multiply(BigDecimal.valueOf(amountRequested));
            totalValue = totalValue.add(itemTotal);

            // cria o objeto a ser armazenado na tabela de relacionamento 'order_itens'
            OrderItems orderItens = OrderItems.builder()
                    .product(product)
                    .amount(amountRequested)
                    .unitValue(product.getValue())
                    .build();
            orderItemsToSave.add(orderItens);
        }

        totalValue = totalValue.setScale(2, RoundingMode.HALF_UP);

        // todo = continuar com a implementacao do gateway
        String paymentUrl = "www.youtube.com";

        Order orderDB = orderOutputPort.save(
                Order.builder()
                        .date(LocalDate.now())
                        .time(LocalTime.now())
                        .status(StatusOrder.PENDING_PAYMENT)
                        .paymentUrl(paymentUrl)
                        .deliveryType(body.deliveryType())
                        .address(userAddress)
                        .user(user)
                        .totalValue(totalValue)
                        .build()
        );

        // adiciona o id da order em cada item da lista de 'orderItens'
        for(OrderItems orderItens : orderItemsToSave) {
            orderItens.setOrder(orderDB);
        }

        orderItemsOutputPort.saveAll(orderItemsToSave);

        return new CreateOrderResponseDTO(
                orderDB.getId(),
                orderDB.getStatus(),
                orderDB.getTotalValue(),
                orderDB.getPaymentUrl(),
                orderDB.getDeliveryType(),
                new AddAddressResponseDTO(orderDB.getAddress()),
                orderDB.getDate(),
                orderDB.getTime()
        );
    }
}
