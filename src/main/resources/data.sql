-- Sample data for testing
-- This will be executed by Spring Boot on startup

-- Insert sample users with all account types
INSERT IGNORE INTO users (username, email, password, user_type, is_active) VALUES
('admin', 'admin@librora.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'admin', TRUE),
('super_admin', 'superadmin@librora.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'super_admin', TRUE),
('manager', 'manager@librora.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'manager', TRUE),
('inventory_staff', 'inventory@librora.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'inventory_staff', TRUE),
('sales_staff', 'sales@librora.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'sales_staff', TRUE),
('support_staff', 'support@librora.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'support_staff', TRUE),
('marketing_staff', 'marketing@librora.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'marketing_staff', TRUE),
('customer1', 'customer1@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'customer', TRUE),
('customer2', 'customer2@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'customer', TRUE);

-- Insert sample books
INSERT IGNORE INTO books (title, author, isbn, price, stock, category, description, publisher, published_date) VALUES
('The Great Gatsby', 'F. Scott Fitzgerald', '978-0743273565', 15.99, 25, 'Fiction', 'A classic American novel', 'Scribner', '2004-09-30'),
('To Kill a Mockingbird', 'Harper Lee', '978-0061120084', 18.99, 30, 'Fiction', 'A gripping tale of justice', 'Harper Perennial', '2006-05-23'),
('1984', 'George Orwell', '978-0451524935', 16.99, 20, 'Science Fiction', 'A dystopian social science fiction', 'Signet Classic', '1950-06-08'),
('Pride and Prejudice', 'Jane Austen', '978-0141439518', 14.99, 15, 'Romance', 'A romantic novel of manners', 'Penguin Classics', '2003-04-29'),
('The Catcher in the Rye', 'J.D. Salinger', '978-0316769174', 17.99, 12, 'Fiction', 'A coming-of-age story', 'Little, Brown and Company', '1991-05-01');
