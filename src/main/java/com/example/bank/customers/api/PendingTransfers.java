package com.example.bank.customers.api;

/**
 * Declared by Customers, implemented by Payments. Customers can ask about
 * pending transfers without depending on Payments, so no cycle forms.
 */
public interface PendingTransfers {

    boolean hasPendingTransfers(CustomerId customerId);
}
