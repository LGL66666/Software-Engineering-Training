DROP TABLE IF EXISTS payment_record;
DROP TABLE IF EXISTS refund_record;
DROP TABLE IF EXISTS commission_record;
DROP TABLE IF EXISTS commission_rule;
DROP TABLE IF EXISTS group_order;
DROP TABLE IF EXISTS group_activity;
DROP TABLE IF EXISTS app_user;
DROP TABLE IF EXISTS product;

CREATE TABLE product (
  id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  price DECIMAL(10, 2) NOT NULL,
  stock INT NOT NULL DEFAULT 0,
  description VARCHAR(500) NULL,
  image_url VARCHAR(500) NULL,
  status VARCHAR(32) NOT NULL DEFAULT 'ON_SHELF',
  PRIMARY KEY (id)
);

CREATE TABLE app_user (
  id BIGINT NOT NULL AUTO_INCREMENT,
  username VARCHAR(64) NOT NULL,
  password_hash VARCHAR(128) NOT NULL,
  salt VARCHAR(64) NOT NULL,
  role VARCHAR(32) NOT NULL,
  openid VARCHAR(64) NULL,
  PRIMARY KEY (id),
  CONSTRAINT uk_app_user_username UNIQUE (username),
  CONSTRAINT uk_app_user_openid UNIQUE (openid)
);

CREATE INDEX idx_app_user_role ON app_user(role);

INSERT INTO app_user (id, username, password_hash, salt, role) VALUES
  (1, 'admin', '91338f101064650107a448681e2d0b9cb1a344d70c306ace148e869fd69b779e', 'admin-salt', 'ADMIN'),
  (10, 'leader', '6e923357ea1c5c258300237cbc45bcacce766cc11f152f9e608a4a5943365810', 'leader-salt', 'LEADER'),
  (100, 'user', 'afb0ce4cf0ea0e5e1e1c0e7ea41e643446968061c851ec8c032cee81a895479e', 'user-salt', 'USER'),
  (101, 'other', 'f8c8acf0b88ed62bcc4ea37e2ceb3e69c309292ea5a42bb54280506c8512eddc', 'other-salt', 'USER');

CREATE TABLE group_activity (
  id BIGINT NOT NULL AUTO_INCREMENT,
  product_id BIGINT NOT NULL,
  title VARCHAR(120) NOT NULL,
  description VARCHAR(500) NULL,
  start_at DATETIME NULL,
  end_at DATETIME NULL,
  limit_per_user INT NULL,
  min_group_size INT NULL,
  status VARCHAR(32) NOT NULL,
  PRIMARY KEY (id)
);

CREATE INDEX idx_group_activity_product_id ON group_activity(product_id);
CREATE INDEX idx_group_activity_status ON group_activity(status);

CREATE TABLE group_order (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  leader_id BIGINT NOT NULL,
  activity_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  quantity INT NOT NULL,
  payment_type VARCHAR(32) NOT NULL,
  total_amount DECIMAL(10, 2) NOT NULL,
  deposit_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
  paid_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
  status VARCHAR(32) NOT NULL,
  verify_code VARCHAR(32) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT uk_group_order_verify_code UNIQUE (verify_code)
);

CREATE INDEX idx_group_order_user_id ON group_order(user_id);
CREATE INDEX idx_group_order_leader_id ON group_order(leader_id);
CREATE INDEX idx_group_order_activity_id ON group_order(activity_id);
CREATE INDEX idx_group_order_product_id ON group_order(product_id);
CREATE INDEX idx_group_order_status ON group_order(status);

CREATE TABLE commission_rule (
  product_id BIGINT NOT NULL,
  rate DECIMAL(6, 4) NOT NULL,
  PRIMARY KEY (product_id)
);

CREATE TABLE commission_record (
  id BIGINT NOT NULL AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  leader_id BIGINT NOT NULL,
  amount DECIMAL(10, 2) NOT NULL,
  status VARCHAR(32) NOT NULL,
  settled_at DATETIME NULL,
  reversed_at DATETIME NULL,
  PRIMARY KEY (id)
);

CREATE INDEX idx_commission_record_order_id ON commission_record(order_id);
CREATE INDEX idx_commission_record_leader_id ON commission_record(leader_id);
CREATE INDEX idx_commission_record_status ON commission_record(status);

CREATE TABLE payment_record (
  id BIGINT NOT NULL AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  amount DECIMAL(10, 2) NOT NULL,
  payment_type VARCHAR(32) NOT NULL,
  channel VARCHAR(32) NOT NULL,
  status VARCHAR(32) NOT NULL,
  paid_at DATETIME NULL,
  out_trade_no VARCHAR(64) NULL,
  transaction_id VARCHAR(64) NULL,
  notified_at DATETIME NULL,
  PRIMARY KEY (id)
);

CREATE UNIQUE INDEX uk_payment_record_out_trade_no ON payment_record(out_trade_no);
CREATE INDEX idx_payment_record_order_id ON payment_record(order_id);
CREATE INDEX idx_payment_record_user_id ON payment_record(user_id);
CREATE INDEX idx_payment_record_status ON payment_record(status);

CREATE TABLE refund_record (
  id BIGINT NOT NULL AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  amount DECIMAL(10, 2) NOT NULL,
  status VARCHAR(32) NOT NULL,
  reason VARCHAR(500) NULL,
  requested_at DATETIME NULL,
  approved_at DATETIME NULL,
  PRIMARY KEY (id)
);

CREATE INDEX idx_refund_record_order_id ON refund_record(order_id);
CREATE INDEX idx_refund_record_user_id ON refund_record(user_id);
CREATE INDEX idx_refund_record_status ON refund_record(status);
