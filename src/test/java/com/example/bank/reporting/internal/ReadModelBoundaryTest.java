package com.example.bank.reporting.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.bank.EmbeddedPostgresConfiguration;
import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

/** Listing 3 in action: the view is the only way in, and PostgreSQL protects its shape. */
@SpringBootTest
@Import(EmbeddedPostgresConfiguration.class)
class ReadModelBoundaryTest {

    @Autowired
    EmbeddedPostgres postgres;

    @Autowired
    JdbcTemplate owner;

    @Test
    void reportingReaderCanQueryTheViewButNotThePaymentsTable() throws SQLException {
        try (Connection reporting = DriverManager.getConnection(
                postgres.getJdbcUrl("reporting_reader", "postgres"), "reporting_reader", "reporting");
             Statement statement = reporting.createStatement()) {

            try (ResultSet rows = statement.executeQuery(
                    "SELECT count(*) FROM payments_contract.settled_payments_v1")) {
                assertThat(rows.next()).isTrue();
            }

            assertThatThrownBy(() -> statement.executeQuery("SELECT count(*) FROM payments.payment"))
                    .isInstanceOf(SQLException.class)
                    .hasMessageContaining("permission denied");
        }
    }

    @Test
    void postgresRefusesToDropAColumnThatThePublishedViewUses() {
        assertThatThrownBy(() -> owner.execute("ALTER TABLE payments.payment DROP COLUMN settled_at"))
                .hasMessageContaining("depend");
    }

    @Test
    void createOrReplaceViewCannotRemoveAColumn() {
        assertThatThrownBy(() -> owner.execute("""
                CREATE OR REPLACE VIEW payments_contract.settled_payments_v1 AS
                SELECT p.id AS payment_id, p.customer_id, p.amount, p.currency
                FROM   payments.payment p
                WHERE  p.status = 'SETTLED'
                """))
                .rootCause()
                .hasMessageContaining("cannot drop columns from view");
    }
}
