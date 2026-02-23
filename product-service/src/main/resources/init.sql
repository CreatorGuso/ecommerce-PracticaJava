CREATE TABLE IF NOT EXISTS products (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    description VARCHAR(500),
    price NUMERIC(10, 2) NOT NULL,
    stock INTEGER NOT NULL DEFAULT 0,
    category VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_price_positive CHECK (price > 0),
    CONSTRAINT chk_stock_positive CHECK (stock >= 0)
);

CREATE INDEX IF NOT EXISTS idx_products_category ON products(category);

INSERT INTO products (name, description, price, stock, category) VALUES
('Laptop Dell XPS 15', 'Laptop profesional 15 pulgadas, Intel i7, 16GB RAM', 1299.99, 10, 'Computadoras'),
('Monitor LG 27"', 'Monitor IPS 4K 27 pulgadas', 999.99, 15, 'Monitores'),
('Teclado Mecánico Logitech', 'Teclado mecánico RGB inalámbrico', 399.99, 30, 'Periféricos'),
('Mouse Razer DeathAdder', 'Mouse gaming 16000 DPI', 799.99, 25, 'Periféricos'),
('Auriculares Sony WH-1000XM5', 'Auriculares noise cancelling', 399.00, 20, 'Audio'),
('Webcam Logitech C920', 'Webcam Full HD 1080p', 199.99, 40, 'Periféricos'),
('SSD Samsung 1TB', 'SSD NVMe M.2 1TB', 149.99, 50, 'Almacenamiento'),
('RAM Corsair 32GB', 'Memoria DDR5 32GB 5600MHz', 249.99, 35, 'Componentes'),
('Placa de Video RTX 4070', 'NVIDIA GeForce RTX 4070 12GB', 699.99, 8, 'Componentes'),
('Router WiFi 6 ASUS', 'Router AX6000 WiFi 6 doble banda', 179.99, 22, 'Redes');
