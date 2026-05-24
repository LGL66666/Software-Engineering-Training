ALTER TABLE app_user ADD COLUMN openid VARCHAR(64) NULL;
CREATE UNIQUE INDEX uk_app_user_openid ON app_user(openid);

ALTER TABLE product ADD COLUMN description VARCHAR(500) NULL;
ALTER TABLE product ADD COLUMN image_url VARCHAR(500) NULL;
ALTER TABLE product ADD COLUMN status VARCHAR(32) NOT NULL DEFAULT 'ON_SHELF';

ALTER TABLE group_activity ADD COLUMN description VARCHAR(500) NULL;
ALTER TABLE group_activity ADD COLUMN limit_per_user INT NULL;
ALTER TABLE group_activity ADD COLUMN min_group_size INT NULL;

CREATE TABLE IF NOT EXISTS payment_record (
  id BIGINT NOT NULL AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  amount DECIMAL(10, 2) NOT NULL,
  payment_type VARCHAR(32) NOT NULL,
  channel VARCHAR(32) NOT NULL,
  status VARCHAR(32) NOT NULL,
  paid_at DATETIME NULL,
  PRIMARY KEY (id),
  KEY idx_payment_record_order_id (order_id),
  KEY idx_payment_record_user_id (user_id),
  KEY idx_payment_record_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS refund_record (
  id BIGINT NOT NULL AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  amount DECIMAL(10, 2) NOT NULL,
  status VARCHAR(32) NOT NULL,
  reason VARCHAR(500) NULL,
  requested_at DATETIME NULL,
  approved_at DATETIME NULL,
  PRIMARY KEY (id),
  KEY idx_refund_record_order_id (order_id),
  KEY idx_refund_record_user_id (user_id),
  KEY idx_refund_record_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
