-- Add unique constraint to payment_reference column
-- This ensures that payment reference numbers are unique across the system

-- First, check if there are any duplicate payment references and clean them up
-- This is a safety measure in case there are existing duplicates

-- Create a temporary table to identify duplicates
CREATE TEMPORARY TABLE temp_duplicates AS
SELECT payment_reference, MIN(id) as keep_id, COUNT(*) as count
FROM payments
GROUP BY payment_reference
HAVING COUNT(*) > 1;

-- Delete duplicate payments, keeping only the first one (lowest ID)
DELETE p FROM payments p
INNER JOIN temp_duplicates td ON p.payment_reference = td.payment_reference
WHERE p.id > td.keep_id;

-- Drop the temporary table
DROP TEMPORARY TABLE temp_duplicates;

-- Add unique constraint to payment_reference column
ALTER TABLE payments
ADD CONSTRAINT uk_payment_reference UNIQUE (payment_reference);
