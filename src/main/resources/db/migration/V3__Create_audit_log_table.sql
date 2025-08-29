-- Create audit_log table to track all user actions
CREATE TABLE IF NOT EXISTS audit_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_type ENUM('admin', 'customer') NOT NULL,
    user_id BIGINT NOT NULL,
    user_name VARCHAR(100) NOT NULL,
    action_type ENUM('CREATE', 'UPDATE', 'DELETE', 'VIEW', 'LOGIN', 'LOGOUT') NOT NULL,
    entity_type VARCHAR(50) NOT NULL, -- 'admin', 'customer', 'book', 'order', 'promotion', 'support_ticket', etc.
    entity_id BIGINT, -- ID of the affected entity (null for actions like LOGIN)
    entity_name VARCHAR(200), -- Name/title of the affected entity for easier identification
    old_values JSON, -- Previous values (for UPDATE actions)
    new_values JSON, -- New values (for CREATE/UPDATE actions)
    description TEXT, -- Human-readable description of the action
    ip_address VARCHAR(45), -- IPv4 or IPv6 address
    user_agent TEXT, -- Browser/client information
    session_id VARCHAR(100), -- Session identifier
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    INDEX idx_user_type_id (user_type, user_id),
    INDEX idx_action_type (action_type),
    INDEX idx_entity_type_id (entity_type, entity_id),
    INDEX idx_created_at (created_at),
    INDEX idx_user_name (user_name)
);

-- Add comments to document the table purpose
ALTER TABLE audit_log COMMENT = 'Audit trail for tracking all user actions and changes in the system';
