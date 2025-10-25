-- ==========================================
-- V05  Notice Card
-- 作者: BaSui (自动生成)
-- 日期: 2025-10-24
-- 说明: 共21张表
-- ==========================================

-- 一卡通实体类 (Card)
CREATE TABLE IF NOT EXISTS campus_card (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    card_number VARCHAR(255),
    user_id BIGINT,
    holder_name VARCHAR(255),
    holder_type VARCHAR(255),
    holder_code VARCHAR(255),
    id_card VARCHAR(255),
    phone VARCHAR(255),
    status VARCHAR(255),
    balance NUMERIC(19,2),
    last_use_time TIMESTAMP,
    deposit NUMERIC(19,2),
    physical_number VARCHAR(255),
    password VARCHAR(255),
    daily_limit NUMERIC(19,2),
    single_limit NUMERIC(19,2),
    issue_date TIMESTAMP,
    valid_from TIMESTAMP,
    valid_until TIMESTAMP,
    last_used_time TIMESTAMP,
    version INT,
    remark VARCHAR(255)
);

COMMENT ON TABLE campus_card IS '一卡通实体类';
COMMENT ON COLUMN campus_card.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN campus_card.create_time IS '创建时间';
COMMENT ON COLUMN campus_card.update_time IS '更新时间';
COMMENT ON COLUMN campus_card.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN campus_card.card_number IS '卡号（唯一，8位数字）';
COMMENT ON COLUMN campus_card.user_id IS '持卡人ID（关联用户表）';
COMMENT ON COLUMN campus_card.holder_name IS '持卡人姓名';
COMMENT ON COLUMN campus_card.holder_type IS '持卡人类型（STUDENT-学生，TEACHER-教职工，STAFF-职工，TEMP-临时）';
COMMENT ON COLUMN campus_card.holder_code IS '学号/工号';
COMMENT ON COLUMN campus_card.id_card IS '身份证号（加密存储）';
COMMENT ON COLUMN campus_card.phone IS '手机号（加密存储）';
COMMENT ON COLUMN campus_card.status IS '卡片状态（NORMAL-正常，LOST-挂失，FROZEN-冻结，CANCELLED-注销）';
COMMENT ON COLUMN campus_card.balance IS '余额（精确到分）';
COMMENT ON COLUMN campus_card.last_use_time IS '最后使用时间';
COMMENT ON COLUMN campus_card.deposit IS '押金金额';
COMMENT ON COLUMN campus_card.physical_number IS '物理卡号（IC卡物理ID）';
COMMENT ON COLUMN campus_card.password IS '密码（加密存储，用于消费时验证）';
COMMENT ON COLUMN campus_card.daily_limit IS '日消费限额';
COMMENT ON COLUMN campus_card.single_limit IS '单次消费限额';
COMMENT ON COLUMN campus_card.issue_date IS '发卡日期';
COMMENT ON COLUMN campus_card.valid_from IS '有效期开始日期';
COMMENT ON COLUMN campus_card.valid_until IS '有效期结束日期';
COMMENT ON COLUMN campus_card.last_used_time IS '最后使用时间';
COMMENT ON COLUMN campus_card.version IS '版本号（用于乐观锁）';
COMMENT ON COLUMN campus_card.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_campus_card_user_id ON campus_card(user_id);
CREATE INDEX IF NOT EXISTS idx_campus_card_holder_type ON campus_card(holder_type);
CREATE INDEX IF NOT EXISTS idx_campus_card_status ON campus_card(status);

-- 门禁点实体 (AccessPoint)
CREATE TABLE IF NOT EXISTS card_access_point (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    name VARCHAR(255),
    device_no VARCHAR(255),
    location VARCHAR(255),
    building_id BIGINT,
    floor INT,
    area_id BIGINT,
    type VARCHAR(255),
    status INT,
    ip_address VARCHAR(255),
    mac_address VARCHAR(255),
    open_mode VARCHAR(255),
    open_duration INT,
    time_control_enabled BOOLEAN,
    start_time VARCHAR(255),
    end_time VARCHAR(255),
    weekdays VARCHAR(255),
    face_recognition_enabled BOOLEAN,
    temperature_check_enabled BOOLEAN,
    temperature_threshold DOUBLE PRECISION,
    last_online_time TIMESTAMP,
    create_by BIGINT,
    update_by BIGINT,
    remark VARCHAR(255)
);

COMMENT ON TABLE card_access_point IS '门禁点实体';
COMMENT ON COLUMN card_access_point.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN card_access_point.create_time IS '创建时间';
COMMENT ON COLUMN card_access_point.update_time IS '更新时间';
COMMENT ON COLUMN card_access_point.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN card_access_point.name IS 'name';
COMMENT ON COLUMN card_access_point.device_no IS 'deviceNo';
COMMENT ON COLUMN card_access_point.location IS 'location';
COMMENT ON COLUMN card_access_point.building_id IS 'buildingId';
COMMENT ON COLUMN card_access_point.floor IS 'floor';
COMMENT ON COLUMN card_access_point.area_id IS 'areaId';
COMMENT ON COLUMN card_access_point.type IS 'type';
COMMENT ON COLUMN card_access_point.status IS 'status';
COMMENT ON COLUMN card_access_point.ip_address IS 'ipAddress';
COMMENT ON COLUMN card_access_point.mac_address IS 'macAddress';
COMMENT ON COLUMN card_access_point.open_mode IS 'openMode';
COMMENT ON COLUMN card_access_point.open_duration IS 'openDuration';
COMMENT ON COLUMN card_access_point.time_control_enabled IS 'timeControlEnabled';
COMMENT ON COLUMN card_access_point.start_time IS 'startTime';
COMMENT ON COLUMN card_access_point.end_time IS 'endTime';
COMMENT ON COLUMN card_access_point.weekdays IS 'weekdays';
COMMENT ON COLUMN card_access_point.face_recognition_enabled IS 'faceRecognitionEnabled';
COMMENT ON COLUMN card_access_point.temperature_check_enabled IS 'temperatureCheckEnabled';
COMMENT ON COLUMN card_access_point.temperature_threshold IS 'temperatureThreshold';
COMMENT ON COLUMN card_access_point.last_online_time IS 'lastOnlineTime';
COMMENT ON COLUMN card_access_point.create_by IS 'createBy';
COMMENT ON COLUMN card_access_point.update_by IS 'updateBy';
COMMENT ON COLUMN card_access_point.remark IS 'remark';

CREATE INDEX IF NOT EXISTS idx_card_access_point_type ON card_access_point(type);
CREATE INDEX IF NOT EXISTS idx_card_access_point_status ON card_access_point(status);

-- 门禁记录实体 (AccessRecord)
CREATE TABLE IF NOT EXISTS card_access_record (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    card_id BIGINT,
    card_no VARCHAR(255),
    user_id BIGINT,
    user_name VARCHAR(255),
    access_point_id BIGINT,
    access_point_name VARCHAR(255),
    access_type VARCHAR(255),
    direction VARCHAR(255),
    access_result VARCHAR(255),
    deny_reason VARCHAR(255),
    device_no VARCHAR(255),
    access_time TIMESTAMP,
    temperature DOUBLE PRECISION,
    photo_url VARCHAR(255),
    status INT,
    remark VARCHAR(255)
);

COMMENT ON TABLE card_access_record IS '门禁记录实体';
COMMENT ON COLUMN card_access_record.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN card_access_record.create_time IS '创建时间';
COMMENT ON COLUMN card_access_record.update_time IS '更新时间';
COMMENT ON COLUMN card_access_record.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN card_access_record.card_id IS '卡片ID';
COMMENT ON COLUMN card_access_record.card_no IS '卡号';
COMMENT ON COLUMN card_access_record.user_id IS '用户ID';
COMMENT ON COLUMN card_access_record.user_name IS '用户姓名';
COMMENT ON COLUMN card_access_record.access_point_id IS '门禁点ID';
COMMENT ON COLUMN card_access_record.access_point_name IS '门禁点名称';
COMMENT ON COLUMN card_access_record.access_type IS '门禁类型：DORMITORY宿舍，LIBRARY图书馆，LABORATORY实验室，BUILDING教学楼，OFFICE办公楼';
COMMENT ON COLUMN card_access_record.direction IS '进出方向：IN进入，OUT离开';
COMMENT ON COLUMN card_access_record.access_result IS '验证结果：SUCCESS成功，DENIED拒绝';
COMMENT ON COLUMN card_access_record.deny_reason IS '拒绝原因';
COMMENT ON COLUMN card_access_record.device_no IS '设备编号';
COMMENT ON COLUMN card_access_record.access_time IS '访问时间';
COMMENT ON COLUMN card_access_record.temperature IS '体温（如有）';
COMMENT ON COLUMN card_access_record.photo_url IS '照片URL';
COMMENT ON COLUMN card_access_record.status IS '状态：1-正常，2-异常，3-警报';
COMMENT ON COLUMN card_access_record.remark IS '备注信息';

CREATE INDEX IF NOT EXISTS idx_card_access_record_user_id ON card_access_record(user_id);
CREATE INDEX IF NOT EXISTS idx_card_access_record_access_type ON card_access_record(access_type);
CREATE INDEX IF NOT EXISTS idx_card_access_record_status ON card_access_record(status);

-- 异常告警实体类 (AnomalyAlert)
CREATE TABLE IF NOT EXISTS card_anomaly_alert (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    card_id BIGINT,
    card_number VARCHAR(255),
    user_id BIGINT,
    user_name VARCHAR(255),
    anomaly_type VARCHAR(255),
    anomaly_level VARCHAR(255),
    description VARCHAR(255),
    transaction_id BIGINT,
    transaction_no VARCHAR(255),
    amount NUMERIC(19,2),
    occur_time TIMESTAMP,
    detect_time TIMESTAMP,
    handle_status VARCHAR(255),
    handle_user_id BIGINT,
    handle_user_name VARCHAR(255),
    handle_time TIMESTAMP,
    handle_result VARCHAR(255),
    handle_remark VARCHAR(255),
    auto_handled BOOLEAN,
    rule_id BIGINT,
    rule_name VARCHAR(255)
);

COMMENT ON TABLE card_anomaly_alert IS '异常告警实体类';
COMMENT ON COLUMN card_anomaly_alert.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN card_anomaly_alert.create_time IS '创建时间';
COMMENT ON COLUMN card_anomaly_alert.update_time IS '更新时间';
COMMENT ON COLUMN card_anomaly_alert.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN card_anomaly_alert.card_id IS '卡片ID';
COMMENT ON COLUMN card_anomaly_alert.card_number IS '卡号';
COMMENT ON COLUMN card_anomaly_alert.user_id IS '用户ID';
COMMENT ON COLUMN card_anomaly_alert.user_name IS '用户姓名';
COMMENT ON COLUMN card_anomaly_alert.anomaly_type IS '异常类型：FREQUENT_TRANSACTION-频繁交易，LARGE_AMOUNT-大额消费， REMOTE_CONSUME-异地消费，MIDNIGHT_CONSUME-深夜消费， DUPLICATE_TRANSACTION-重复交易，BALANCE_ABNORMAL-余额异常';
COMMENT ON COLUMN card_anomaly_alert.anomaly_level IS '异常等级：LOW-低，MEDIUM-中，HIGH-高，CRITICAL-严重';
COMMENT ON COLUMN card_anomaly_alert.description IS '异常描述';
COMMENT ON COLUMN card_anomaly_alert.transaction_id IS '相关交易ID';
COMMENT ON COLUMN card_anomaly_alert.transaction_no IS '相关交易号';
COMMENT ON COLUMN card_anomaly_alert.amount IS '涉及金额';
COMMENT ON COLUMN card_anomaly_alert.occur_time IS '发生时间';
COMMENT ON COLUMN card_anomaly_alert.detect_time IS '发现时间';
COMMENT ON COLUMN card_anomaly_alert.handle_status IS '处理状态：PENDING-待处理，PROCESSING-处理中， RESOLVED-已解决，IGNORED-已忽略';
COMMENT ON COLUMN card_anomaly_alert.handle_user_id IS '处理人ID';
COMMENT ON COLUMN card_anomaly_alert.handle_user_name IS '处理人姓名';
COMMENT ON COLUMN card_anomaly_alert.handle_time IS '处理时间';
COMMENT ON COLUMN card_anomaly_alert.handle_result IS '处理结果';
COMMENT ON COLUMN card_anomaly_alert.handle_remark IS '处理备注';
COMMENT ON COLUMN card_anomaly_alert.auto_handled IS '是否自动处理';
COMMENT ON COLUMN card_anomaly_alert.rule_id IS '规则ID';
COMMENT ON COLUMN card_anomaly_alert.rule_name IS '规则名称';

CREATE INDEX IF NOT EXISTS idx_card_anomaly_alert_user_id ON card_anomaly_alert(user_id);
CREATE INDEX IF NOT EXISTS idx_card_anomaly_alert_anomaly_type ON card_anomaly_alert(anomaly_type);
CREATE INDEX IF NOT EXISTS idx_card_anomaly_alert_handle_status ON card_anomaly_alert(handle_status);
CREATE INDEX IF NOT EXISTS idx_card_anomaly_alert_handle_user_id ON card_anomaly_alert(handle_user_id);

-- 异常检测规则实体类 (AnomalyRule)
CREATE TABLE IF NOT EXISTS card_anomaly_rule (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    rule_code VARCHAR(255),
    rule_name VARCHAR(255),
    rule_type VARCHAR(255),
    description VARCHAR(255),
    trigger_condition VARCHAR(255),
    threshold_config VARCHAR(255),
    time_window INT,
    transaction_count_threshold INT,
    amount_threshold NUMERIC(19,2),
    alert_level VARCHAR(255),
    enabled BOOLEAN,
    auto_handle BOOLEAN,
    auto_handle_action VARCHAR(255),
    priority INT,
    effective_start_time TIMESTAMP,
    effective_end_time TIMESTAMP,
    applicable_card_type VARCHAR(255),
    trigger_count INT,
    last_trigger_time TIMESTAMP,
    create_user VARCHAR(255),
    update_user VARCHAR(255)
);

COMMENT ON TABLE card_anomaly_rule IS '异常检测规则实体类';
COMMENT ON COLUMN card_anomaly_rule.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN card_anomaly_rule.create_time IS '创建时间';
COMMENT ON COLUMN card_anomaly_rule.update_time IS '更新时间';
COMMENT ON COLUMN card_anomaly_rule.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN card_anomaly_rule.rule_code IS '规则编码（唯一）';
COMMENT ON COLUMN card_anomaly_rule.rule_name IS '规则名称';
COMMENT ON COLUMN card_anomaly_rule.rule_type IS '规则类型：FREQUENT-频繁交易，AMOUNT-金额异常， LOCATION-位置异常，TIME-时间异常，BALANCE-余额异常';
COMMENT ON COLUMN card_anomaly_rule.description IS '规则描述';
COMMENT ON COLUMN card_anomaly_rule.trigger_condition IS '触发条件';
COMMENT ON COLUMN card_anomaly_rule.threshold_config IS '阈值设置JSON';
COMMENT ON COLUMN card_anomaly_rule.time_window IS '时间窗口（分钟）';
COMMENT ON COLUMN card_anomaly_rule.transaction_count_threshold IS '交易次数阈值';
COMMENT ON COLUMN card_anomaly_rule.amount_threshold IS '金额阈值';
COMMENT ON COLUMN card_anomaly_rule.alert_level IS '告警级别：LOW-低，MEDIUM-中，HIGH-高，CRITICAL-严重';
COMMENT ON COLUMN card_anomaly_rule.enabled IS '是否启用';
COMMENT ON COLUMN card_anomaly_rule.auto_handle IS '是否自动处理';
COMMENT ON COLUMN card_anomaly_rule.auto_handle_action IS '自动处理动作：FREEZE_CARD-冻结卡片， NOTIFY_USER-通知用户，NOTIFY_ADMIN-通知管理员';
COMMENT ON COLUMN card_anomaly_rule.priority IS '优先级（数值越小优先级越高）';
COMMENT ON COLUMN card_anomaly_rule.effective_start_time IS '生效开始时间';
COMMENT ON COLUMN card_anomaly_rule.effective_end_time IS '生效结束时间';
COMMENT ON COLUMN card_anomaly_rule.applicable_card_type IS '适用卡片类型：ALL-全部，STUDENT-学生， TEACHER-教师，STAFF-职工';
COMMENT ON COLUMN card_anomaly_rule.trigger_count IS '触发次数';
COMMENT ON COLUMN card_anomaly_rule.last_trigger_time IS '最后触发时间';
COMMENT ON COLUMN card_anomaly_rule.create_user IS '创建人';
COMMENT ON COLUMN card_anomaly_rule.update_user IS '更新人';

CREATE INDEX IF NOT EXISTS idx_card_anomaly_rule_rule_type ON card_anomaly_rule(rule_type);
CREATE INDEX IF NOT EXISTS idx_card_anomaly_rule_applicable_card_type ON card_anomaly_rule(applicable_card_type);

-- 一卡通卡片信息实体 (CardInfo)
CREATE TABLE IF NOT EXISTS card_info (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    card_no VARCHAR(255),
    user_id BIGINT,
    card_type VARCHAR(255),
    card_status VARCHAR(255),
    balance NUMERIC(19,2),
    deposit NUMERIC(19,2),
    password VARCHAR(255),
    daily_limit NUMERIC(19,2),
    single_limit NUMERIC(19,2),
    issue_date TIMESTAMP,
    expire_date TIMESTAMP,
    last_use_time TIMESTAMP,
    version INT
);

COMMENT ON TABLE card_info IS '一卡通卡片信息实体';
COMMENT ON COLUMN card_info.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN card_info.create_time IS '创建时间';
COMMENT ON COLUMN card_info.update_time IS '更新时间';
COMMENT ON COLUMN card_info.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN card_info.card_no IS '卡号';
COMMENT ON COLUMN card_info.user_id IS '用户ID';
COMMENT ON COLUMN card_info.card_type IS '卡类型：STUDENT学生卡，TEACHER教师卡，STAFF职工卡，TEMP临时卡';
COMMENT ON COLUMN card_info.card_status IS '卡状态：NORMAL正常，LOST挂失，FROZEN冻结，CANCELED注销';
COMMENT ON COLUMN card_info.balance IS '余额';
COMMENT ON COLUMN card_info.deposit IS '押金';
COMMENT ON COLUMN card_info.password IS '支付密码（加密）';
COMMENT ON COLUMN card_info.daily_limit IS '日消费限额';
COMMENT ON COLUMN card_info.single_limit IS '单笔消费限额';
COMMENT ON COLUMN card_info.issue_date IS '发卡日期';
COMMENT ON COLUMN card_info.expire_date IS '过期日期';
COMMENT ON COLUMN card_info.last_use_time IS '最后使用时间';
COMMENT ON COLUMN card_info.version IS '版本号（乐观锁）';

CREATE INDEX IF NOT EXISTS idx_card_info_user_id ON card_info(user_id);
CREATE INDEX IF NOT EXISTS idx_card_info_card_type ON card_info(card_type);
CREATE INDEX IF NOT EXISTS idx_card_info_card_status ON card_info(card_status);

-- 商户信息实体类 (CardMerchant)
CREATE TABLE IF NOT EXISTS card_merchant (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    merchant_code VARCHAR(255),
    merchant_name VARCHAR(255),
    merchant_type VARCHAR(255),
    status VARCHAR(255),
    contact_person VARCHAR(255),
    contact_phone VARCHAR(255),
    address VARCHAR(255),
    building VARCHAR(255),
    floor VARCHAR(255),
    business_hours VARCHAR(255),
    settlement_account VARCHAR(255),
    settlement_cycle VARCHAR(255),
    commission_rate NUMERIC(19,2),
    max_amount_per_transaction NUMERIC(19,2),
    max_amount_per_day NUMERIC(19,2),
    remark VARCHAR(255)
);

COMMENT ON TABLE card_merchant IS '商户信息实体类';
COMMENT ON COLUMN card_merchant.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN card_merchant.create_time IS '创建时间';
COMMENT ON COLUMN card_merchant.update_time IS '更新时间';
COMMENT ON COLUMN card_merchant.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN card_merchant.merchant_code IS '商户编号（唯一）';
COMMENT ON COLUMN card_merchant.merchant_name IS '商户名称';
COMMENT ON COLUMN card_merchant.merchant_type IS '商户类型（CANTEEN-食堂，SUPERMARKET-超市，PRINT-打印店，LIBRARY-图书馆，OTHER-其他）';
COMMENT ON COLUMN card_merchant.status IS '商户状态（ACTIVE-正常营业，INACTIVE-停业，SUSPENDED-暂停）';
COMMENT ON COLUMN card_merchant.contact_person IS '联系人';
COMMENT ON COLUMN card_merchant.contact_phone IS '联系电话';
COMMENT ON COLUMN card_merchant.address IS '商户地址';
COMMENT ON COLUMN card_merchant.building IS '所在楼栋';
COMMENT ON COLUMN card_merchant.floor IS '楼层';
COMMENT ON COLUMN card_merchant.business_hours IS '营业时间（如：08:00-22:00）';
COMMENT ON COLUMN card_merchant.settlement_account IS '结算账户';
COMMENT ON COLUMN card_merchant.settlement_cycle IS '结算周期（DAILY-日结，WEEKLY-周结，MONTHLY-月结）';
COMMENT ON COLUMN card_merchant.commission_rate IS '手续费率（百分比）';
COMMENT ON COLUMN card_merchant.max_amount_per_transaction IS '单笔最大限额';
COMMENT ON COLUMN card_merchant.max_amount_per_day IS '日累计最大限额';
COMMENT ON COLUMN card_merchant.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_card_merchant_merchant_type ON card_merchant(merchant_type);
CREATE INDEX IF NOT EXISTS idx_card_merchant_status ON card_merchant(status);

-- 充值记录实体类 (CardRecharge)
CREATE TABLE IF NOT EXISTS card_recharge (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    recharge_no VARCHAR(255),
    card_id BIGINT,
    card_number VARCHAR(255),
    amount NUMERIC(19,2),
    bonus_amount NUMERIC(19,2),
    actual_amount NUMERIC(19,2),
    recharge_method VARCHAR(255),
    status VARCHAR(255),
    channel VARCHAR(255),
    third_party_no VARCHAR(255),
    third_party_status VARCHAR(255),
    operator_id BIGINT,
    operator_name VARCHAR(255),
    recharge_time TIMESTAMP,
    payment_time TIMESTAMP,
    arrival_time TIMESTAMP,
    balance_before NUMERIC(19,2),
    balance_after NUMERIC(19,2),
    terminal_id VARCHAR(255),
    terminal_location VARCHAR(255),
    refund_amount NUMERIC(19,2),
    refund_time TIMESTAMP,
    refund_reason VARCHAR(255),
    remark VARCHAR(255)
);

COMMENT ON TABLE card_recharge IS '充值记录实体类';
COMMENT ON COLUMN card_recharge.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN card_recharge.create_time IS '创建时间';
COMMENT ON COLUMN card_recharge.update_time IS '更新时间';
COMMENT ON COLUMN card_recharge.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN card_recharge.recharge_no IS '充值单号（唯一）';
COMMENT ON COLUMN card_recharge.card_id IS '卡片ID';
COMMENT ON COLUMN card_recharge.card_number IS '卡号';
COMMENT ON COLUMN card_recharge.amount IS '充值金额';
COMMENT ON COLUMN card_recharge.bonus_amount IS '赠送金额';
COMMENT ON COLUMN card_recharge.actual_amount IS '实际到账金额（充值金额+赠送金额）';
COMMENT ON COLUMN card_recharge.recharge_method IS '充值方式（CASH-现金，WECHAT-微信，ALIPAY-支付宝，BANK-银行卡，TRANSFER-转账）';
COMMENT ON COLUMN card_recharge.status IS '充值状态（SUCCESS-成功，FAILED-失败，PENDING-处理中，REFUNDED-已退款）';
COMMENT ON COLUMN card_recharge.channel IS '充值渠道（COUNTER-柜台，ONLINE-在线，APP-手机APP，MACHINE-自助机）';
COMMENT ON COLUMN card_recharge.third_party_no IS '第三方交易单号（微信/支付宝订单号）';
COMMENT ON COLUMN card_recharge.third_party_status IS '第三方支付状态';
COMMENT ON COLUMN card_recharge.operator_id IS '操作员ID';
COMMENT ON COLUMN card_recharge.operator_name IS '操作员姓名';
COMMENT ON COLUMN card_recharge.recharge_time IS '充值时间';
COMMENT ON COLUMN card_recharge.payment_time IS '支付时间（第三方支付完成时间）';
COMMENT ON COLUMN card_recharge.arrival_time IS '到账时间';
COMMENT ON COLUMN card_recharge.balance_before IS '充值前余额';
COMMENT ON COLUMN card_recharge.balance_after IS '充值后余额';
COMMENT ON COLUMN card_recharge.terminal_id IS '充值终端ID';
COMMENT ON COLUMN card_recharge.terminal_location IS '充值终端位置';
COMMENT ON COLUMN card_recharge.refund_amount IS '退款金额（如有退款）';
COMMENT ON COLUMN card_recharge.refund_time IS '退款时间';
COMMENT ON COLUMN card_recharge.refund_reason IS '退款原因';
COMMENT ON COLUMN card_recharge.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_card_recharge_status ON card_recharge(status);
CREATE INDEX IF NOT EXISTS idx_card_recharge_third_party_status ON card_recharge(third_party_status);

-- 对账记录实体类 (CardReconciliation)
CREATE TABLE IF NOT EXISTS card_reconciliation (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    reconciliation_date DATE,
    merchant_id BIGINT,
    merchant_name VARCHAR(255),
    total_count INT,
    total_amount NUMERIC(19,2),
    success_count INT,
    success_amount NUMERIC(19,2),
    failed_count INT,
    failed_amount NUMERIC(19,2),
    commission_amount NUMERIC(19,2),
    settlement_amount NUMERIC(19,2),
    status VARCHAR(255),
    operator_id BIGINT,
    operator_name VARCHAR(255),
    reconciliation_time TIMESTAMP,
    remark VARCHAR(255)
);

COMMENT ON TABLE card_reconciliation IS '对账记录实体类';
COMMENT ON COLUMN card_reconciliation.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN card_reconciliation.create_time IS '创建时间';
COMMENT ON COLUMN card_reconciliation.update_time IS '更新时间';
COMMENT ON COLUMN card_reconciliation.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN card_reconciliation.reconciliation_date IS '对账日期';
COMMENT ON COLUMN card_reconciliation.merchant_id IS '商户ID';
COMMENT ON COLUMN card_reconciliation.merchant_name IS '商户名称';
COMMENT ON COLUMN card_reconciliation.total_count IS '交易总笔数';
COMMENT ON COLUMN card_reconciliation.total_amount IS '交易总金额';
COMMENT ON COLUMN card_reconciliation.success_count IS '成功笔数';
COMMENT ON COLUMN card_reconciliation.success_amount IS '成功金额';
COMMENT ON COLUMN card_reconciliation.failed_count IS '失败笔数';
COMMENT ON COLUMN card_reconciliation.failed_amount IS '失败金额';
COMMENT ON COLUMN card_reconciliation.commission_amount IS '手续费金额';
COMMENT ON COLUMN card_reconciliation.settlement_amount IS '结算金额（总金额-手续费）';
COMMENT ON COLUMN card_reconciliation.status IS '对账状态（PENDING-待对账，COMPLETED-已完成，EXCEPTION-异常）';
COMMENT ON COLUMN card_reconciliation.operator_id IS '操作员ID';
COMMENT ON COLUMN card_reconciliation.operator_name IS '操作员姓名';
COMMENT ON COLUMN card_reconciliation.reconciliation_time IS '对账时间';
COMMENT ON COLUMN card_reconciliation.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_card_reconciliation_status ON card_reconciliation(status);

-- 一卡通交易记录实体类 (CardTransaction)
CREATE TABLE IF NOT EXISTS card_transaction (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    transaction_no VARCHAR(255),
    card_id BIGINT,
    card_number VARCHAR(255),
    user_id BIGINT,
    transaction_type VARCHAR(255),
    amount NUMERIC(19,2),
    balance_before NUMERIC(19,2),
    balance_after NUMERIC(19,2),
    status VARCHAR(255),
    transaction_status VARCHAR(255),
    business_type VARCHAR(255),
    terminal_no VARCHAR(255),
    pos_no VARCHAR(255),
    channel VARCHAR(255),
    merchant_id BIGINT,
    merchant_name VARCHAR(255),
    terminal_id VARCHAR(255),
    terminal_location VARCHAR(255),
    operator_id BIGINT,
    operator_name VARCHAR(255),
    payment_method VARCHAR(255),
    third_party_no VARCHAR(255),
    transaction_time TIMESTAMP,
    reconciliation_status INT,
    reconciliation_time TIMESTAMP,
    remark VARCHAR(255),
    extra_info VARCHAR(255)
);

COMMENT ON TABLE card_transaction IS '一卡通交易记录实体类';
COMMENT ON COLUMN card_transaction.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN card_transaction.create_time IS '创建时间';
COMMENT ON COLUMN card_transaction.update_time IS '更新时间';
COMMENT ON COLUMN card_transaction.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN card_transaction.transaction_no IS '交易单号（唯一）';
COMMENT ON COLUMN card_transaction.card_id IS '卡片ID';
COMMENT ON COLUMN card_transaction.card_number IS '卡号';
COMMENT ON COLUMN card_transaction.user_id IS '用户ID';
COMMENT ON COLUMN card_transaction.transaction_type IS '交易类型（RECHARGE-充值，CONSUME-消费，REFUND-退款，TRANSFER-转账）';
COMMENT ON COLUMN card_transaction.amount IS '交易金额（精确到分）';
COMMENT ON COLUMN card_transaction.balance_before IS '交易前余额';
COMMENT ON COLUMN card_transaction.balance_after IS '交易后余额';
COMMENT ON COLUMN card_transaction.status IS '交易状态（SUCCESS-成功，FAILED-失败，PENDING-处理中，REVERSED-已撤销）';
COMMENT ON COLUMN card_transaction.transaction_status IS '交易状态（兼容字段）';
COMMENT ON COLUMN card_transaction.business_type IS '业务类型';
COMMENT ON COLUMN card_transaction.terminal_no IS '终端号';
COMMENT ON COLUMN card_transaction.pos_no IS 'POS机编号';
COMMENT ON COLUMN card_transaction.channel IS '交易渠道（POS-POS机，ONLINE-在线，APP-手机APP，WECHAT-微信，ALIPAY-支付宝）';
COMMENT ON COLUMN card_transaction.merchant_id IS '商户ID（消费时记录）';
COMMENT ON COLUMN card_transaction.merchant_name IS '商户名称';
COMMENT ON COLUMN card_transaction.terminal_id IS '终端设备ID';
COMMENT ON COLUMN card_transaction.terminal_location IS '终端位置（食堂、超市、图书馆等）';
COMMENT ON COLUMN card_transaction.operator_id IS '操作员ID';
COMMENT ON COLUMN card_transaction.operator_name IS '操作员姓名';
COMMENT ON COLUMN card_transaction.payment_method IS '支付方式（CARD-刷卡，CASH-现金，WECHAT-微信，ALIPAY-支付宝，BANK-银行卡）';
COMMENT ON COLUMN card_transaction.third_party_no IS '第三方交易单号（微信/支付宝订单号）';
COMMENT ON COLUMN card_transaction.transaction_time IS '交易时间';
COMMENT ON COLUMN card_transaction.reconciliation_status IS '对账状态（0-未对账，1-已对账，2-对账异常）';
COMMENT ON COLUMN card_transaction.reconciliation_time IS '对账时间';
COMMENT ON COLUMN card_transaction.remark IS '备注信息';
COMMENT ON COLUMN card_transaction.extra_info IS '扩展信息（JSON格式）';

CREATE INDEX IF NOT EXISTS idx_card_transaction_user_id ON card_transaction(user_id);
CREATE INDEX IF NOT EXISTS idx_card_transaction_transaction_type ON card_transaction(transaction_type);
CREATE INDEX IF NOT EXISTS idx_card_transaction_status ON card_transaction(status);
CREATE INDEX IF NOT EXISTS idx_card_transaction_transaction_status ON card_transaction(transaction_status);
CREATE INDEX IF NOT EXISTS idx_card_transaction_business_type ON card_transaction(business_type);
CREATE INDEX IF NOT EXISTS idx_card_transaction_reconciliation_status ON card_transaction(reconciliation_status);

-- 邮箱配置实体 (MailConfig)
CREATE TABLE IF NOT EXISTS mail_config (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    name VARCHAR(255),
    host VARCHAR(255),
    port INT,
    username VARCHAR(255),
    password VARCHAR(255),
    from_name VARCHAR(255),
    scenario VARCHAR(255),
    protocol VARCHAR(255),
    encoding VARCHAR(255),
    ssl_enabled BOOLEAN,
    auth_enabled BOOLEAN,
    connection_timeout INT,
    read_timeout INT,
    enabled BOOLEAN,
    remark VARCHAR(255),
    create_by BIGINT,
    update_by BIGINT
);

COMMENT ON TABLE mail_config IS '邮箱配置实体';
COMMENT ON COLUMN mail_config.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN mail_config.create_time IS '创建时间';
COMMENT ON COLUMN mail_config.update_time IS '更新时间';
COMMENT ON COLUMN mail_config.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN mail_config.name IS '配置名称（如：QQ邮箱、Gmail、企业邮箱）';
COMMENT ON COLUMN mail_config.host IS 'SMTP服务器地址';
COMMENT ON COLUMN mail_config.port IS 'SMTP端口';
COMMENT ON COLUMN mail_config.username IS '发件人邮箱账号';
COMMENT ON COLUMN mail_config.password IS '发件人邮箱密码/授权码';
COMMENT ON COLUMN mail_config.from_name IS '发件人显示名称（可选）';
COMMENT ON COLUMN mail_config.scenario IS '场景标识（如：notice通知、finance财务、system系统） 唯一索引，同一场景只能有一个邮箱配置';
COMMENT ON COLUMN mail_config.protocol IS '协议类型（默认smtp）';
COMMENT ON COLUMN mail_config.encoding IS '编码格式（默认UTF-8）';
COMMENT ON COLUMN mail_config.ssl_enabled IS '是否启用SSL';
COMMENT ON COLUMN mail_config.auth_enabled IS '是否启用认证';
COMMENT ON COLUMN mail_config.connection_timeout IS '连接超时时间（毫秒）';
COMMENT ON COLUMN mail_config.read_timeout IS '读取超时时间（毫秒）';
COMMENT ON COLUMN mail_config.enabled IS '是否启用（软删除标识）';
COMMENT ON COLUMN mail_config.remark IS '备注说明';
COMMENT ON COLUMN mail_config.create_by IS '创建人ID';
COMMENT ON COLUMN mail_config.update_by IS '更新人ID';

-- 邮件发送历史记录实体 (MailHistory)
CREATE TABLE IF NOT EXISTS mail_history (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    sender VARCHAR(255),
    recipients VARCHAR(255),
    cc VARCHAR(255),
    bcc VARCHAR(255),
    subject VARCHAR(255),
    content VARCHAR(255),
    status VARCHAR(255),
    error_message VARCHAR(255),
    sent_at TIMESTAMP
);

COMMENT ON TABLE mail_history IS '邮件发送历史记录实体';
COMMENT ON COLUMN mail_history.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN mail_history.create_time IS '创建时间';
COMMENT ON COLUMN mail_history.update_time IS '更新时间';
COMMENT ON COLUMN mail_history.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN mail_history.sender IS '发件人邮箱';
COMMENT ON COLUMN mail_history.recipients IS '收件人邮箱列表（逗号分隔）';
COMMENT ON COLUMN mail_history.cc IS '抄送人邮箱列表（逗号分隔）';
COMMENT ON COLUMN mail_history.bcc IS '密送人邮箱列表（逗号分隔）';
COMMENT ON COLUMN mail_history.subject IS '邮件主题';
COMMENT ON COLUMN mail_history.content IS '邮件内容（支持HTML）';
COMMENT ON COLUMN mail_history.status IS '发送状态 @see MailStatus';
COMMENT ON COLUMN mail_history.error_message IS '错误信息（发送失败时记录）';
COMMENT ON COLUMN mail_history.sent_at IS '实际发送时间（成功时记录）';

CREATE INDEX IF NOT EXISTS idx_mail_history_status ON mail_history(status);

-- 消息订阅配置实体 (MessageSubscription)
CREATE TABLE IF NOT EXISTS message_subscription (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    user_id BIGINT,
    notice_type TEXT,
    email_enabled BOOLEAN,
    sms_enabled BOOLEAN,
    push_enabled BOOLEAN,
    site_message_enabled BOOLEAN,
    do_not_disturb BOOLEAN,
    disturb_start_time TIME,
    disturb_end_time TIME
);

COMMENT ON TABLE message_subscription IS '消息订阅配置实体';
COMMENT ON COLUMN message_subscription.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN message_subscription.create_time IS '创建时间';
COMMENT ON COLUMN message_subscription.update_time IS '更新时间';
COMMENT ON COLUMN message_subscription.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN message_subscription.user_id IS '用户ID';
COMMENT ON COLUMN message_subscription.notice_type IS '通知类型';
COMMENT ON COLUMN message_subscription.email_enabled IS '邮件通知开关';
COMMENT ON COLUMN message_subscription.sms_enabled IS '短信通知开关';
COMMENT ON COLUMN message_subscription.push_enabled IS '推送通知开关';
COMMENT ON COLUMN message_subscription.site_message_enabled IS '站内信开关';
COMMENT ON COLUMN message_subscription.do_not_disturb IS '全局免打扰开关';
COMMENT ON COLUMN message_subscription.disturb_start_time IS '免打扰开始时间(如22:00)';
COMMENT ON COLUMN message_subscription.disturb_end_time IS '免打扰结束时间(如08:00)';

CREATE INDEX IF NOT EXISTS idx_message_subscription_user_id ON message_subscription(user_id);
CREATE INDEX IF NOT EXISTS idx_message_subscription_notice_type ON message_subscription(notice_type);

-- 消息模板实体类 (MessageTemplate)
CREATE TABLE IF NOT EXISTS message_template (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    template_code VARCHAR(255),
    template_name VARCHAR(255),
    template_type VARCHAR(255),
    title VARCHAR(255),
    content VARCHAR(255),
    variables VARCHAR(255),
    description VARCHAR(255),
    status INT
);

COMMENT ON TABLE message_template IS '消息模板实体类';
COMMENT ON COLUMN message_template.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN message_template.create_time IS '创建时间';
COMMENT ON COLUMN message_template.update_time IS '更新时间';
COMMENT ON COLUMN message_template.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN message_template.template_code IS '模板编码（唯一标识）';
COMMENT ON COLUMN message_template.template_name IS '模板名称';
COMMENT ON COLUMN message_template.template_type IS '模板类型 NOTICE: 公告通知 MESSAGE: 站内消息 EMAIL: 邮件 SMS: 短信 APP_PUSH: APP推送';
COMMENT ON COLUMN message_template.title IS '标题模板';
COMMENT ON COLUMN message_template.content IS '内容模板';
COMMENT ON COLUMN message_template.variables IS '变量列表（JSON数组格式） 例如: ["username", "courseName", "teacherName"]';
COMMENT ON COLUMN message_template.description IS '模板描述';
COMMENT ON COLUMN message_template.status IS '状态：0-禁用，1-启用';

CREATE INDEX IF NOT EXISTS idx_message_template_template_type ON message_template(template_type);
CREATE INDEX IF NOT EXISTS idx_message_template_status ON message_template(status);

-- App推送设备实体 (PushDevice)
CREATE TABLE IF NOT EXISTS push_device (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    user_id BIGINT,
    registration_id VARCHAR(255),
    device_type TEXT,
    app_version VARCHAR(255),
    platform TEXT,
    enabled BOOLEAN,
    last_active_time TIMESTAMP,
    created_time TIMESTAMP,
    updated_time TIMESTAMP
);

COMMENT ON TABLE push_device IS 'App推送设备实体';
COMMENT ON COLUMN push_device.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN push_device.create_time IS '创建时间';
COMMENT ON COLUMN push_device.update_time IS '更新时间';
COMMENT ON COLUMN push_device.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN push_device.user_id IS '用户ID';
COMMENT ON COLUMN push_device.registration_id IS '设备注册ID（极光/个推生成）';
COMMENT ON COLUMN push_device.device_type IS '设备类型';
COMMENT ON COLUMN push_device.app_version IS 'APP版本号';
COMMENT ON COLUMN push_device.platform IS '推送平台';
COMMENT ON COLUMN push_device.enabled IS '是否启用';
COMMENT ON COLUMN push_device.last_active_time IS '最后活跃时间';
COMMENT ON COLUMN push_device.created_time IS '创建时间';
COMMENT ON COLUMN push_device.updated_time IS '更新时间';

CREATE INDEX IF NOT EXISTS idx_push_device_user_id ON push_device(user_id);
CREATE INDEX IF NOT EXISTS idx_push_device_device_type ON push_device(device_type);

-- App推送消息记录实体 (PushMessage)
CREATE TABLE IF NOT EXISTS push_message (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    title VARCHAR(255),
    content VARCHAR(255),
    user_ids VARCHAR(255),
    target_type TEXT,
    platform TEXT,
    push_time TIMESTAMP,
    status TEXT,
    success_count INT,
    failed_count INT,
    extras VARCHAR(255),
    created_by BIGINT,
    created_time TIMESTAMP
);

COMMENT ON TABLE push_message IS 'App推送消息记录实体';
COMMENT ON COLUMN push_message.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN push_message.create_time IS '创建时间';
COMMENT ON COLUMN push_message.update_time IS '更新时间';
COMMENT ON COLUMN push_message.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN push_message.title IS '消息标题';
COMMENT ON COLUMN push_message.content IS '消息内容';
COMMENT ON COLUMN push_message.user_ids IS '目标用户ID列表（JSON数组格式）';
COMMENT ON COLUMN push_message.target_type IS '目标类型';
COMMENT ON COLUMN push_message.platform IS '推送平台';
COMMENT ON COLUMN push_message.push_time IS '实际推送时间';
COMMENT ON COLUMN push_message.status IS '推送状态';
COMMENT ON COLUMN push_message.success_count IS '成功数量';
COMMENT ON COLUMN push_message.failed_count IS '失败数量';
COMMENT ON COLUMN push_message.extras IS '扩展数据（JSON格式）';
COMMENT ON COLUMN push_message.created_by IS '创建人';
COMMENT ON COLUMN push_message.created_time IS '创建时间';

CREATE INDEX IF NOT EXISTS idx_push_message_user_ids ON push_message(user_ids);
CREATE INDEX IF NOT EXISTS idx_push_message_target_type ON push_message(target_type);
CREATE INDEX IF NOT EXISTS idx_push_message_status ON push_message(status);

-- 推送规则实体类 (PushRule)
CREATE TABLE IF NOT EXISTS push_rule (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    rule_name VARCHAR(255),
    rule_code VARCHAR(255),
    description VARCHAR(255),
    conditions VARCHAR(255),
    target_channels VARCHAR(255),
    priority INT,
    execute_order INT,
    status INT
);

COMMENT ON TABLE push_rule IS '推送规则实体类';
COMMENT ON COLUMN push_rule.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN push_rule.create_time IS '创建时间';
COMMENT ON COLUMN push_rule.update_time IS '更新时间';
COMMENT ON COLUMN push_rule.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN push_rule.rule_name IS '规则名称';
COMMENT ON COLUMN push_rule.rule_code IS '规则编码（唯一标识）';
COMMENT ON COLUMN push_rule.description IS '规则描述';
COMMENT ON COLUMN push_rule.conditions IS '规则条件（JSON格式） 支持的条件字段: - userType: 用户类型（STUDENT/TEACHER/ADMIN） - noticeType: 通知类型（SYSTEM/ACADEMIC/ACTIVITY等） - priority: 优先级（HIGH/MEDIUM/LOW） - grade: 年级 - major: 专业 - roleId: 角色ID  示例: {"userType": "STUDENT", "noticeType": "ACADEMIC", "priority": "HIGH"}';
COMMENT ON COLUMN push_rule.target_channels IS '目标推送渠道（JSON数组） 可选值: SITE_MESSAGE, EMAIL, SMS, APP_PUSH  示例: ["SITE_MESSAGE", "EMAIL", "APP_PUSH"]';
COMMENT ON COLUMN push_rule.priority IS '优先级（1-10，数字越大优先级越高） 当多个规则匹配时，优先级高的规则优先执行';
COMMENT ON COLUMN push_rule.execute_order IS '执行顺序（同优先级时按此字段排序）';
COMMENT ON COLUMN push_rule.status IS '状态：0-禁用，1-启用';

CREATE INDEX IF NOT EXISTS idx_push_rule_status ON push_rule(status);

-- 充值记录实体类 (RechargeRecord)
CREATE TABLE IF NOT EXISTS recharge_record (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    recharge_no VARCHAR(255),
    card_id BIGINT,
    card_number VARCHAR(255),
    user_id BIGINT,
    recharge_type VARCHAR(255),
    payment_method VARCHAR(255),
    recharge_amount NUMERIC(19,2),
    actual_amount NUMERIC(19,2),
    bonus_amount NUMERIC(19,2),
    balance_before NUMERIC(19,2),
    balance_after NUMERIC(19,2),
    payment_no VARCHAR(255),
    status VARCHAR(255),
    operator_id BIGINT,
    operator_name VARCHAR(255),
    recharge_time TIMESTAMP,
    remark VARCHAR(255),
    extra_info VARCHAR(255)
);

COMMENT ON TABLE recharge_record IS '充值记录实体类';
COMMENT ON COLUMN recharge_record.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN recharge_record.create_time IS '创建时间';
COMMENT ON COLUMN recharge_record.update_time IS '更新时间';
COMMENT ON COLUMN recharge_record.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN recharge_record.recharge_no IS '充值单号（唯一）';
COMMENT ON COLUMN recharge_record.card_id IS '卡片ID';
COMMENT ON COLUMN recharge_record.card_number IS '卡号';
COMMENT ON COLUMN recharge_record.user_id IS '用户ID';
COMMENT ON COLUMN recharge_record.recharge_type IS '充值类型（ONLINE-在线充值，CASH-现金充值，BATCH-批量充值，TRANSFER-转账充值）';
COMMENT ON COLUMN recharge_record.payment_method IS '支付方式（ALIPAY-支付宝，WECHAT-微信，CASH-现金，BANK-银行卡）';
COMMENT ON COLUMN recharge_record.recharge_amount IS '充值金额';
COMMENT ON COLUMN recharge_record.actual_amount IS '实际到账金额';
COMMENT ON COLUMN recharge_record.bonus_amount IS '赠送金额';
COMMENT ON COLUMN recharge_record.balance_before IS '充值前余额';
COMMENT ON COLUMN recharge_record.balance_after IS '充值后余额';
COMMENT ON COLUMN recharge_record.payment_no IS '第三方支付单号';
COMMENT ON COLUMN recharge_record.status IS '充值状态（PENDING-待处理，SUCCESS-成功，FAILED-失败，REVERSED-已撤销）';
COMMENT ON COLUMN recharge_record.operator_id IS '操作员ID';
COMMENT ON COLUMN recharge_record.operator_name IS '操作员姓名';
COMMENT ON COLUMN recharge_record.recharge_time IS '充值时间';
COMMENT ON COLUMN recharge_record.remark IS '备注';
COMMENT ON COLUMN recharge_record.extra_info IS '扩展信息（JSON格式）';

CREATE INDEX IF NOT EXISTS idx_recharge_record_user_id ON recharge_record(user_id);
CREATE INDEX IF NOT EXISTS idx_recharge_record_recharge_type ON recharge_record(recharge_type);
CREATE INDEX IF NOT EXISTS idx_recharge_record_status ON recharge_record(status);

-- 消息实体 (Message)
CREATE TABLE IF NOT EXISTS sys_message (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    notice_id BIGINT,
    receiver_id BIGINT,
    receiver_name VARCHAR(255),
    title VARCHAR(255),
    content VARCHAR(255),
    message_type VARCHAR(255),
    read_status VARCHAR(255),
    read_time TIMESTAMP,
    push_status VARCHAR(255),
    push_channel VARCHAR(255),
    push_time TIMESTAMP,
    recalled BOOLEAN,
    recall_time TIMESTAMP,
    recall_reason VARCHAR(255),
    status VARCHAR(255)
);

COMMENT ON TABLE sys_message IS '消息实体';
COMMENT ON COLUMN sys_message.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN sys_message.create_time IS '创建时间';
COMMENT ON COLUMN sys_message.update_time IS '更新时间';
COMMENT ON COLUMN sys_message.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN sys_message.notice_id IS '关联通知ID';
COMMENT ON COLUMN sys_message.receiver_id IS '接收人用户ID';
COMMENT ON COLUMN sys_message.receiver_name IS '接收人姓名';
COMMENT ON COLUMN sys_message.title IS '消息标题（冗余存储）';
COMMENT ON COLUMN sys_message.content IS '消息内容（冗余存储）';
COMMENT ON COLUMN sys_message.message_type IS '消息类型';
COMMENT ON COLUMN sys_message.read_status IS '阅读状态 @see MessageReadStatus';
COMMENT ON COLUMN sys_message.read_time IS '阅读时间';
COMMENT ON COLUMN sys_message.push_status IS '推送状态（SUCCESS-成功, FAILED-失败, PENDING-待推送）';
COMMENT ON COLUMN sys_message.push_channel IS '推送渠道';
COMMENT ON COLUMN sys_message.push_time IS '推送时间';
COMMENT ON COLUMN sys_message.recalled IS '是否已撤回';
COMMENT ON COLUMN sys_message.recall_time IS '撤回时间';
COMMENT ON COLUMN sys_message.recall_reason IS '撤回原因';
COMMENT ON COLUMN sys_message.status IS '状态（ACTIVE-正常, DELETED-已删除）';

CREATE INDEX IF NOT EXISTS idx_sys_message_message_type ON sys_message(message_type);
CREATE INDEX IF NOT EXISTS idx_sys_message_read_status ON sys_message(read_status);
CREATE INDEX IF NOT EXISTS idx_sys_message_push_status ON sys_message(push_status);
CREATE INDEX IF NOT EXISTS idx_sys_message_status ON sys_message(status);

-- 消息阅读记录实体 (MessageRead)
CREATE TABLE IF NOT EXISTS sys_message_read (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    message_id BIGINT,
    notice_id BIGINT,
    user_id BIGINT,
    read_time TIMESTAMP,
    read_duration INT,
    read_device VARCHAR(255)
);

COMMENT ON TABLE sys_message_read IS '消息阅读记录实体';
COMMENT ON COLUMN sys_message_read.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN sys_message_read.create_time IS '创建时间';
COMMENT ON COLUMN sys_message_read.update_time IS '更新时间';
COMMENT ON COLUMN sys_message_read.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN sys_message_read.message_id IS '消息ID';
COMMENT ON COLUMN sys_message_read.notice_id IS '通知ID';
COMMENT ON COLUMN sys_message_read.user_id IS '用户ID';
COMMENT ON COLUMN sys_message_read.read_time IS '阅读时间';
COMMENT ON COLUMN sys_message_read.read_duration IS '阅读时长（秒）';
COMMENT ON COLUMN sys_message_read.read_device IS '阅读设备（WEB-网页, APP-手机APP, H5-移动网页）';

CREATE INDEX IF NOT EXISTS idx_sys_message_read_user_id ON sys_message_read(user_id);

-- 通知公告实体 (Notice)
CREATE TABLE IF NOT EXISTS sys_notice (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    title VARCHAR(255),
    content VARCHAR(255),
    notice_type VARCHAR(255),
    target_type VARCHAR(255),
    target_value VARCHAR(255),
    push_channels VARCHAR(255),
    attachment_ids VARCHAR(255),
    publish_status VARCHAR(255),
    publish_time TIMESTAMP,
    publisher_id BIGINT,
    publisher_name VARCHAR(255),
    publish_dept VARCHAR(255),
    total_receivers INT,
    read_count INT,
    status VARCHAR(255),
    remark VARCHAR(255)
);

COMMENT ON TABLE sys_notice IS '通知公告实体';
COMMENT ON COLUMN sys_notice.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN sys_notice.create_time IS '创建时间';
COMMENT ON COLUMN sys_notice.update_time IS '更新时间';
COMMENT ON COLUMN sys_notice.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN sys_notice.title IS '通知标题';
COMMENT ON COLUMN sys_notice.content IS '通知内容（富文本HTML）';
COMMENT ON COLUMN sys_notice.notice_type IS '通知类型 @see NoticeType';
COMMENT ON COLUMN sys_notice.target_type IS '推送目标类型 @see NoticeTargetType';
COMMENT ON COLUMN sys_notice.target_value IS '推送目标值（JSON数组，如角色ID、专业ID等）';
COMMENT ON COLUMN sys_notice.push_channels IS '推送渠道（逗号分隔）: SITE_MESSAGE(站内信), SMS(短信), EMAIL(邮件), APP_PUSH(APP推送)';
COMMENT ON COLUMN sys_notice.attachment_ids IS '附件ID列表（逗号分隔，关联file_info表）';
COMMENT ON COLUMN sys_notice.publish_status IS '发布状态 @see NoticePublishStatus';
COMMENT ON COLUMN sys_notice.publish_time IS '发布时间（定时发布时使用）';
COMMENT ON COLUMN sys_notice.publisher_id IS '发布人ID';
COMMENT ON COLUMN sys_notice.publisher_name IS '发布人姓名';
COMMENT ON COLUMN sys_notice.publish_dept IS '发布部门';
COMMENT ON COLUMN sys_notice.total_receivers IS '总接收人数';
COMMENT ON COLUMN sys_notice.read_count IS '已读人数';
COMMENT ON COLUMN sys_notice.status IS '状态（ACTIVE-启用, INACTIVE-停用, DELETED-已删除）';
COMMENT ON COLUMN sys_notice.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_sys_notice_notice_type ON sys_notice(notice_type);
CREATE INDEX IF NOT EXISTS idx_sys_notice_target_type ON sys_notice(target_type);
CREATE INDEX IF NOT EXISTS idx_sys_notice_publish_status ON sys_notice(publish_status);
CREATE INDEX IF NOT EXISTS idx_sys_notice_status ON sys_notice(status);
