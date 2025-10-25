-- 领导信箱表
CREATE TABLE IF NOT EXISTS leader_mailbox (
    id BIGINT PRIMARY KEY,
    query_code VARCHAR(50) UNIQUE NOT NULL,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    category VARCHAR(50),
    submitter_name VARCHAR(100),
    submitter_contact VARCHAR(100),
    is_anonymous BOOLEAN DEFAULT FALSE,
    status VARCHAR(20) DEFAULT '待处理',
    assigned_dept_id BIGINT,
    assigned_user_id BIGINT,
    reply_content TEXT,
    reply_at TIMESTAMP,
    satisfaction_score INT,
    ip_address VARCHAR(50),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 投诉建议表
CREATE TABLE IF NOT EXISTS complaint (
    id BIGINT PRIMARY KEY,
    query_code VARCHAR(50) UNIQUE NOT NULL,
    type VARCHAR(20) NOT NULL,
    category VARCHAR(50) NOT NULL,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    submitter_name VARCHAR(100),
    submitter_contact VARCHAR(100),
    is_anonymous BOOLEAN DEFAULT FALSE,
    status VARCHAR(20) DEFAULT '待处理',
    assigned_dept_id BIGINT,
    assigned_user_id BIGINT,
    handle_result TEXT,
    ip_address VARCHAR(50),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 纪检举报表
CREATE TABLE IF NOT EXISTS supervision_report (
    id BIGINT PRIMARY KEY,
    query_code VARCHAR(50) UNIQUE NOT NULL,
    content_encrypted TEXT NOT NULL,
    category VARCHAR(50) NOT NULL,
    evidence_urls TEXT,
    is_anonymous BOOLEAN DEFAULT TRUE,
    status VARCHAR(20) DEFAULT '待处理',
    assigned_supervisor_id BIGINT,
    ip_address_encrypted VARCHAR(200),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 工单流转日志表
CREATE TABLE IF NOT EXISTS feedback_workflow_log (
    id BIGINT PRIMARY KEY,
    feedback_type VARCHAR(20) NOT NULL,
    feedback_id BIGINT NOT NULL,
    action VARCHAR(50) NOT NULL,
    operator_id BIGINT,
    operator_name VARCHAR(100),
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_leader_mailbox_query_code ON leader_mailbox(query_code);
CREATE INDEX IF NOT EXISTS idx_leader_mailbox_status ON leader_mailbox(status);
CREATE INDEX IF NOT EXISTS idx_complaint_query_code ON complaint(query_code);
CREATE INDEX IF NOT EXISTS idx_complaint_status ON complaint(status);
CREATE INDEX IF NOT EXISTS idx_supervision_query_code ON supervision_report(query_code);
CREATE INDEX IF NOT EXISTS idx_workflow_feedback ON feedback_workflow_log(feedback_type, feedback_id);

-- 清空表数据（测试隔离，确保每个测试都有干净的数据）
TRUNCATE TABLE leader_mailbox;
TRUNCATE TABLE complaint;
TRUNCATE TABLE supervision_report;
TRUNCATE TABLE feedback_workflow_log;
