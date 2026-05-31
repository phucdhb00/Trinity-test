-- V2: Seed sample products + promotions + coupon

-- Products
INSERT INTO products (sku, name, price) VALUES
    ('A100', 'Product Alpha', 100.00),
    ('B200', 'Product Beta',   50.00),
    ('C300', 'Product Gamma',  75.00);

-- Promotions
INSERT INTO promotions (type, description, config, active) VALUES
    ('PERCENTAGE_DISCOUNT',
     '10% off order total',
     '{"discountPercent": 10}'::jsonb,
     TRUE),

    ('BUY_X_GET_Y',
     'Buy 2 Get 1 Free',
     '{"buyX": 2, "freeY": 1}'::jsonb,
     TRUE),

    ('VIP_DISCOUNT',
     'VIP customer extra 5% discount',
     '{"discountPercent": 5}'::jsonb,
     TRUE);

-- Coupons
INSERT INTO coupons (code, discount_amount, active) VALUES
    ('SUMMER10', 10.00, TRUE),
    ('SAVE5',     5.00, TRUE);
