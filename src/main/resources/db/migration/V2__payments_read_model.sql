-- Listing 3: the read model Payments publishes for Reporting.

CREATE SCHEMA payments_contract;

CREATE VIEW payments_contract.settled_payments_v1 AS
SELECT p.id AS payment_id, p.customer_id, p.amount, p.currency, p.settled_at
FROM   payments.payment p
WHERE  p.status = 'SETTLED';

-- Reporting connects as this role. It can read the view, and nothing in the
-- payments schema, because PostgreSQL checks the view's underlying tables
-- against the view owner's privileges.
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'reporting_reader') THEN
        CREATE ROLE reporting_reader LOGIN PASSWORD 'reporting';
    END IF;
END
$$;

GRANT USAGE ON SCHEMA payments_contract TO reporting_reader;
GRANT SELECT ON payments_contract.settled_payments_v1 TO reporting_reader;
