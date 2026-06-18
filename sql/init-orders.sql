CREATE TABLE IF NOT EXISTS orders (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    user_email VARCHAR(180) NOT NULL,
    status VARCHAR(30) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    total_amount NUMERIC(12, 2) NOT NULL CHECK (total_amount >= 0)
);

CREATE TABLE IF NOT EXISTS order_items (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    book_id BIGINT NOT NULL,
    title VARCHAR(180) NOT NULL,
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    unit_price NUMERIC(12, 2) NOT NULL CHECK (unit_price >= 0)
);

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
