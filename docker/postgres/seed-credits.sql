-- Demandes de crédit variées (PENDING, APPROVED, REJECTED sur ANGULAR et TELEGRAM)
INSERT INTO credit_request (
    reference, amount, duration_months, status, decision_reason,
    user_sub, customer_email, channel, created_at, decided_at, decided_by
) VALUES
      -- En attente (PENDING)
      ('CRD-2026-DEMO0001', 50000.00,  24, 'PENDING',  NULL,
       'sub-amine-001',  'amine.benali@flowbank.ma',    'ANGULAR',  NOW() - INTERVAL '1 day',  NULL, NULL),
      ('CRD-2026-DEMO0002', 120000.00, 60, 'PENDING',  NULL,
       'sub-salma-002',  'salma.elidrissi@flowbank.ma', 'TELEGRAM', NOW() - INTERVAL '2 days', NULL, NULL),
      ('CRD-2026-DEMO0003', 30000.00,  12, 'PENDING',  NULL,
       'sub-youssef-003','youssef.tazi@flowbank.ma',    'ANGULAR',  NOW() - INTERVAL '3 days', NULL, NULL),
      ('CRD-2026-DEMO0004', 250000.00, 84, 'PENDING',  NULL,
       'sub-kenza-004',  'kenza.mansouri@flowbank.ma',  'TELEGRAM', NOW() - INTERVAL '5 hours', NULL, NULL),

      -- Acceptées (APPROVED)
      ('CRD-2026-DEMO0005', 80000.00,  36, 'APPROVED', 'Taux d''endettement conforme et revenus stables.',
       'sub-amine-001',  'amine.benali@flowbank.ma',    'ANGULAR',  NOW() - INTERVAL '15 days', NOW() - INTERVAL '13 days', 'conseiller1'),
      ('CRD-2026-DEMO0006', 150000.00, 48, 'APPROVED', 'Dossier complet et historique bancaire satisfaisant.',
       'sub-omar-005',   'omar.chraibi@flowbank.ma',    'TELEGRAM', NOW() - INTERVAL '20 days', NOW() - INTERVAL '18 days', 'conseiller1'),
      ('CRD-2026-DEMO0007', 40000.00,  18, 'APPROVED', 'Capacité de remboursement validée.',
       'sub-salma-002',  'salma.elidrissi@flowbank.ma', 'ANGULAR',  NOW() - INTERVAL '10 days', NOW() - INTERVAL '9 days',  'conseiller1'),

      -- Refusées (REJECTED)
      ('CRD-2026-DEMO0008', 400000.00, 60, 'REJECTED', 'Taux d''endettement supérieur au seuil autorisé (40%).',
       'sub-youssef-003','youssef.tazi@flowbank.ma',    'ANGULAR',  NOW() - INTERVAL '12 days', NOW() - INTERVAL '10 days', 'conseiller1'),
      ('CRD-2026-DEMO0009', 95000.00,  12, 'REJECTED', 'Durée trop courte par rapport au revenu mensuel déclaré.',
       'sub-kenza-004',  'kenza.mansouri@flowbank.ma',  'TELEGRAM', NOW() - INTERVAL '7 days',  NOW() - INTERVAL '6 days',  'conseiller1')
ON CONFLICT (reference) DO NOTHING;

-- Comptes Telegram déjà liés (pour tester la démo sans relier manuellement)
INSERT INTO telegram_link (user_sub, customer_email, telegram_chat_id, verified_at) VALUES
    ('sub-salma-002', 'salma.elidrissi@flowbank.ma', 900000001, NOW() - INTERVAL '25 days'),
    ('sub-kenza-004', 'kenza.mansouri@flowbank.ma',  900000002, NOW() - INTERVAL '15 days'),
    ('sub-omar-005',  'omar.chraibi@flowbank.ma',    900000003, NOW() - INTERVAL '30 days')
ON CONFLICT (user_sub) DO NOTHING;
