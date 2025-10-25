-- H2测试数据库表结构

-- 学信网学籍注册记录表
CREATE TABLE IF NOT EXISTS integration_student_registration_record (
    id BIGINT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    chsi_student_id VARCHAR(100),
    id_card VARCHAR(18),
    student_name VARCHAR(50),
    registration_status VARCHAR(20),
    registration_time TIMESTAMP,
    sync_time TIMESTAMP,
    error_message TEXT,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_student_reg_student ON integration_student_registration_record(student_id);
CREATE INDEX IF NOT EXISTS idx_student_reg_chsi ON integration_student_registration_record(chsi_student_id);
CREATE INDEX IF NOT EXISTS idx_student_reg_idcard ON integration_student_registration_record(id_card);
