-- Add discount_applied column to books table
-- This migration adds a boolean flag to track whether a discount has been applied to a book

-- Add discount_applied column to books table
ALTER TABLE books
ADD COLUMN discount_applied BOOLEAN DEFAULT FALSE COMMENT 'Flag indicating if a discount has been applied to this book';

-- Add index for better performance
CREATE INDEX idx_books_discount_applied ON books(discount_applied);

-- Update existing books to set discount_applied based on current discount_percent values
UPDATE books
SET discount_applied = CASE
    WHEN discount_percent IS NOT NULL AND discount_percent > 0 THEN TRUE
    ELSE FALSE
END;

-- Create a trigger to automatically update discount_applied when discount_percent changes
DELIMITER //
CREATE TRIGGER update_discount_applied_trigger
BEFORE UPDATE ON books
FOR EACH ROW
BEGIN
    IF NEW.discount_percent IS NOT NULL THEN
        SET NEW.discount_applied = CASE
            WHEN NEW.discount_percent > 0 THEN TRUE
            ELSE FALSE
        END;
    END IF;
END//
DELIMITER ;

-- Create a trigger to automatically update discount_applied when inserting new books
DELIMITER //
CREATE TRIGGER insert_discount_applied_trigger
BEFORE INSERT ON books
FOR EACH ROW
BEGIN
    IF NEW.discount_percent IS NOT NULL THEN
        SET NEW.discount_applied = CASE
            WHEN NEW.discount_percent > 0 THEN TRUE
            ELSE FALSE
        END;
    ELSE
        SET NEW.discount_applied = FALSE;
    END IF;
END//
DELIMITER ;

-- Verify the changes
SELECT 'Books table structure after adding discount_applied column:' as info;
DESCRIBE books;

-- Show sample data with discount_applied column
SELECT 'Sample books with discount_applied information:' as info;
SELECT
    id,
    title,
    price,
    discount_percent,
    discounted_price,
    discount_applied,
    promotion_id
FROM books
LIMIT 10;
