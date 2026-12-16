package com.example.bank;

import com.example.bank.payments.api.PaymentOperations;
import com.example.bank.reporting.api.MonthEndTotals;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Walks through the article's scenarios when the app runs with the "demo" profile.
 * It only uses contract packages, the same way any other module would.
 */
@Component
@Profile("demo")
class DemoRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoRunner.class);

    // Seeded by db/demo/V100__demo_customers.sql
    static final UUID VERIFIED_CUSTOMER = UUID.fromString("00000000-0000-0000-0000-000000000001");
    static final UUID PENDING_CUSTOMER = UUID.fromString("00000000-0000-0000-0000-000000000002");
    static final UUID MISSING_CUSTOMER = UUID.fromString("00000000-0000-0000-0000-00000000dead");

    private final PaymentOperations payments;
    private final MonthEndTotals report;

    DemoRunner(PaymentOperations payments, MonthEndTotals report) {
        this.payments = payments;
        this.report = report;
    }

    @Override
    public void run(String... args) throws InterruptedException {
        UUID first = payments.createPayment(VERIFIED_CUSTOMER, new BigDecimal("250.00"), "ZAR");
        log.info("Hold for a verified customer: {}", payments.placeHold(first));
        payments.settle(first);

        UUID second = payments.createPayment(PENDING_CUSTOMER, new BigDecimal("80.00"), "ZAR");
        log.info("Hold for a customer still being verified: {}", payments.placeHold(second));

        // The facade returns Rejected instead of throwing, so the hold is still saved.
        UUID third = payments.createPayment(MISSING_CUSTOMER, new BigDecimal("10.00"), "ZAR");
        log.info("Hold for a missing customer: {}", payments.placeHold(third));

        Thread.sleep(500); // the settlement listener runs asynchronously, after commit
        log.info("Month-end totals from the read model: {}",
                report.settledTotals(YearMonth.now(ZoneOffset.UTC)));
    }
}
