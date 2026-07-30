INSERT INTO products (name, description) VALUES
    ('Zapatillas deportivas', 'Modelo 2025 edición limitada'),
    ('Camiseta técnica', 'Tela transpirable de alta performance'),
    ('Mochila urbana', 'Capacidad 25L con compartimento laptop');

INSERT INTO product_prices (product_id, value, init_date, end_date) VALUES
    (1, 99.99,  '2024-01-01', '2024-06-30'),
    (1, 119.99, '2024-07-01', '2024-12-31'),
    (1, 199.99, '2025-01-01', NULL),
    (2, 29.99,  '2024-01-01', '2024-12-31'),
    (2, 34.99,  '2025-01-01', NULL),
    (3, 59.99,  '2024-01-01', '2024-06-30'),
    (3, 69.99,  '2024-07-01', NULL);
