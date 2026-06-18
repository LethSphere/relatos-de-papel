CREATE TABLE IF NOT EXISTS books (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(180) NOT NULL,
    author VARCHAR(120) NOT NULL,
    isbn VARCHAR(20) NOT NULL UNIQUE,
    category VARCHAR(80) NOT NULL,
    publication_date DATE NOT NULL,
    price NUMERIC(12, 2) NOT NULL CHECK (price >= 0),
    rating NUMERIC(2, 1) NOT NULL CHECK (rating >= 1.0 AND rating <= 5.0),
    stock INTEGER NOT NULL CHECK (stock >= 0),
    visible BOOLEAN NOT NULL,
    description TEXT NOT NULL,
    image_url TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

TRUNCATE TABLE books RESTART IDENTITY CASCADE;

INSERT INTO books (id, title, author, isbn, category, publication_date, price, rating, stock, visible, description, image_url, created_at, updated_at) VALUES
    (1, 'Relatos de Papel Vol. 1', 'Lucía Martín', '9780300000001', 'Fantasía', DATE '2010-01-01', 13.35, 3.6, 6, TRUE, 'Historia número 1 del catálogo académico de Relatos de Papel, usada para pruebas de búsqueda y checkout.', 'https://images.unsplash.com/photo-1544947950-fa07a98d237f?auto=format&fit=crop&w=900&q=80', TIMESTAMP '2026-01-01 10:00:00', TIMESTAMP '2026-01-01 10:00:00'),
    (2, 'Relatos de Papel Vol. 2', 'Julián Rojas', '9780300000002', 'Misterio', DATE '2011-02-02', 13.80, 3.7, 7, TRUE, 'Historia número 2 del catálogo académico de Relatos de Papel, usada para pruebas de búsqueda y checkout.', 'https://images.unsplash.com/photo-1512820790803-83ca734da794?auto=format&fit=crop&w=900&q=80', TIMESTAMP '2026-01-02 10:00:00', TIMESTAMP '2026-01-02 10:00:00'),
    (3, 'Relatos de Papel Vol. 3', 'María Serrano', '9780300000003', 'Historia', DATE '2012-03-03', 14.25, 3.8, 8, TRUE, 'Historia número 3 del catálogo académico de Relatos de Papel, usada para pruebas de búsqueda y checkout.', 'https://images.unsplash.com/photo-1524995997946-a1c2e315a42f?auto=format&fit=crop&w=900&q=80', TIMESTAMP '2026-01-03 10:00:00', TIMESTAMP '2026-01-03 10:00:00'),
    (4, 'Relatos de Papel Vol. 4', 'Camilo Vega', '9780300000004', 'Aventura', DATE '2013-04-04', 14.70, 3.9, 9, TRUE, 'Historia número 4 del catálogo académico de Relatos de Papel, usada para pruebas de búsqueda y checkout.', 'https://images.unsplash.com/photo-1495640388908-05fa85288e61?auto=format&fit=crop&w=900&q=80', TIMESTAMP '2026-01-04 10:00:00', TIMESTAMP '2026-01-04 10:00:00'),
    (5, 'Relatos de Papel Vol. 5', 'Paula Salcedo', '9780300000005', 'Romance', DATE '2014-05-05', 15.15, 4.0, 10, TRUE, 'Historia número 5 del catálogo académico de Relatos de Papel, usada para pruebas de búsqueda y checkout.', 'https://images.unsplash.com/photo-1544947950-fa07a98d237f?auto=format&fit=crop&w=900&q=80', TIMESTAMP '2026-01-05 10:00:00', TIMESTAMP '2026-01-05 10:00:00'),
    (6, 'Relatos de Papel Vol. 6', 'Irene Casas', '9780300000006', 'Tecnología', DATE '2015-06-06', 15.60, 4.1, 11, TRUE, 'Historia número 6 del catálogo académico de Relatos de Papel, usada para pruebas de búsqueda y checkout.', 'https://images.unsplash.com/photo-1512820790803-83ca734da794?auto=format&fit=crop&w=900&q=80', TIMESTAMP '2026-01-06 10:00:00', TIMESTAMP '2026-01-06 10:00:00'),
    (7, 'Relatos de Papel Vol. 7', 'Andrés Molina', '9780300000007', 'Narrativa', DATE '2016-07-07', 16.05, 4.2, 12, TRUE, 'Historia número 7 del catálogo académico de Relatos de Papel, usada para pruebas de búsqueda y checkout.', 'https://images.unsplash.com/photo-1524995997946-a1c2e315a42f?auto=format&fit=crop&w=900&q=80', TIMESTAMP '2026-01-07 10:00:00', TIMESTAMP '2026-01-07 10:00:00'),
    (8, 'Relatos de Papel Vol. 8', 'Nora Vidal', '9780300000008', 'Ciencia ficción', DATE '2017-08-08', 16.50, 4.3, 13, TRUE, 'Historia número 8 del catálogo académico de Relatos de Papel, usada para pruebas de búsqueda y checkout.', 'https://images.unsplash.com/photo-1495640388908-05fa85288e61?auto=format&fit=crop&w=900&q=80', TIMESTAMP '2026-01-08 10:00:00', TIMESTAMP '2026-01-08 10:00:00'),
    (9, 'Relatos de Papel Vol. 9', 'Lucía Martín', '9780300000009', 'Fantasía', DATE '2018-09-09', 16.95, 4.4, 14, TRUE, 'Historia número 9 del catálogo académico de Relatos de Papel, usada para pruebas de búsqueda y checkout.', 'https://images.unsplash.com/photo-1544947950-fa07a98d237f?auto=format&fit=crop&w=900&q=80', TIMESTAMP '2026-01-09 10:00:00', TIMESTAMP '2026-01-09 10:00:00'),
    (10, 'Relatos de Papel Vol. 10', 'Julián Rojas', '9780300000010', 'Misterio', DATE '2019-10-10', 17.40, 4.5, 15, TRUE, 'Historia número 10 del catálogo académico de Relatos de Papel, usada para pruebas de búsqueda y checkout.', 'https://images.unsplash.com/photo-1512820790803-83ca734da794?auto=format&fit=crop&w=900&q=80', TIMESTAMP '2026-01-10 10:00:00', TIMESTAMP '2026-01-10 10:00:00'),
    (11, 'Relatos de Papel Vol. 11', 'María Serrano', '9780300000011', 'Historia', DATE '2020-11-11', 17.85, 4.6, 16, TRUE, 'Historia número 11 del catálogo académico de Relatos de Papel, usada para pruebas de búsqueda y checkout.', 'https://images.unsplash.com/photo-1524995997946-a1c2e315a42f?auto=format&fit=crop&w=900&q=80', TIMESTAMP '2026-01-11 10:00:00', TIMESTAMP '2026-01-11 10:00:00'),
    (12, 'Relatos de Papel Vol. 12', 'Camilo Vega', '9780300000012', 'Aventura', DATE '2021-12-12', 18.30, 4.7, 17, TRUE, 'Historia número 12 del catálogo académico de Relatos de Papel, usada para pruebas de búsqueda y checkout.', 'https://images.unsplash.com/photo-1495640388908-05fa85288e61?auto=format&fit=crop&w=900&q=80', TIMESTAMP '2026-01-12 10:00:00', TIMESTAMP '2026-01-12 10:00:00'),
    (13, 'Relatos de Papel Vol. 13', 'Paula Salcedo', '9780300000013', 'Romance', DATE '2022-01-13', 18.75, 4.8, 18, TRUE, 'Historia número 13 del catálogo académico de Relatos de Papel, usada para pruebas de búsqueda y checkout.', 'https://images.unsplash.com/photo-1544947950-fa07a98d237f?auto=format&fit=crop&w=900&q=80', TIMESTAMP '2026-01-13 10:00:00', TIMESTAMP '2026-01-13 10:00:00'),
    (14, 'Relatos de Papel Vol. 14', 'Irene Casas', '9780300000014', 'Tecnología', DATE '2023-02-14', 19.20, 4.9, 19, FALSE, 'Historia número 14 del catálogo académico de Relatos de Papel, usada para pruebas de búsqueda y checkout.', 'https://images.unsplash.com/photo-1512820790803-83ca734da794?auto=format&fit=crop&w=900&q=80', TIMESTAMP '2026-01-14 10:00:00', TIMESTAMP '2026-01-14 10:00:00'),
    (15, 'Relatos de Papel Vol. 15', 'Andrés Molina', '9780300000015', 'Narrativa', DATE '2024-03-15', 19.65, 5.0, 20, TRUE, 'Historia número 15 del catálogo académico de Relatos de Papel, usada para pruebas de búsqueda y checkout.', 'https://images.unsplash.com/photo-1524995997946-a1c2e315a42f?auto=format&fit=crop&w=900&q=80', TIMESTAMP '2026-01-15 10:00:00', TIMESTAMP '2026-01-15 10:00:00');
