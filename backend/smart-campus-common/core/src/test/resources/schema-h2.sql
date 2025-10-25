-- H2测试数据库表结构（带sys_前缀，对齐生产环境）

-- 接口性能监控表
CREATE TABLE IF NOT EXISTS sys_api_performance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trace_id VARCHAR(64),
    api_uri VARCHAR(500),
    http_method VARCHAR(10),
    controller_method VARCHAR(200),
    execution_time INT,
    response_time INT,
    status_code INT,
    success BOOLEAN,
    error_message TEXT,
    request_params TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 慢SQL日志表
CREATE TABLE IF NOT EXISTS sys_slow_sql_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trace_id VARCHAR(64),
    sql_text TEXT,
    execution_time INT,
    threshold INT,
    mapper_method VARCHAR(200),
    params TEXT,
    affected_rows INT,
    ip_address VARCHAR(50),
    user_id BIGINT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 审计日志表
CREATE TABLE IF NOT EXISTS sys_audit_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trace_id VARCHAR(64),
    user_id BIGINT,
    username VARCHAR(50),
    operation VARCHAR(100),
    business_type VARCHAR(50),
    method VARCHAR(200),
    request_params TEXT,
    response_result TEXT,
    ip_address VARCHAR(50),
    location VARCHAR(100),
    status INT,
    error_message TEXT,
    execution_time INT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 告警规则表
CREATE TABLE IF NOT EXISTS sys_alert_rule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    rule_name VARCHAR(100),
    rule_type VARCHAR(50),
    metric_name VARCHAR(100),
    threshold_value DECIMAL(10,2),
    comparison_operator VARCHAR(10),
    alert_level VARCHAR(20),
    enabled BOOLEAN DEFAULT TRUE,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 告警日志表
CREATE TABLE IF NOT EXISTS sys_alert_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    rule_id BIGINT,
    alert_title VARCHAR(200),
    alert_content TEXT,
    alert_level VARCHAR(20),
    alert_time TIMESTAMP,
    status VARCHAR(20),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 操作日志表（用于测试）
CREATE TABLE IF NOT EXISTS sys_operation_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trace_id VARCHAR(64),
    user_id BIGINT,
    username VARCHAR(50),
    operation VARCHAR(100),
    method VARCHAR(200),
    params TEXT,
    result TEXT,
    ip VARCHAR(50),
    location VARCHAR(100),
    status INT,
    error_msg TEXT,
    execution_time INT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_api_perf_trace ON sys_api_performance(trace_id);
CREATE INDEX IF NOT EXISTS idx_api_perf_uri ON sys_api_performance(api_uri);
CREATE INDEX IF NOT EXISTS idx_slow_sql_trace ON sys_slow_sql_log(trace_id);
CREATE INDEX IF NOT EXISTS idx_audit_trace ON sys_audit_log(trace_id);
CREATE INDEX IF NOT EXISTS idx_alert_rule_name ON sys_alert_rule(rule_name);
