package com.deliciastuty.backend.application.domain.exceptions;

public class OrderNotFoundException extends RuntimeException {
    public OrderNotFoundException(String id) {
        super("Order has not found with this id: " + id);
    }
}
