-- Add UNPAID to payment_status enum
ALTER TABLE orders MODIFY COLUMN payment_status ENUM('unpaid', 'pending', 'paid', 'refunded') DEFAULT 'unpaid';

-- Update existing orders with 'pending' status to 'unpaid' if they don't have associated payments
UPDATE orders
SET payment_status = 'unpaid'
WHERE payment_status = 'pending'
AND id NOT IN (
    SELECT DISTINCT order_id
    FROM payments
    WHERE order_id IS NOT NULL
);
