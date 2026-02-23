CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL,
    address VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);

INSERT INTO users (name, email, phone, address) VALUES
('Carlos García', 'carlos@email.com', '987654321', 'Av. Principal 123, Lima'),
('María López', 'maria@email.com', '976543210', 'Jr. Las Flores 456, Arequipa'),
('Juan Pérez', 'juan@email.com', '965432109', 'Calle Real 789, Cusco');
