-- Create user table for unified login management
-- This table stores login credentials for both customers and admins

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    user_type ENUM('customer', 'admin', 'super_admin', 'manager', 'inventory_staff', 'sales_staff', 'support_staff', 'marketing_staff') NOT NULL DEFAULT 'customer',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    last_login TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_user_type (user_type),
    INDEX idx_is_active (is_active)
);

-- Add user_id column to customers table to link with users table
ALTER TABLE customers ADD COLUMN user_id BIGINT NULL;
ALTER TABLE customers ADD CONSTRAINT fk_customers_user_id FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;

-- Add user_id column to admins table to link with users table
ALTER TABLE admins ADD COLUMN user_id BIGINT NULL;
ALTER TABLE admins ADD CONSTRAINT fk_admins_user_id FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;

-- Insert default admin user
INSERT IGNORE INTO users (username, email, password, user_type, is_active) VALUES
('admin', 'admin@librora.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'super_admin', TRUE),
('manager', 'manager@librora.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'manager', TRUE);

-- Update existing admins to link with users table
UPDATE admins a
JOIN users u ON a.username = u.username
SET a.user_id = u.id
WHERE a.user_id IS NULL;

-- Create indexes for the new foreign key columns
CREATE INDEX idx_customers_user_id ON customers(user_id);
CREATE INDEX idx_admins_user_id ON admins(user_id);
