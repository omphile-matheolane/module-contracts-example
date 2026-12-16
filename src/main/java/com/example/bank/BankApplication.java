package com.example.bank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Each package directly under {@code com.example.bank} is a module. This root
 * package is the one place allowed to wire several modules together, so the
 * architecture rules skip it.
 */
@SpringBootApplication
@EnableAsync
public class BankApplication {

    public static void main(String[] args) {
        SpringApplication.run(BankApplication.class, args);
    }
}
