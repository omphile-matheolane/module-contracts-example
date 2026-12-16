package com.example.bank.customers.internal;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Public only because Spring Data needs it to be. The package name is the only
 * thing warning other modules off; Rule 1 in ModuleContractsTest enforces it.
 */
public interface CustomerRepository extends JpaRepository<Customer, UUID> {}
