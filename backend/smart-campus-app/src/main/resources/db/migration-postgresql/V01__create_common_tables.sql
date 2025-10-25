-- ===========================================
-- V01: 创建common模块基础表
-- 作者: BaSui (自动生成)
-- 日期: 2025-10-23
-- 说明: 包含BaseEntity通用字段、文件信息、事件溯源、监控日志等基础表
-- ===========================================

-- 1. 文件信息表
CREATE TABLE file_info (
    id BIGINT PRIMARY KEY,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_size BIGINT NOT NULL,
    file_type VARCHAR(50),
    storage_type VARCHAR(20) NOT NULL DEFAULT 'local',
    upload_user_id BIGINT,
    business_type VARCHAR(50),
    business_id BIGINT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE file_info IS '文件信息表';

-- 2. 事件溯源表（Outbox Pattern）
CREATE TABLE outbox_event (
    id BIGINT PRIMARY KEY,
    aggregate_id BIGINT NOT NULL,
    aggregate_type VARCHAR(100) NOT NULL,
    event_type VARCHAR(100) NOT NULL,
    event_data TEXT NOT NULL,
    event_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    retry_count INT DEFAULT 0,
    processed_time TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE outbox_event IS '事件溯源表（Outbox Pattern）';

-- 3. 告警日志表
CREATE TABLE sys_alert_log (
    id BIGINT PRIMARY KEY,
    alert_rule_id BIGINT,
    alert_level VARCHAR(20) NOT NULL,
    alert_type VARCHAR(50) NOT NULL,
    alert_title VARCHAR(200) NOT NULL,
    alert_content TEXT,
    alert_time TIMESTAMP NOT NULL,
    handled BOOLEAN DEFAULT FALSE,
    handler_id BIGINT,
    handle_time TIMESTAMP,
    handle_remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE sys_alert_log IS '告警日志表';

-- 4. 告警规则表
CREATE TABLE sys_alert_rule (
    id BIGINT PRIMARY KEY,
    rule_name VARCHAR(100) NOT NULL,
    rule_type VARCHAR(50) NOT NULL,
    metric_name VARCHAR(100),
    threshold_value DECIMAL(20,2),
    comparison_operator VARCHAR(10),
    alert_level VARCHAR(20) NOT NULL,
    enabled BOOLEAN DEFAULT TRUE,
    notification_channels VARCHAR(200),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE sys_alert_rule IS '告警规则表';

-- 5. API性能监控表
CREATE TABLE sys_api_performance (
    id BIGINT PRIMARY KEY,
    api_path VARCHAR(200) NOT NULL,
    http_method VARCHAR(10) NOT NULL,
    response_time BIGINT NOT NULL,
    status_code INT NOT NULL,
    request_ip VARCHAR(50),
    user_id BIGINT,
    error_message TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE sys_api_performance IS 'API性能监控表';

-- 6. 审计日志表
CREATE TABLE sys_audit_log (
    id BIGINT PRIMARY KEY,
    user_id BIGINT,
    username VARCHAR(50),
    operation_type VARCHAR(50) NOT NULL,
    resource_type VARCHAR(100),
    resource_id BIGINT,
    operation_desc VARCHAR(500),
    request_ip VARCHAR(50),
    request_method VARCHAR(10),
    request_url VARCHAR(500),
    request_params TEXT,
    response_result TEXT,
    operation_time TIMESTAMP NOT NULL,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE sys_audit_log IS '审计日志表';

-- 7. 操作日志表
CREATE TABLE sys_operation_log (
    id BIGINT PRIMARY KEY,
    user_id BIGINT,
    username VARCHAR(50),
    operation_module VARCHAR(50) NOT NULL,
    operation_type VARCHAR(50) NOT NULL,
    operation_desc VARCHAR(500),
    request_method VARCHAR(10),
    request_url VARCHAR(500),
    request_params TEXT,
    request_ip VARCHAR(50),
    location VARCHAR(200),
    browser VARCHAR(100),
    os VARCHAR(100),
    success BOOLEAN DEFAULT TRUE,
    error_message TEXT,
    execution_time BIGINT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE sys_operation_log IS '操作日志表';

-- 8. 慢SQL日志表
CREATE TABLE sys_slow_sql_log (
    id BIGINT PRIMARY KEY,
    sql_statement TEXT NOT NULL,
    execution_time BIGINT NOT NULL,
    database_name VARCHAR(100),
    table_name VARCHAR(100),
    operation_type VARCHAR(20),
    user_id BIGINT,
    request_ip VARCHAR(50),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT DEFAULT 0
);

COMMENT ON TABLE sys_slow_sql_log IS '慢SQL日志表';

-- 创建索引
CREATE INDEX idx_file_info_business ON file_info(business_type, business_id);
CREATE INDEX idx_outbox_status ON outbox_event(event_status, create_time);
CREATE INDEX idx_alert_log_time ON sys_alert_log(alert_time);
CREATE INDEX idx_api_perf_path ON sys_api_performance(api_path, create_time);
CREATE INDEX idx_audit_log_user ON sys_audit_log(user_id, operation_time);
CREATE INDEX idx_operation_log_user ON sys_operation_log(user_id, create_time);
CREATE INDEX idx_slow_sql_time ON sys_slow_sql_log(execution_time DESC);
