INSERT INTO bank_account (id, created_at, balance, type, customer_id) VALUES
    ('a3f1c8e2-4b7d-4e9a-9c12-1f3b5d7e9a01', NOW() - INTERVAL '180 days', 45200.50,  'CURRENT', 1),
    ('b7d4e2a9-8c3f-4a1b-8d56-2e4c6f8a0b02', NOW() - INTERVAL '90 days',  120000.00, 'SAVING',  1),
    ('c9e6f4b1-2d5a-4c8e-7f90-3a5d7b9c1d03', NOW() - INTERVAL '150 days', 18500.00,  'CURRENT', 2),
    ('d2a8b6c3-6f1e-4d4a-9b34-4c7e9f1a2e04', NOW() - INTERVAL '120 days', 78400.75,  'CURRENT', 3),
    ('e5c1d9f7-9a2b-4f6c-8e78-5d9a1b3c3f05', NOW() - INTERVAL '60 days',  15000.00,  'SAVING',  4),
    ('f8b3a7d5-1e4c-4b2e-7a12-6f1c3d5e4a06', NOW() - INTERVAL '30 days',  92300.00,  'CURRENT', 5)
ON CONFLICT (id) DO NOTHING;
