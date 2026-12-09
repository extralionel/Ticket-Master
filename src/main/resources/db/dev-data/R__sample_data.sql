-- Local development data only. Loaded through the "local" profile (see application-local.yaml).
-- Repeatable migration: re-runs when this file changes, so every insert must be idempotent.

INSERT INTO venue (id, name, city, capacity)
VALUES ('01950000-0000-7000-8000-000000000001', 'Palacio de Congresos', 'Madrid', 3000),
       ('01950000-0000-7000-8000-000000000002', 'Fira Gran Via', 'Barcelona', 5000),
       ('01950000-0000-7000-8000-000000000003', 'Palacio Euskalduna', 'Bilbao',
        1500) ON CONFLICT (id) DO NOTHING;

INSERT INTO event (id, venue_id, organizer_id, name, description, starts_at, status)
VALUES ('01950000-0000-7000-8000-000000000101', '01950000-0000-7000-8000-000000000001',
        'b0000000-0000-4000-8000-000000000001',
        'Spring Madrid Summit', 'Spring Boot 4, Spring AI and the future of the JVM',
        '2027-03-18 09:00:00+01', 'PUBLISHED'),
       ('01950000-0000-7000-8000-000000000102', '01950000-0000-7000-8000-000000000002',
        'b0000000-0000-4000-8000-000000000001',
        'Java Barcelona Conf', 'Two days of modern Java, from Valhalla to Leyden',
        '2027-06-10 09:00:00+02', 'PUBLISHED'),
       ('01950000-0000-7000-8000-000000000103', '01950000-0000-7000-8000-000000000003',
        'b0000000-0000-4000-8000-000000000001',
        'Kubernetes Bilbao Day', 'Platform engineering and cloud native operations',
        '2027-10-07 09:30:00+02', 'DRAFT'),
       ('01950000-0000-7000-8000-000000000104', '01950000-0000-7000-8000-000000000001',
        'b0000000-0000-4000-8000-000000000001',
        'Cloud Native Madrid', 'Observability, service meshes and GitOps',
        '2027-05-20 10:00:00+02', 'CANCELLED') ON CONFLICT (id) DO NOTHING;

INSERT INTO ticket_type (id, event_id, name, price, quota)
VALUES ('01950000-0000-7000-8000-000000001011', '01950000-0000-7000-8000-000000000101', 'General',
        99.00, 1000),
       ('01950000-0000-7000-8000-000000001012', '01950000-0000-7000-8000-000000000101', 'VIP',
        249.00, 100),
       ('01950000-0000-7000-8000-000000001013', '01950000-0000-7000-8000-000000000101',
        'Early Bird', 59.00, 200),
       ('01950000-0000-7000-8000-000000001021', '01950000-0000-7000-8000-000000000102', 'General',
        99.00, 1000),
       ('01950000-0000-7000-8000-000000001022', '01950000-0000-7000-8000-000000000102', 'VIP',
        249.00, 100),
       ('01950000-0000-7000-8000-000000001023', '01950000-0000-7000-8000-000000000102',
        'Early Bird', 59.00, 200),
       ('01950000-0000-7000-8000-000000001031', '01950000-0000-7000-8000-000000000103', 'General',
        99.00, 1000),
       ('01950000-0000-7000-8000-000000001041', '01950000-0000-7000-8000-000000000104', 'General',
        99.00, 1000),
       ('01950000-0000-7000-8000-000000001042', '01950000-0000-7000-8000-000000000104', 'VIP',
        249.00, 100) ON CONFLICT (id) DO NOTHING;

-- Test Arena: 10 upcoming published events with 3 ticket types each, to make N+1 visible
INSERT INTO venue (id, name, city, capacity) VALUES
    ('01950000-0000-7000-8000-000000000004', 'Test Arena', 'Valencia', 8000)
    ON CONFLICT (id) DO NOTHING;

INSERT INTO event (id, venue_id, organizer_id, name, description, starts_at, status)
SELECT format('01950000-0000-7000-8000-0000000002%s', lpad(n::text, 2, '0'))::uuid,
    '01950000-0000-7000-8000-000000000004',
       'b0000000-0000-4000-8000-000000000001',
       'Test Arena Event ' || n,
       'Sample event to measure N+1 queries',
       timestamptz '2027-04-01 10:00:00+02' + make_interval(days => n * 7),
    'PUBLISHED'
FROM generate_series(1, 10) AS n
    ON CONFLICT (id) DO NOTHING;

INSERT INTO ticket_type (id, event_id, name, price, quota)
SELECT format('01950000-0000-7000-8000-000000003%s%s', lpad(e::text, 2, '0'), t.idx)::uuid,
    format('01950000-0000-7000-8000-0000000002%s', lpad(e::text, 2, '0'))::uuid,
    t.name, t.price, t.quota
FROM generate_series(1, 10) AS e
         CROSS JOIN (VALUES (1, 'General', 99.00, 500),
                            (2, 'VIP', 249.00, 50),
                            (3, 'Early Bird', 59.00, 100)) AS t(idx, name, price, quota)
    ON CONFLICT (id) DO NOTHING;

-- Inventory: live stock for every sample ticket type (dev only)
INSERT INTO ticket_stock (ticket_type_id, event_id, quota, reserved, sold)
SELECT id, event_id, quota, 0, 0 FROM ticket_type
    ON CONFLICT (ticket_type_id) DO NOTHING;

-- Sample events created before V8 got the placeholder owner: they belong to olga (dev only)
UPDATE event SET organizer_id = 'b0000000-0000-4000-8000-000000000001'
WHERE organizer_id = '00000000-0000-0000-0000-000000000000'
  AND id::text LIKE '01950000-0000-7000-8000-%';