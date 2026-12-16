-- Demo data, loaded only with the "demo" profile.
INSERT INTO customers.customer (id, name, verification_status, verified_at, rejection_reason) VALUES
    ('00000000-0000-0000-0000-000000000001', 'Verified Customer', 'VERIFIED', now(), NULL),
    ('00000000-0000-0000-0000-000000000002', 'Pending Customer',  'PENDING',  NULL,  NULL),
    ('00000000-0000-0000-0000-000000000003', 'Rejected Customer', 'REJECTED', NULL,  'DOCUMENTS_EXPIRED');
