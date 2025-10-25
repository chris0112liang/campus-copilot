-- ===================================
-- 智慧校园一卡通模块 H2 测试数据库结构
-- ===================================

DROP TABLE IF EXISTS card_access_record;
DROP TABLE IF EXISTS card_transaction;
DROP TABLE IF EXISTS card_recharge;
DROP TABLE IF EXISTS card_merchant;
DROP TABLE IF EXISTS campus_card;
DROP TABLE IF EXISTS outbox_event;

CREATE TABLE outbox_event (
    id BIGINT PRIMARY KEY,
    aggregate_type VARCHAR(100) NOT NULL,
    aggregate_id VARCHAR(100) NOT NULL,
    event_type VARCHAR(100) NOT NULL,
    payload CLOB NOT NULL,
    status VARCHAR(20) NOT NULL,
    retry_count INT DEFAULT 0,
    max_retry INT DEFAULT 5,
    next_retry_at TIMESTAMP,
    trace_id VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_outbox_status_h2 ON outbox_event(status, next_retry_at);

CREATE TABLE campus_card (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    card_number VARCHAR(32) NOT NULL UNIQUE,
    holder_name VARCHAR(64),
    holder_type VARCHAR(16),
    holder_code VARCHAR(32),
    id_card VARCHAR(64),
    phone VARCHAR(32),
    status VARCHAR(16) DEFAULT 'NORMAL',
    balance DECIMAL(18,2) DEFAULT 0,
    last_use_time TIMESTAMP,
    deposit DECIMAL(18,2) DEFAULT 0,
    physical_number VARCHAR(64),
    password VARCHAR(64),
    daily_limit DECIMAL(18,2) DEFAULT 100,
    single_limit DECIMAL(18,2) DEFAULT 50,
    issue_date TIMESTAMP,
    valid_from TIMESTAMP,
    valid_until TIMESTAMP,
    last_used_time TIMESTAMP,
    version INT DEFAULT 0,
    remark VARCHAR(255),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
);

CREATE INDEX idx_campus_card_user ON campus_card(user_id);
CREATE INDEX idx_campus_card_status ON campus_card(status, deleted);

CREATE TABLE card_transaction (
    id BIGINT PRIMARY KEY,
    transaction_no VARCHAR(64) NOT NULL UNIQUE,
    card_id BIGINT,
    card_number VARCHAR(32),
    user_id BIGINT,
    transaction_type VARCHAR(16),
    amount DECIMAL(18,2),
    balance_before DECIMAL(18,2),
    balance_after DECIMAL(18,2),
    status VARCHAR(16),
    transaction_status VARCHAR(16),
    business_type VARCHAR(32),
    terminal_no VARCHAR(32),
    pos_no VARCHAR(32),
    channel VARCHAR(32),
    merchant_id BIGINT,
    merchant_name VARCHAR(128),
    terminal_id VARCHAR(64),
    terminal_location VARCHAR(128),
    operator_id BIGINT,
    operator_name VARCHAR(64),
    payment_method VARCHAR(32),
    third_party_no VARCHAR(128),
    transaction_time TIMESTAMP,
    reconciliation_status INT,
    reconciliation_time TIMESTAMP,
    remark VARCHAR(255),
    extra_info VARCHAR(512),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
);

CREATE INDEX idx_card_tx_card_id ON card_transaction(card_id);
CREATE INDEX idx_card_tx_time ON card_transaction(transaction_time);

CREATE TABLE card_recharge (
    id BIGINT PRIMARY KEY,
    recharge_no VARCHAR(64) NOT NULL UNIQUE,
    card_id BIGINT,
    card_number VARCHAR(32),
    amount DECIMAL(18,2),
    bonus_amount DECIMAL(18,2),
    actual_amount DECIMAL(18,2),
    recharge_method VARCHAR(32),
    status VARCHAR(16),
    channel VARCHAR(32),
    third_party_no VARCHAR(128),
    third_party_status VARCHAR(32),
    operator_id BIGINT,
    operator_name VARCHAR(64),
    recharge_time TIMESTAMP,
    payment_time TIMESTAMP,
    arrival_time TIMESTAMP,
    balance_before DECIMAL(18,2),
    balance_after DECIMAL(18,2),
    terminal_id VARCHAR(64),
    terminal_location VARCHAR(128),
    refund_amount DECIMAL(18,2),
    refund_time TIMESTAMP,
    refund_reason VARCHAR(255),
    remark VARCHAR(255),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
);

CREATE INDEX idx_card_recharge_card_id ON card_recharge(card_id);
CREATE INDEX idx_card_recharge_time ON card_recharge(recharge_time);

CREATE TABLE card_access_record (
    id BIGINT PRIMARY KEY,
    card_id BIGINT,
    card_no VARCHAR(32),
    user_id BIGINT,
    user_name VARCHAR(64),
    access_point_id BIGINT,
    access_point_name VARCHAR(128),
    access_type VARCHAR(32),
    direction VARCHAR(16),
    access_result VARCHAR(16),
    deny_reason VARCHAR(128),
    device_no VARCHAR(32),
    access_time TIMESTAMP,
    temperature DECIMAL(5,2),
    photo_url VARCHAR(512),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
);

CREATE INDEX idx_access_record_card ON card_access_record(card_id, access_time);

CREATE TABLE card_merchant (
    id BIGINT PRIMARY KEY,
    merchant_code VARCHAR(32) NOT NULL UNIQUE,
    merchant_name VARCHAR(128) NOT NULL,
    merchant_type VARCHAR(32),
    status VARCHAR(16),
    contact_person VARCHAR(64),
    contact_phone VARCHAR(32),
    address VARCHAR(255),
    building VARCHAR(64),
    floor VARCHAR(32),
    business_hours VARCHAR(64),
    settlement_account VARCHAR(128),
    settlement_cycle VARCHAR(32),
    commission_rate DECIMAL(8,4),
    max_amount_per_transaction DECIMAL(18,2),
    max_amount_per_day DECIMAL(18,2),
    remark VARCHAR(255),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
);

CREATE INDEX idx_card_merchant_status ON card_merchant(status);
CREATE INDEX idx_card_merchant_type ON card_merchant(merchant_type);
