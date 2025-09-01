-- Enhance promotions table with additional marketing metrics and campaign tracking fields
-- This migration adds comprehensive marketing analytics and campaign management features

-- Add new columns to promotions table for enhanced marketing tracking
ALTER TABLE promotions
ADD COLUMN campaign_type ENUM('discount', 'bogo', 'free_shipping', 'loyalty_points', 'seasonal', 'new_customer', 'retention') DEFAULT 'discount',
ADD COLUMN priority_level ENUM('low', 'medium', 'high', 'urgent') DEFAULT 'medium',
ADD COLUMN target_audience TEXT COMMENT 'JSON array of target customer segments',
ADD COLUMN budget_allocated DECIMAL(10,2) DEFAULT 0.00 COMMENT 'Marketing budget allocated for this campaign',
ADD COLUMN estimated_revenue DECIMAL(10,2) DEFAULT 0.00 COMMENT 'Estimated revenue from this campaign',
ADD COLUMN actual_revenue DECIMAL(10,2) DEFAULT 0.00 COMMENT 'Actual revenue generated',
ADD COLUMN impression_count BIGINT DEFAULT 0 COMMENT 'Number of times campaign was displayed',
ADD COLUMN unique_views BIGINT DEFAULT 0 COMMENT 'Number of unique users who viewed the campaign',
ADD COLUMN conversion_count BIGINT DEFAULT 0 COMMENT 'Number of actual conversions/purchases',
ADD COLUMN bounce_rate DOUBLE DEFAULT 0.0 COMMENT 'Percentage of users who left without action',
ADD COLUMN engagement_rate DOUBLE DEFAULT 0.0 COMMENT 'Percentage of users who interacted with campaign',
ADD COLUMN cost_per_click DECIMAL(8,4) DEFAULT 0.0000 COMMENT 'Cost per click if paid promotion',
ADD COLUMN cost_per_conversion DECIMAL(8,4) DEFAULT 0.0000 COMMENT 'Cost per conversion',
ADD COLUMN roi_percentage DOUBLE DEFAULT 0.0 COMMENT 'Return on investment percentage',
ADD COLUMN status ENUM('draft', 'scheduled', 'active', 'paused', 'completed', 'cancelled') DEFAULT 'draft',
ADD COLUMN last_modified_by VARCHAR(100) DEFAULT 'admin',
ADD COLUMN last_modified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
ADD COLUMN approval_status ENUM('pending', 'approved', 'rejected') DEFAULT 'pending',
ADD COLUMN approved_by VARCHAR(100) NULL,
ADD COLUMN approved_at TIMESTAMP NULL,
ADD COLUMN notes TEXT COMMENT 'Additional notes or comments about the campaign',
ADD COLUMN tags VARCHAR(500) COMMENT 'Comma-separated tags for categorization';

-- Add indexes for the new columns for better query performance
CREATE INDEX idx_promotions_campaign_type ON promotions(campaign_type);
CREATE INDEX idx_promotions_priority_level ON promotions(priority_level);
CREATE INDEX idx_promotions_status ON promotions(status);
CREATE INDEX idx_promotions_approval_status ON promotions(approval_status);
CREATE INDEX idx_promotions_last_modified_at ON promotions(last_modified_at);
CREATE INDEX idx_promotions_approved_at ON promotions(approved_at);
CREATE INDEX idx_promotions_created_by ON promotions(created_by);
CREATE INDEX idx_promotions_last_modified_by ON promotions(last_modified_by);

-- Update existing promotions with default values for new fields
UPDATE promotions SET
    campaign_type = 'discount',
    priority_level = 'medium',
    status = CASE
        WHEN is_active = TRUE THEN 'active'
        WHEN start_date > CURDATE() THEN 'scheduled'
        WHEN end_date < CURDATE() THEN 'completed'
        ELSE 'draft'
    END,
    last_modified_by = created_by,
    last_modified_at = created_at,
    approval_status = 'approved',
    approved_by = created_by,
    approved_at = created_at
WHERE campaign_type IS NULL;

-- Create a marketing_campaign_analytics table for detailed tracking
CREATE TABLE IF NOT EXISTS marketing_campaign_analytics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    promotion_id BIGINT NOT NULL,
    date DATE NOT NULL,
    impressions BIGINT DEFAULT 0,
    clicks BIGINT DEFAULT 0,
    unique_visitors BIGINT DEFAULT 0,
    conversions BIGINT DEFAULT 0,
    revenue DECIMAL(10,2) DEFAULT 0.00,
    cost DECIMAL(10,2) DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (promotion_id) REFERENCES promotions(id) ON DELETE CASCADE,
    UNIQUE KEY unique_promotion_date (promotion_id, date),
    INDEX idx_promotion_id (promotion_id),
    INDEX idx_date (date),
    INDEX idx_created_at (created_at)
);

-- Create a marketing_campaign_events table for tracking user interactions
CREATE TABLE IF NOT EXISTS marketing_campaign_events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    promotion_id BIGINT NOT NULL,
    user_id BIGINT NULL COMMENT 'Customer ID if logged in, NULL for anonymous',
    event_type ENUM('view', 'click', 'conversion', 'share', 'save') NOT NULL,
    event_data JSON NULL COMMENT 'Additional event data like source, device, etc.',
    ip_address VARCHAR(45) NULL,
    user_agent TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (promotion_id) REFERENCES promotions(id) ON DELETE CASCADE,
    INDEX idx_promotion_id (promotion_id),
    INDEX idx_user_id (user_id),
    INDEX idx_event_type (event_type),
    INDEX idx_created_at (created_at)
);

-- Create a marketing_campaign_targets table for targeting specific customer segments
CREATE TABLE IF NOT EXISTS marketing_campaign_targets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    promotion_id BIGINT NOT NULL,
    target_type ENUM('age_group', 'location', 'purchase_history', 'category_preference', 'loyalty_level') NOT NULL,
    target_value VARCHAR(500) NOT NULL COMMENT 'The actual target criteria value',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (promotion_id) REFERENCES promotions(id) ON DELETE CASCADE,
    INDEX idx_promotion_id (promotion_id),
    INDEX idx_target_type (target_type)
);

-- Insert some sample analytics data for existing promotions
INSERT INTO marketing_campaign_analytics (promotion_id, date, impressions, clicks, unique_visitors, conversions, revenue, cost)
SELECT
    p.id,
    CURDATE() - INTERVAL FLOOR(RAND() * 30) DAY,
    FLOOR(RAND() * 5000) + 1000,
    FLOOR(RAND() * 500) + 100,
    FLOOR(RAND() * 300) + 50,
    FLOOR(RAND() * 50) + 10,
    ROUND(RAND() * 5000, 2) + 1000,
    ROUND(RAND() * 500, 2) + 50
FROM promotions p
WHERE p.id IN (1, 2, 3);

-- Add comments to the enhanced promotions table
ALTER TABLE promotions COMMENT = 'Enhanced marketing promotions table with comprehensive campaign tracking and analytics';
