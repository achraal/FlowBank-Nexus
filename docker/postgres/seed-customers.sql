INSERT INTO customer (name, email) VALUES
    ('Amine Benali', 'amine.benali@flowbank.ma'),
    ('Salma El Idrissi', 'salma.elidrissi@flowbank.ma'),
    ('Youssef Tazi', 'youssef.tazi@flowbank.ma'),
    ('Kenza Mansouri', 'kenza.mansouri@flowbank.ma'),
    ('Omar Chraibi', 'omar.chraibi@flowbank.ma')
ON CONFLICT (email) DO NOTHING;
