-- Migration script to add admin_reply column to support_tickets table
-- This allows admin to reply to customer support tickets
-- Date: 2025-10-14

-- Add admin_reply column to support_tickets table
ALTER TABLE support_tickets
ADD COLUMN admin_reply TEXT NULL AFTER updated_at;

-- Add comment to the column for documentation
ALTER TABLE support_tickets
MODIFY COLUMN admin_reply TEXT NULL COMMENT 'Admin reply message to customer ticket';

-- Create index on admin_reply for faster searching (if needed)
-- Uncomment if you want to search tickets by whether they have replies
-- CREATE INDEX idx_admin_reply ON support_tickets(admin_reply(255));

-- Verify the changes
SELECT COLUMN_NAME, DATA_TYPE, IS_NULLABLE, COLUMN_COMMENT
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'support_tickets'
  AND COLUMN_NAME = 'admin_reply';
