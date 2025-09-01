-- Add discount fields to orders and order_items tables
-- This migration adds discount tracking to store promotion information

-- Add discount fields to orders table
ALTER TABLE orders
ADD COLUMN original_total_amount DECIMAL(10,2) DEFAULT NULL COMMENT 'Original total before discounts',
ADD COLUMN total_discount_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT 'Total discount applied to the order',
ADD COLUMN applied_promotion_ids TEXT DEFAULT NULL COMMENT 'JSON array of promotion IDs that were applied';

-- Add discount fields to order_items table
ALTER TABLE order_items
ADD COLUMN original_price DECIMAL(10,2) DEFAULT NULL COMMENT 'Original book price before discount',
ADD COLUMN discount_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT 'Discount amount applied to this item',
ADD COLUMN applied_promotion_id BIGINT DEFAULT NULL COMMENT 'Promotion ID that was applied to this item',
ADD COLUMN discount_percentage DECIMAL(5,2) DEFAULT 0.00 COMMENT 'Discount percentage applied';

-- Add foreign key constraint for applied_promotion_id
ALTER TABLE order_items
ADD CONSTRAINT fk_order_items_promotion
FOREIGN KEY (applied_promotion_id) REFERENCES promotions(id) ON DELETE SET NULL;

-- Add indexes for better performance
CREATE INDEX idx_orders_discount_amount ON orders(total_discount_amount);
CREATE INDEX idx_order_items_discount_amount ON order_items(discount_amount);
CREATE INDEX idx_order_items_promotion_id ON order_items(applied_promotion_id);

-- Update existing orders to set original_total_amount = total_amount (no discount applied)
UPDATE orders SET original_total_amount = total_amount WHERE original_total_amount IS NULL;

-- Update existing order_items to set original_price = price (no discount applied)
UPDATE order_items SET original_price = price WHERE original_price IS NULL;
