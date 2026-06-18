CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(180) NOT NULL,
    email VARCHAR(180) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(60) NOT NULL,
    avatar_url TEXT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

TRUNCATE TABLE users RESTART IDENTITY CASCADE;

INSERT INTO users (id, full_name, email, password_hash, role, avatar_url, active, created_at, updated_at) VALUES
    (1, 'Lucía Martín', 'lucia@relatosdepapel.com', '$2y$10$VVFLWp3SKQ/LDCNMTEho1O6PDPNUSgSRjKeHE9t2wxzEHFYV1ZTM2', 'ROLE_CUSTOMER', 'https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=320&q=80', TRUE, TIMESTAMP '2026-01-01 09:00:00', TIMESTAMP '2026-01-01 09:00:00'),
    (2, 'Admin Relatos', 'admin@relatosdepapel.com', '$2y$10$VVFLWp3SKQ/LDCNMTEho1O6PDPNUSgSRjKeHE9t2wxzEHFYV1ZTM2', 'ROLE_ADMIN', 'https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=320&q=80', TRUE, TIMESTAMP '2026-01-01 09:05:00', TIMESTAMP '2026-01-01 09:05:00');
