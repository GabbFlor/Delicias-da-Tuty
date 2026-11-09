package com.deliciastuty.backend.application.domain.ports.out;

import com.deliciastuty.backend.application.domain.enums.DeliveryType;
import com.deliciastuty.backend.application.domain.objects.Address;
import com.deliciastuty.backend.application.domain.objects.User;
import com.deliciastuty.backend.application.domain.ports.out.dto.PaymentItemParam;

import java.util.List;

public interface InfinitePayOutputPort {
    String createPaymentLink(
            String order_nsu,
            List<PaymentItemParam> productList,
            User user,
            DeliveryType deliveryType,
            Address address
    );
}
