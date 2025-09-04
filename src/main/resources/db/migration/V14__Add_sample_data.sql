-- Demonstration data for local development and testing.
-- Kept separate from the initial schema migrations.

-- Insert some sample data for testing
INSERT INTO promotions (title, description, discount_percent, start_date, end_date, is_active, target_books, banner_image, click_count, conversion_rate, created_by) VALUES
('Summer Reading Sale', 'Get 20% off on all fiction books this summer', 20.00, '2024-06-01', '2024-08-31', TRUE, '["fiction", "novels"]', '/placeholder.svg', 1250, 12.5, 'admin'),
('Back to School Special', 'Educational books at 15% discount for students', 15.00, '2024-09-01', '2024-09-30', FALSE, '["education", "textbooks"]', '/placeholder.svg', 890, 8.3, 'admin'),
('Holiday Classics', '25% off on classic literature for the holidays', 25.00, '2024-12-01', '2024-12-25', FALSE, '["classics", "literature"]', '/placeholder.svg', 2100, 18.7, 'admin');

-- Insert sample data for testing

-- Insert sample books
INSERT IGNORE INTO books (title, author, isbn, price, stock, category, description, publisher, published_date) VALUES
('The Great Gatsby', 'F. Scott Fitzgerald', '9780743273565', 12.99, 50, 'Fiction', 'A classic American novel about the Jazz Age', 'Scribner', '1925-04-10'),
('To Kill a Mockingbird', 'Harper Lee', '9780061120084', 14.99, 30, 'Fiction', 'A gripping tale of racial injustice and childhood innocence', 'J.B. Lippincott & Co.', '1960-07-11'),
('1984', 'George Orwell', '9780452284234', 13.99, 40, 'Science Fiction', 'A dystopian social science fiction novel', 'Secker & Warburg', '1949-06-08'),
('Pride and Prejudice', 'Jane Austen', '9780141439518', 11.99, 25, 'Romance', 'A romantic novel of manners', 'T. Egerton, Whitehall', '1813-01-28'),
('The Catcher in the Rye', 'J.D. Salinger', '9780316769174', 12.99, 35, 'Fiction', 'A coming-of-age story', 'Little, Brown and Company', '1951-07-16'),
('Lord of the Flies', 'William Golding', '9780571056866', 13.99, 20, 'Fiction', 'A novel about British boys stranded on an uninhabited island', 'Faber and Faber', '1954-09-17'),
('The Hobbit', 'J.R.R. Tolkien', '9780547928227', 15.99, 45, 'Fantasy', 'A fantasy novel about a hobbit on an unexpected journey', 'George Allen & Unwin', '1937-09-21'),
('Harry Potter and the Philosopher\'s Stone', 'J.K. Rowling', '9780747532699', 16.99, 60, 'Fantasy', 'The first book in the Harry Potter series', 'Bloomsbury', '1997-06-26');

-- Insert sample customers
INSERT IGNORE INTO customers (name, email, password, address, phone) VALUES
('John Doe', 'john.doe@example.com', 'password123', '123 Main St, Anytown, USA', '+1234567890'),
('Jane Smith', 'jane.smith@example.com', 'password123', '456 Oak Ave, Somewhere, USA', '+1987654321'),
('Bob Johnson', 'bob.johnson@example.com', 'password123', '789 Pine Rd, Elsewhere, USA', '+1122334455'),
('Alice Brown', 'alice.brown@example.com', 'password123', '321 Elm St, Nowhere, USA', '+1567890123');

-- Insert sample admin
INSERT IGNORE INTO admins (username, password, role) VALUES
('admin', 'admin123', 'admin'),
('superadmin', 'super123', 'super_admin');

-- Insert sample orders
INSERT IGNORE INTO orders (customer_id, customer_name, total_amount, status, payment_status, delivery_address) VALUES
(1, 'John Doe', 25.98, 'delivered', 'paid', '123 Main St, Anytown, USA'),
(2, 'Jane Smith', 42.97, 'processing', 'paid', '456 Oak Ave, Somewhere, USA'),
(3, 'Bob Johnson', 15.99, 'ready', 'paid', '789 Pine Rd, Elsewhere, USA');

-- Insert sample order items
INSERT IGNORE INTO order_items (order_id, book_id, book_title, quantity, price) VALUES
(1, 1, 'The Great Gatsby', 1, 12.99),
(1, 2, 'To Kill a Mockingbird', 1, 14.99),
(2, 3, '1984', 1, 13.99),
(2, 4, 'Pride and Prejudice', 1, 11.99),
(2, 5, 'The Catcher in the Rye', 1, 12.99),
(3, 7, 'The Hobbit', 1, 15.99);

-- Insert sample support tickets
INSERT IGNORE INTO support_tickets (customer_id, customer_name, subject, message, status, priority) VALUES
(1, 'John Doe', 'Order delivery issue', 'My order was delivered to the wrong address', 'resolved', 'high'),
(2, 'Jane Smith', 'Book quality concern', 'The book I received has damaged pages', 'in-progress', 'medium'),
(3, 'Bob Johnson', 'General inquiry', 'When will my order be ready for pickup?', 'open', 'low');

-- Insert sample reviews
INSERT IGNORE INTO reviews (book_id, customer_id, customer_name, rating, comment) VALUES
(1, 1, 'John Doe', 5, 'Excellent classic novel with beautiful prose'),
(2, 2, 'Jane Smith', 4, 'Powerful story that stays with you'),
(3, 3, 'Bob Johnson', 5, 'Disturbing but brilliant dystopian masterpiece'),
(4, 1, 'John Doe', 4, 'Timeless romance with memorable characters');
