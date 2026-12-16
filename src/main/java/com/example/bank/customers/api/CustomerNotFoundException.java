package com.example.bank.customers.api;

import java.util.UUID;

public class CustomerNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public CustomerNotFoundException(UUID customerId) {
        super("No customer " + customerId);
    }
}
