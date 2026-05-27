-- V3: Add created_at for order timeout and reversed_at for commission reversal
ALTER TABLE group_order ADD COLUMN created_at DATETIME NULL;
UPDATE group_order SET created_at = NOW() WHERE created_at IS NULL;
ALTER TABLE group_order MODIFY COLUMN created_at DATETIME NOT NULL;

ALTER TABLE commission_record ADD COLUMN reversed_at DATETIME NULL;
