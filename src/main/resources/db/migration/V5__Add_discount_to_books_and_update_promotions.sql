-- Add discount column to books table and update promotions table structure
-- This migration creates a more efficient discount system using foreign keys

-- Add discount column to books table
ALTER TABLE books
ADD COLUMN discount_percent DECIMAL(5,2) DEFAULT 0.00 COMMENT 'Discount percentage applied to this book',
ADD COLUMN promotion_id BIGINT DEFAULT NULL COMMENT 'Foreign key to promotions table',
ADD COLUMN discounted_price DECIMAL(10,2) DEFAULT NULL COMMENT 'Calculated discounted price';

-- Add foreign key constraint for promotion_id in books table
ALTER TABLE books
ADD CONSTRAINT fk_books_promotion
FOREIGN KEY (promotion_id) REFERENCES promotions(id) ON DELETE SET NULL;

-- Add indexes for better performance
CREATE INDEX idx_books_discount_percent ON books(discount_percent);
CREATE INDEX idx_books_promotion_id ON books(promotion_id);
CREATE INDEX idx_books_discounted_price ON books(discounted_price);

-- Update promotions table to use book_id as foreign key instead of target_books JSON
-- First, add the new column
ALTER TABLE promotions
ADD COLUMN book_id BIGINT DEFAULT NULL COMMENT 'Foreign key to books table (for single book promotions)';

-- Add foreign key constraint for book_id in promotions table
ALTER TABLE promotions
ADD CONSTRAINT fk_promotions_book
FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE;

-- Add index for better performance
CREATE INDEX idx_promotions_book_id ON promotions(book_id);

-- Create a function to calculate discounted price
DELIMITER //
CREATE FUNCTION calculate_discounted_price(original_price DECIMAL(10,2), discount_percent DECIMAL(5,2))
RETURNS DECIMAL(10,2)
READS SQL DATA
DETERMINISTIC
BEGIN
    IF discount_percent IS NULL OR discount_percent = 0 THEN
        RETURN original_price;
    END IF;

    RETURN ROUND(original_price * (1 - discount_percent / 100), 2);
END//
DELIMITER ;

-- Create a procedure to update book discounts
DELIMITER //
CREATE PROCEDURE update_book_discounts()
BEGIN
    DECLARE done INT DEFAULT FALSE;
    DECLARE book_id_var BIGINT;
    DECLARE promotion_id_var BIGINT;
    DECLARE discount_percent_var DECIMAL(5,2);
    DECLARE original_price_var DECIMAL(10,2);

    -- Cursor to get all books with active promotions
    DECLARE book_cursor CURSOR FOR
        SELECT b.id, p.id, p.discount_percent, b.price
        FROM books b
        JOIN promotions p ON b.promotion_id = p.id
        WHERE p.is_active = TRUE
        AND CURDATE() BETWEEN p.start_date AND p.end_date;

    DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = TRUE;

    OPEN book_cursor;

    read_loop: LOOP
        FETCH book_cursor INTO book_id_var, promotion_id_var, discount_percent_var, original_price_var;
        IF done THEN
            LEAVE read_loop;
        END IF;

        -- Update the book with discount information
        UPDATE books
        SET discount_percent = discount_percent_var,
            discounted_price = calculate_discounted_price(original_price_var, discount_percent_var)
        WHERE id = book_id_var;

    END LOOP;

    CLOSE book_cursor;
END//
DELIMITER ;

-- Create a trigger to automatically calculate discounted price when discount_percent changes
DELIMITER //
CREATE TRIGGER calculate_discounted_price_trigger
BEFORE UPDATE ON books
FOR EACH ROW
BEGIN
    IF NEW.discount_percent IS NOT NULL AND NEW.discount_percent != OLD.discount_percent THEN
        SET NEW.discounted_price = calculate_discounted_price(NEW.price, NEW.discount_percent);
    END IF;
END//
DELIMITER ;

-- Create a trigger to automatically calculate discounted price when price changes
DELIMITER //
CREATE TRIGGER calculate_discounted_price_on_price_change
BEFORE UPDATE ON books
FOR EACH ROW
BEGIN
    IF NEW.price != OLD.price AND NEW.discount_percent IS NOT NULL THEN
        SET NEW.discounted_price = calculate_discounted_price(NEW.price, NEW.discount_percent);
    END IF;
END//
DELIMITER ;

-- Update existing books to set discounted_price = price (no discount initially)
UPDATE books SET discounted_price = price WHERE discounted_price IS NULL;

-- Verify the changes
SELECT 'Books table structure:' as info;
DESCRIBE books;

SELECT 'Promotions table structure:' as info;
DESCRIBE promotions;

-- Show sample data
SELECT 'Sample books with discount information:' as info;
SELECT
    id,
    title,
    price,
    discount_percent,
    discounted_price,
    promotion_id
FROM books
LIMIT 5;
