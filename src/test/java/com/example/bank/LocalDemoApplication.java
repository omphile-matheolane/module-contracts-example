package com.example.bank;

import org.springframework.boot.SpringApplication;

/**
 * Runs the real application against the embedded PostgreSQL, so the demo works
 * on any machine with Java 21:
 *
 * <pre>mvn spring-boot:test-run -Dspring-boot.run.profiles=demo</pre>
 */
public class LocalDemoApplication {

    public static void main(String[] args) {
        SpringApplication.from(BankApplication::main)
                .with(EmbeddedPostgresConfiguration.class)
                .run(args);
    }
}
