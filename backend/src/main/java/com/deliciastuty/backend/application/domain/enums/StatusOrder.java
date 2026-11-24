package com.deliciastuty.backend.application.domain.enums;

public enum StatusOrder {
    PENDING_PAYMENT,
    PREPARING,
    DELIVERING,
    FINISHED,
    CANCELLED,
    REFUNDED;

    public StatusOrder next(DeliveryType deliveryType) {
        if (deliveryType == null) {
            throw new IllegalArgumentException("Delivery type cannot be null.");
        }

        return switch (this) {
            case PREPARING -> switch (deliveryType) {
                case DELIVERY -> DELIVERING;
                case PICKUP -> FINISHED;
            };
            case DELIVERING -> switch (deliveryType) {
                case DELIVERY -> FINISHED;
                case PICKUP -> throw new IllegalStateException("Pickup does not pass by delivery status.");
            };
            case PENDING_PAYMENT ->
                    throw new IllegalStateException("The order still wait by payment confirm.");
            case FINISHED, CANCELLED, REFUNDED ->
                    throw new IllegalStateException("It is not possible to proceed the order with stats: " + this);
        };
    }
}
