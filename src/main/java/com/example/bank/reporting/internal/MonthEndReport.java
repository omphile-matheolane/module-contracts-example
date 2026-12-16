package com.example.bank.reporting.internal;

import com.example.bank.reporting.api.MonthEndTotals;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Reads the view that Payments publishes, never its tables. In production,
 * Reporting would connect as reporting_reader so a direct join fails; see
 * ReadModelBoundaryTest. This demo shares one connection pool for simplicity.
 */
@Component
class MonthEndReport implements MonthEndTotals {

    private final JdbcTemplate jdbc;

    MonthEndReport(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Map<String, BigDecimal> settledTotals(YearMonth month) {
        OffsetDateTime from = month.atDay(1).atStartOfDay().atOffset(ZoneOffset.UTC);
        OffsetDateTime to = from.plusMonths(1);
        Map<String, BigDecimal> totals = new LinkedHashMap<>();
        jdbc.query("""
                SELECT currency, sum(amount) AS total
                FROM   payments_contract.settled_payments_v1
                WHERE  settled_at >= ? AND settled_at < ?
                GROUP  BY currency
                ORDER  BY currency
                """,
                rs -> {
                    totals.put(rs.getString("currency"), rs.getBigDecimal("total"));
                },
                from, to);
        return totals;
    }
}
