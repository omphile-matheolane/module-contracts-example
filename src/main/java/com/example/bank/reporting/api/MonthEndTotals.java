package com.example.bank.reporting.api;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Map;

public interface MonthEndTotals {

    /** Settled totals per currency for the month, read from the Payments read model. */
    Map<String, BigDecimal> settledTotals(YearMonth month);
}
