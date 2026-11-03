package com.deliciastuty.backend.application.domain.services;

import com.deliciastuty.backend.application.adapters.in.DTOs.address.AddAddressResponseDTO;
import com.deliciastuty.backend.application.adapters.in.DTOs.order.*;
import com.deliciastuty.backend.application.domain.enums.DeliveryType;
import com.deliciastuty.backend.application.domain.enums.StatusOrder;
import com.deliciastuty.backend.application.domain.enums.UserRoles;
import com.deliciastuty.backend.application.domain.exceptions.*;
import com.deliciastuty.backend.application.domain.objects.*;
import com.deliciastuty.backend.application.domain.ports.in.OrderUseCases;
import com.deliciastuty.backend.application.domain.ports.out.*;
import com.deliciastuty.backend.application.domain.ports.out.dto.PaymentItemParam;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService implements OrderUseCases {
    private final ProductOutputPort productOutputPort;
    private final AddressOutputPort addressOutputPort;
    private final OrderOutputPort orderOutputPort;
    private final OrderItemsOutputPort orderItemsOutputPort;
    private final InfinitePayOutputPort infinitePayOutputPort;

    @Override
    @Transactional
    public CreateOrderResponseDTO createOrder(CreateOrderDTO body, User user) {
        Address userAddress = null;

        if (body.deliveryType() == DeliveryType.DELIVERY) {
            if (!addressOutputPort.userHasAddress(user.getId())) throw new AddressRequiredException();

            userAddress = addressOutputPort.findOneByIdAndUser_id(body.address_id(), user.getId()).orElseThrow(() ->
                    new AddressNotFoundException("The address with these parameters was not found."));
        }

        // gera o uuid da order antes de mandar para o DB para tbm ser utilizada na geracao do link de pagamento
        String orderId = UUID.randomUUID().toString();

        BigDecimal totalValue = BigDecimal.ZERO;
        List<OrderItems> orderItemsToSave = new ArrayList<>();
        List<PaymentItemParam> paymentItemParamsList = new ArrayList<>();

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

            // cria o objeto a ser enviado para as informacoes do link de pagamento
            PaymentItemParam paymentItemParam = new PaymentItemParam(
                    amountRequested,
                    product.getValue().multiply(BigDecimal.valueOf(100)).intValue(),
                    product.getDescription()
            );
            paymentItemParamsList.add(paymentItemParam);
        }

        totalValue = totalValue.setScale(2, RoundingMode.HALF_UP);

        String paymentUrl;
        try {
            paymentUrl = infinitePayOutputPort.createPaymentLink(orderId, paymentItemParamsList, user, body.deliveryType(), userAddress);
        } catch (Exception e) {
            System.out.println("=== ERRO AO GERAR LINK DE PAGAMENTO ===");
            System.out.println("Mensagem: " + e.getMessage());
            e.printStackTrace(); // <--- Isso vai dar o print completo da linha exata onde deu ruim
            System.out.println("========================================");

            throw new PaymentGatewayException("Error during create a payment link.");
        }

        Order orderDB = orderOutputPort.save(
                Order.builder()
                        .id(orderId)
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

    @Override
    public GetOrderResponseDTO getOneOrder(String id, User user) {
        Order order = (user.getRole() == UserRoles.USER)
                ? orderOutputPort.findByIdAndUser(id, user.getId()).orElseThrow(() -> new OrderNotFoundException(id))
                : orderOutputPort.findById(id).orElseThrow(() -> new OrderNotFoundException(id));

        AddAddressResponseDTO addressDTO = (order.getAddress() != null)
                ? new AddAddressResponseDTO(order.getAddress())
                : null;

        // mapeia a lista de itens
        List<OrderItems> orderItemsList = orderItemsOutputPort.findAllByOrderId(order.getId());

        List<ItemsOrderTemplate> itemsDTO = orderItemsList.stream()
                .map(item -> new ItemsOrderTemplate(
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getProduct().getType(),
                        item.getUnitValue(),
                        item.getAmount()
                ))
                .toList();

        return new GetOrderResponseDTO(
                order.getId(),
                order.getStatus(),
                order.getDeliveryType(),
                order.getTotalValue(),
                order.getPaymentUrl(),
                order.getDate(),
                order.getTime(),
                addressDTO,
                itemsDTO
        );
    }
}
