-- Create payments table for manual payment reference submission
CREATE TABLE IF NOT EXISTS payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    customer_id BIGINT NOT NULL,
    customer_name VARCHAR(100),
    amount DECIMAL(10,2) NOT NULL,
    payment_reference VARCHAR(100) NOT NULL,
    payment_date TIMESTAMP,
    payment_time VARCHAR(20),
    status ENUM('pending', 'approved', 'rejected') DEFAULT 'pending',
    admin_notes TEXT,
    approved_by BIGINT,
    approved_by_name VARCHAR(100),
    approved_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_order_id (order_id),
    INDEX idx_customer_id (customer_id),
    INDEX idx_status (status),
    INDEX idx_payment_date (payment_date),
    INDEX idx_created_at (created_at),
    INDEX idx_payment_reference (payment_reference)
);

-- Insert sample payment data for testing
INSERT IGNORE INTO payments (order_id, customer_id, customer_name, amount, payment_reference, payment_date, payment_time, status, admin_notes, approved_by, approved_by_name, approved_at, created_at, updated_at) VALUES
(1, 1, 'John Doe', 2500.00, 'REF123456789', '2024-01-15 10:30:00', '10:30', 'approved', 'Payment verified successfully', 1, 'Admin User', '2024-01-15 11:00:00', '2024-01-15 10:30:00', '2024-01-15 11:00:00'),
(2, 2, 'Jane Smith', 1800.00, 'TXN987654321', '2024-01-14 14:45:00', '14:45', 'pending', NULL, NULL, NULL, NULL, '2024-01-14 14:45:00', '2024-01-14 14:45:00'),
(3, 3, 'Bob Johnson', 3200.00, 'PAY456789123', '2024-01-13 09:15:00', '09:15', 'rejected', 'Payment reference could not be verified', 1, 'Admin User', '2024-01-13 16:30:00', '2024-01-13 09:15:00', '2024-01-13 16:30:00'),
(4, 4, 'Alice Brown', 1500.00, 'TRF789123456', '2024-01-16 16:20:00', '16:20', 'pending', NULL, NULL, NULL, NULL, '2024-01-16 16:20:00', '2024-01-16 16:20:00'),
(5, 5, 'Charlie Wilson', 2200.00, 'PAY555666777', '2024-01-17 11:15:00', '11:15', 'pending', NULL, NULL, NULL, NULL, '2024-01-17 11:15:00', '2024-01-17 11:15:00'),
(6, 6, 'Diana Prince', 1800.00, 'PAY777888999', '2024-01-18 09:30:00', '09:30', 'approved', 'Payment verified and approved', 1, 'Admin User', '2024-01-18 10:00:00', '2024-01-18 09:30:00', '2024-01-18 10:00:00'),
(7, 7, 'Bruce Wayne', 3200.00, 'PAY111222333', '2024-01-19 14:20:00', '14:20', 'pending', NULL, NULL, NULL, NULL, '2024-01-19 14:20:00', '2024-01-19 14:20:00'),
(8, 8, 'Clark Kent', 2100.00, 'PAY444555666', '2024-01-20 16:45:00', '16:45', 'pending', NULL, NULL, NULL, NULL, '2024-01-20 16:45:00', '2024-01-20 16:45:00'),
(9, 9, 'Peter Parker', 1900.00, 'PAY999888777', '2024-01-21 08:15:00', '08:15', 'approved', 'Payment confirmed', 1, 'Admin User', '2024-01-21 09:00:00', '2024-01-21 08:15:00', '2024-01-21 09:00:00'),
(10, 10, 'Tony Stark', 4500.00, 'PAY123987456', '2024-01-22 12:30:00', '12:30', 'pending', NULL, NULL, NULL, NULL, '2024-01-22 12:30:00', '2024-01-22 12:30:00');
