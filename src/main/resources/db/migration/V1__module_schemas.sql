-- One schema per module. Each module reads and writes only its own schema.

CREATE SCHEMA customers;
CREATE SCHEMA payments;
CREATE SCHEMA notifications;

CREATE TABLE customers.customer (
    id                  uuid PRIMARY KEY,
    name                text        NOT NULL,
    verification_status varchar(16) NOT NULL,
    verified_at         timestamptz,
    rejection_reason    text
);

CREATE TABLE payments.payment (
    id          uuid PRIMARY KEY,
    customer_id uuid           NOT NULL,
    amount      numeric(19, 2) NOT NULL,
    currency    varchar(3)     NOT NULL,
    status      varchar(16)    NOT NULL,
    hold_reason text,
    settled_at  timestamptz
);

CREATE TABLE notifications.processed_event (
    listener text NOT NULL,
    event_id uuid NOT NULL,
    PRIMARY KEY (listener, event_id)
);

CREATE TABLE notifications.outgoing_message (
    id          bigserial PRIMARY KEY,
    customer_id uuid        NOT NULL,
    template    text        NOT NULL,
    created_at  timestamptz NOT NULL DEFAULT now()
);
