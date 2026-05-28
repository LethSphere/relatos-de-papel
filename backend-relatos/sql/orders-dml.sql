TRUNCATE TABLE order_items RESTART IDENTITY CASCADE;
TRUNCATE TABLE orders RESTART IDENTITY CASCADE;

INSERT INTO orders (id, user_id, user_email, status, created_at, total_amount) VALUES
    (1, 1, 'lucia@relatosdepapel.com', 'CREATED', TIMESTAMP '2026-05-20 09:30:00', 40.95),
    (2, 1, 'lucia@relatosdepapel.com', 'CREATED', TIMESTAMP '2026-05-24 18:15:00', 69.00);

INSERT INTO order_items (order_id, book_id, title, quantity, unit_price) VALUES
    (1, 1, 'Relatos de Papel Vol. 1', 1, 13.35),
    (1, 2, 'Relatos de Papel Vol. 2', 2, 13.80),
    (2, 7, 'Relatos de Papel Vol. 7', 2, 16.05),
    (2, 11, 'Relatos de Papel Vol. 11', 1, 17.85),
    (2, 15, 'Relatos de Papel Vol. 15', 1, 19.05);
