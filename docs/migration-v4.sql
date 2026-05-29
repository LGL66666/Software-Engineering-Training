-- V4: Add WeChat Pay callback fields to payment_record
ALTER TABLE payment_record ADD COLUMN out_trade_no VARCHAR(64) NULL;
ALTER TABLE payment_record ADD COLUMN transaction_id VARCHAR(64) NULL;
ALTER TABLE payment_record ADD COLUMN notified_at DATETIME NULL;
ALTER TABLE payment_record ADD UNIQUE INDEX uk_payment_record_out_trade_no (out_trade_no);
