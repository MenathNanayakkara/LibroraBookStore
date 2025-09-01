-- Add foreign key constraint to audit_log table
-- This ensures referential integrity between audit_log and users tables

-- First, check if the constraint already exists and drop it if it does
SET @constraint_exists = (
    SELECT COUNT(*)
    FROM information_schema.KEY_COLUMN_USAGE
    WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'audit_log'
    AND CONSTRAINT_NAME = 'fk_audit_log_user_id'
);

-- Drop the constraint if it exists
SET @sql = IF(@constraint_exists > 0,
    'ALTER TABLE audit_log DROP FOREIGN KEY fk_audit_log_user_id',
    'SELECT "Constraint does not exist" as message'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Ensure the default admin user exists in the users table
INSERT IGNORE INTO users (id, username, email, password, user_type, is_active) VALUES
(1, 'admin', 'admin@librora.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'super_admin', TRUE);

-- Update any existing audit_log entries with invalid user_id to use the default admin user
UPDATE audit_log
SET user_id = 1, user_name = 'admin'
WHERE user_id NOT IN (SELECT id FROM users) OR user_id IS NULL;

-- Add the foreign key constraint
ALTER TABLE audit_log
ADD CONSTRAINT fk_audit_log_user_id
FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;
