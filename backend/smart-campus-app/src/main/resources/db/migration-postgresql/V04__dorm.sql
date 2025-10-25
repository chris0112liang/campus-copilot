-- ==========================================
-- V04  Dorm
-- 作者: BaSui (自动生成)
-- 日期: 2025-10-24
-- 说明: 共13张表
-- ==========================================

-- 宿舍门禁记录实体 (DormAccessLog)
CREATE TABLE IF NOT EXISTS dorm_access_log (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    access_id VARCHAR(255),
    user_id BIGINT,
    user_name VARCHAR(255),
    user_no VARCHAR(255),
    user_type INT,
    building_id BIGINT,
    building_name VARCHAR(255),
    room_id BIGINT,
    room_number VARCHAR(255),
    access_type INT,
    access_time TIMESTAMP,
    access_result INT,
    failure_reason VARCHAR(255),
    card_number VARCHAR(255),
    device_id VARCHAR(255),
    device_name VARCHAR(255),
    ip_address VARCHAR(255),
    capture_image VARCHAR(255),
    remark VARCHAR(255)
);

COMMENT ON TABLE dorm_access_log IS '宿舍门禁记录实体';
COMMENT ON COLUMN dorm_access_log.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN dorm_access_log.create_time IS '创建时间';
COMMENT ON COLUMN dorm_access_log.update_time IS '更新时间';
COMMENT ON COLUMN dorm_access_log.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN dorm_access_log.access_id IS '门禁记录ID';
COMMENT ON COLUMN dorm_access_log.user_id IS '用户ID';
COMMENT ON COLUMN dorm_access_log.user_name IS '用户姓名';
COMMENT ON COLUMN dorm_access_log.user_no IS '学号/工号';
COMMENT ON COLUMN dorm_access_log.user_type IS '用户类型（1-学生，2-教师，3-管理员，4-访客）';
COMMENT ON COLUMN dorm_access_log.building_id IS '楼栋ID';
COMMENT ON COLUMN dorm_access_log.building_name IS '楼栋名称（冗余）';
COMMENT ON COLUMN dorm_access_log.room_id IS '房间ID';
COMMENT ON COLUMN dorm_access_log.room_number IS '房间号';
COMMENT ON COLUMN dorm_access_log.access_type IS '进出类型（1-进入，2-离开）';
COMMENT ON COLUMN dorm_access_log.access_time IS '门禁时间';
COMMENT ON COLUMN dorm_access_log.access_result IS '验证结果（1-成功，2-失败）';
COMMENT ON COLUMN dorm_access_log.failure_reason IS '失败原因';
COMMENT ON COLUMN dorm_access_log.card_number IS '卡号';
COMMENT ON COLUMN dorm_access_log.device_id IS '设备ID';
COMMENT ON COLUMN dorm_access_log.device_name IS '设备名称';
COMMENT ON COLUMN dorm_access_log.ip_address IS '设备IP';
COMMENT ON COLUMN dorm_access_log.capture_image IS '抓拍图片路径';
COMMENT ON COLUMN dorm_access_log.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_dorm_access_log_user_id ON dorm_access_log(user_id);
CREATE INDEX IF NOT EXISTS idx_dorm_access_log_user_type ON dorm_access_log(user_type);
CREATE INDEX IF NOT EXISTS idx_dorm_access_log_access_type ON dorm_access_log(access_type);

-- 宿舍分配实体 (DormAssignment)
CREATE TABLE IF NOT EXISTS dorm_assignment (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    room_id BIGINT,
    student_id BIGINT,
    bed_number VARCHAR(255),
    check_in_date DATE,
    check_out_date DATE,
    status INT,
    remark VARCHAR(255)
);

COMMENT ON TABLE dorm_assignment IS '宿舍分配实体';
COMMENT ON COLUMN dorm_assignment.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN dorm_assignment.create_time IS '创建时间';
COMMENT ON COLUMN dorm_assignment.update_time IS '更新时间';
COMMENT ON COLUMN dorm_assignment.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN dorm_assignment.room_id IS '房间ID';
COMMENT ON COLUMN dorm_assignment.student_id IS '学生ID';
COMMENT ON COLUMN dorm_assignment.bed_number IS '床位号';
COMMENT ON COLUMN dorm_assignment.check_in_date IS '入住日期';
COMMENT ON COLUMN dorm_assignment.check_out_date IS '退住日期';
COMMENT ON COLUMN dorm_assignment.status IS '状态（0-已退住，1-已入住，2-待入住）';
COMMENT ON COLUMN dorm_assignment.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_dorm_assignment_student_id ON dorm_assignment(student_id);
CREATE INDEX IF NOT EXISTS idx_dorm_assignment_status ON dorm_assignment(status);

-- 宿舍床位实体 (DormBed)
CREATE TABLE IF NOT EXISTS dorm_bed (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    bed_number VARCHAR(255),
    room_id BIGINT,
    building_id BIGINT,
    bed_status INT,
    bed_position VARCHAR(255),
    student_id BIGINT,
    student_name VARCHAR(255),
    student_no VARCHAR(255),
    assign_date DATE,
    release_date DATE,
    remark VARCHAR(255)
);

COMMENT ON TABLE dorm_bed IS '宿舍床位实体';
COMMENT ON COLUMN dorm_bed.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN dorm_bed.create_time IS '创建时间';
COMMENT ON COLUMN dorm_bed.update_time IS '更新时间';
COMMENT ON COLUMN dorm_bed.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN dorm_bed.bed_number IS '床位号';
COMMENT ON COLUMN dorm_bed.room_id IS '房间ID';
COMMENT ON COLUMN dorm_bed.building_id IS '楼栋ID（冗余）';
COMMENT ON COLUMN dorm_bed.bed_status IS '床位状态（1-可用，2-已占用，3-维修中，4-停用）';
COMMENT ON COLUMN dorm_bed.bed_position IS '床位位置（上铺/下铺/左/右）';
COMMENT ON COLUMN dorm_bed.student_id IS '学生ID';
COMMENT ON COLUMN dorm_bed.student_name IS '学生姓名（冗余）';
COMMENT ON COLUMN dorm_bed.student_no IS '学号';
COMMENT ON COLUMN dorm_bed.assign_date IS '分配日期';
COMMENT ON COLUMN dorm_bed.release_date IS '释放日期';
COMMENT ON COLUMN dorm_bed.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_dorm_bed_bed_status ON dorm_bed(bed_status);
CREATE INDEX IF NOT EXISTS idx_dorm_bed_student_id ON dorm_bed(student_id);

-- 宿舍楼实体 (DormBuilding)
CREATE TABLE IF NOT EXISTS dorm_building (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    building_name VARCHAR(255),
    building_code VARCHAR(255),
    gender INT,
    floor_count INT,
    room_count INT,
    manager_name VARCHAR(255),
    manager_phone VARCHAR(255),
    address VARCHAR(255),
    status INT,
    remark VARCHAR(255)
);

COMMENT ON TABLE dorm_building IS '宿舍楼实体';
COMMENT ON COLUMN dorm_building.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN dorm_building.create_time IS '创建时间';
COMMENT ON COLUMN dorm_building.update_time IS '更新时间';
COMMENT ON COLUMN dorm_building.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN dorm_building.building_name IS '宿舍楼名称';
COMMENT ON COLUMN dorm_building.building_code IS '楼栋编号（唯一）';
COMMENT ON COLUMN dorm_building.gender IS '性别限制（0-不限，1-男生，2-女生）';
COMMENT ON COLUMN dorm_building.floor_count IS '楼层数';
COMMENT ON COLUMN dorm_building.room_count IS '房间总数';
COMMENT ON COLUMN dorm_building.manager_name IS '管理员姓名';
COMMENT ON COLUMN dorm_building.manager_phone IS '管理员电话';
COMMENT ON COLUMN dorm_building.address IS '地址';
COMMENT ON COLUMN dorm_building.status IS '状态（0-停用，1-启用）';
COMMENT ON COLUMN dorm_building.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_dorm_building_status ON dorm_building(status);

-- 宿舍违纪记录实体 (DormDisciplineViolation)
CREATE TABLE IF NOT EXISTS dorm_discipline_violation (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    student_id BIGINT,
    student_name VARCHAR(255),
    room_id BIGINT,
    violation_type INT,
    violation_time TIMESTAMP,
    description VARCHAR(255),
    severity_level INT,
    penalty VARCHAR(255),
    reporter_id BIGINT,
    reporter_name VARCHAR(255),
    status INT,
    handler_id BIGINT,
    handler_name VARCHAR(255),
    handle_time TIMESTAMP,
    handle_note VARCHAR(255),
    evidence_photo_urls VARCHAR(255),
    remark VARCHAR(255)
);

COMMENT ON TABLE dorm_discipline_violation IS '宿舍违纪记录实体';
COMMENT ON COLUMN dorm_discipline_violation.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN dorm_discipline_violation.create_time IS '创建时间';
COMMENT ON COLUMN dorm_discipline_violation.update_time IS '更新时间';
COMMENT ON COLUMN dorm_discipline_violation.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN dorm_discipline_violation.student_id IS '学生ID';
COMMENT ON COLUMN dorm_discipline_violation.student_name IS '学生姓名';
COMMENT ON COLUMN dorm_discipline_violation.room_id IS '房间ID';
COMMENT ON COLUMN dorm_discipline_violation.violation_type IS '违纪类型（1-晚归，2-违规用电，3-打架斗殴，4-喧哗扰民，5-其他）';
COMMENT ON COLUMN dorm_discipline_violation.violation_time IS '违纪时间';
COMMENT ON COLUMN dorm_discipline_violation.description IS '违纪描述';
COMMENT ON COLUMN dorm_discipline_violation.severity_level IS '严重程度（1-轻微，2-一般，3-严重）';
COMMENT ON COLUMN dorm_discipline_violation.penalty IS '处罚措施';
COMMENT ON COLUMN dorm_discipline_violation.reporter_id IS '上报人ID';
COMMENT ON COLUMN dorm_discipline_violation.reporter_name IS '上报人姓名';
COMMENT ON COLUMN dorm_discipline_violation.status IS '处理状态（0-待处理，1-已处理，2-已撤销）';
COMMENT ON COLUMN dorm_discipline_violation.handler_id IS '处理人ID';
COMMENT ON COLUMN dorm_discipline_violation.handler_name IS '处理人姓名';
COMMENT ON COLUMN dorm_discipline_violation.handle_time IS '处理时间';
COMMENT ON COLUMN dorm_discipline_violation.handle_note IS '处理说明';
COMMENT ON COLUMN dorm_discipline_violation.evidence_photo_urls IS '证据照片URL（多个用逗号分隔）';
COMMENT ON COLUMN dorm_discipline_violation.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_dorm_discipline_violation_student_id ON dorm_discipline_violation(student_id);
CREATE INDEX IF NOT EXISTS idx_dorm_discipline_violation_violation_type ON dorm_discipline_violation(violation_type);
CREATE INDEX IF NOT EXISTS idx_dorm_discipline_violation_status ON dorm_discipline_violation(status);

-- 宿舍卫生检查实体 (DormHygieneInspection)
CREATE TABLE IF NOT EXISTS dorm_hygiene_inspection (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    room_id BIGINT,
    inspection_date DATE,
    score INT,
    inspector_id BIGINT,
    inspector_name VARCHAR(255),
    photo_urls VARCHAR(255),
    issue_description VARCHAR(255),
    rectification_required BOOLEAN,
    rectification_deadline DATE,
    rectification_status INT,
    rectification_note VARCHAR(255),
    rectification_photo_urls VARCHAR(255),
    remark VARCHAR(255)
);

COMMENT ON TABLE dorm_hygiene_inspection IS '宿舍卫生检查实体';
COMMENT ON COLUMN dorm_hygiene_inspection.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN dorm_hygiene_inspection.create_time IS '创建时间';
COMMENT ON COLUMN dorm_hygiene_inspection.update_time IS '更新时间';
COMMENT ON COLUMN dorm_hygiene_inspection.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN dorm_hygiene_inspection.room_id IS '房间ID';
COMMENT ON COLUMN dorm_hygiene_inspection.inspection_date IS '检查日期';
COMMENT ON COLUMN dorm_hygiene_inspection.score IS '检查分数（0-100）';
COMMENT ON COLUMN dorm_hygiene_inspection.inspector_id IS '检查员ID';
COMMENT ON COLUMN dorm_hygiene_inspection.inspector_name IS '检查员姓名';
COMMENT ON COLUMN dorm_hygiene_inspection.photo_urls IS '照片URL（多个用逗号分隔）';
COMMENT ON COLUMN dorm_hygiene_inspection.issue_description IS '问题描述';
COMMENT ON COLUMN dorm_hygiene_inspection.rectification_required IS '是否需要整改（0-否，1-是）';
COMMENT ON COLUMN dorm_hygiene_inspection.rectification_deadline IS '整改期限';
COMMENT ON COLUMN dorm_hygiene_inspection.rectification_status IS '整改状态（0-待整改，1-已整改，2-逾期未整改）';
COMMENT ON COLUMN dorm_hygiene_inspection.rectification_note IS '整改说明';
COMMENT ON COLUMN dorm_hygiene_inspection.rectification_photo_urls IS '整改照片URL（多个用逗号分隔）';
COMMENT ON COLUMN dorm_hygiene_inspection.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_dorm_hygiene_inspection_rectification_status ON dorm_hygiene_inspection(rectification_status);

-- 宿舍报修实体 (DormRepair)
CREATE TABLE IF NOT EXISTS dorm_repair (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    room_id BIGINT,
    student_id BIGINT,
    title VARCHAR(255),
    description VARCHAR(255),
    repair_type VARCHAR(255),
    urgency VARCHAR(255),
    priority INT,
    status INT,
    handler_id BIGINT,
    handle_time TIMESTAMP,
    complete_time TIMESTAMP,
    feedback VARCHAR(255),
    rating INT
);

COMMENT ON TABLE dorm_repair IS '宿舍报修实体';
COMMENT ON COLUMN dorm_repair.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN dorm_repair.create_time IS '创建时间';
COMMENT ON COLUMN dorm_repair.update_time IS '更新时间';
COMMENT ON COLUMN dorm_repair.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN dorm_repair.room_id IS '房间ID';
COMMENT ON COLUMN dorm_repair.student_id IS '报修学生ID';
COMMENT ON COLUMN dorm_repair.title IS '报修标题';
COMMENT ON COLUMN dorm_repair.description IS '问题描述';
COMMENT ON COLUMN dorm_repair.repair_type IS '报修类型（电路、水管、家具、网络等）';
COMMENT ON COLUMN dorm_repair.urgency IS '紧急程度';
COMMENT ON COLUMN dorm_repair.priority IS '优先级（1-低，2-中，3-高，4-紧急）';
COMMENT ON COLUMN dorm_repair.status IS '状态（0-待处理，1-处理中，2-已完成，3-已关闭）';
COMMENT ON COLUMN dorm_repair.handler_id IS '处理人ID';
COMMENT ON COLUMN dorm_repair.handle_time IS '开始处理时间';
COMMENT ON COLUMN dorm_repair.complete_time IS '完成时间';
COMMENT ON COLUMN dorm_repair.feedback IS '处理反馈';
COMMENT ON COLUMN dorm_repair.rating IS '学生评分（1-5星）';

CREATE INDEX IF NOT EXISTS idx_dorm_repair_student_id ON dorm_repair(student_id);
CREATE INDEX IF NOT EXISTS idx_dorm_repair_repair_type ON dorm_repair(repair_type);
CREATE INDEX IF NOT EXISTS idx_dorm_repair_status ON dorm_repair(status);

-- 宿舍房间实体 (DormRoom)
CREATE TABLE IF NOT EXISTS dorm_room (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    building_id BIGINT,
    room_number VARCHAR(255),
    floor INT,
    capacity INT,
    occupied INT,
    room_type VARCHAR(255),
    facilities VARCHAR(255),
    status INT,
    remark VARCHAR(255)
);

COMMENT ON TABLE dorm_room IS '宿舍房间实体';
COMMENT ON COLUMN dorm_room.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN dorm_room.create_time IS '创建时间';
COMMENT ON COLUMN dorm_room.update_time IS '更新时间';
COMMENT ON COLUMN dorm_room.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN dorm_room.building_id IS '宿舍楼ID';
COMMENT ON COLUMN dorm_room.room_number IS '房间号';
COMMENT ON COLUMN dorm_room.floor IS '楼层';
COMMENT ON COLUMN dorm_room.capacity IS '容纳人数';
COMMENT ON COLUMN dorm_room.occupied IS '已入住人数';
COMMENT ON COLUMN dorm_room.room_type IS '房间类型（standard-标准，superior-高级，suite-套房）';
COMMENT ON COLUMN dorm_room.facilities IS '设施描述（空调、热水器等）';
COMMENT ON COLUMN dorm_room.status IS '状态（0-停用，1-可用，2-维修中）';
COMMENT ON COLUMN dorm_room.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_dorm_room_room_type ON dorm_room(room_type);
CREATE INDEX IF NOT EXISTS idx_dorm_room_status ON dorm_room(status);

-- 宿舍调换申请实体 (DormTransferRequest)
CREATE TABLE IF NOT EXISTS dorm_transfer_request (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    request_no VARCHAR(255),
    student_id BIGINT,
    student_name VARCHAR(255),
    student_no VARCHAR(255),
    from_room_id BIGINT,
    from_room_number VARCHAR(255),
    from_building_name VARCHAR(255),
    to_room_id BIGINT,
    to_room_number VARCHAR(255),
    to_building_name VARCHAR(255),
    transfer_reason VARCHAR(255),
    request_status INT,
    approver_id BIGINT,
    approver_name VARCHAR(255),
    approve_time TIMESTAMP,
    approve_comment VARCHAR(255),
    execute_time TIMESTAMP,
    remark VARCHAR(255)
);

COMMENT ON TABLE dorm_transfer_request IS '宿舍调换申请实体';
COMMENT ON COLUMN dorm_transfer_request.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN dorm_transfer_request.create_time IS '创建时间';
COMMENT ON COLUMN dorm_transfer_request.update_time IS '更新时间';
COMMENT ON COLUMN dorm_transfer_request.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN dorm_transfer_request.request_no IS '申请单号';
COMMENT ON COLUMN dorm_transfer_request.student_id IS '申请学生ID';
COMMENT ON COLUMN dorm_transfer_request.student_name IS '申请学生姓名';
COMMENT ON COLUMN dorm_transfer_request.student_no IS '学号';
COMMENT ON COLUMN dorm_transfer_request.from_room_id IS '原房间ID';
COMMENT ON COLUMN dorm_transfer_request.from_room_number IS '原房间号';
COMMENT ON COLUMN dorm_transfer_request.from_building_name IS '原楼栋名称';
COMMENT ON COLUMN dorm_transfer_request.to_room_id IS '目标房间ID';
COMMENT ON COLUMN dorm_transfer_request.to_room_number IS '目标房间号';
COMMENT ON COLUMN dorm_transfer_request.to_building_name IS '目标楼栋名称';
COMMENT ON COLUMN dorm_transfer_request.transfer_reason IS '调换原因';
COMMENT ON COLUMN dorm_transfer_request.request_status IS '申请状态（0-待审批，1-已通过，2-已拒绝，3-已取消）';
COMMENT ON COLUMN dorm_transfer_request.approver_id IS '审批人ID';
COMMENT ON COLUMN dorm_transfer_request.approver_name IS '审批人姓名';
COMMENT ON COLUMN dorm_transfer_request.approve_time IS '审批时间';
COMMENT ON COLUMN dorm_transfer_request.approve_comment IS '审批意见';
COMMENT ON COLUMN dorm_transfer_request.execute_time IS '执行时间（调换完成时间）';
COMMENT ON COLUMN dorm_transfer_request.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_dorm_transfer_request_student_id ON dorm_transfer_request(student_id);
CREATE INDEX IF NOT EXISTS idx_dorm_transfer_request_request_status ON dorm_transfer_request(request_status);

-- 水电费账单实体 (DormUtilityBill)
CREATE TABLE IF NOT EXISTS dorm_utility_bill (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    room_id BIGINT,
    billing_month TEXT,
    utility_type INT,
    usage NUMERIC(19,2),
    unit_price NUMERIC(19,2),
    total_amount NUMERIC(19,2),
    status INT,
    payment_time TIMESTAMP,
    payment_method VARCHAR(255),
    remark VARCHAR(255)
);

COMMENT ON TABLE dorm_utility_bill IS '水电费账单实体';
COMMENT ON COLUMN dorm_utility_bill.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN dorm_utility_bill.create_time IS '创建时间';
COMMENT ON COLUMN dorm_utility_bill.update_time IS '更新时间';
COMMENT ON COLUMN dorm_utility_bill.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN dorm_utility_bill.room_id IS '水电费账单实体  @author BaSui @date 2025-10-17';
COMMENT ON COLUMN dorm_utility_bill.billing_month IS 'billingMonth';
COMMENT ON COLUMN dorm_utility_bill.utility_type IS 'utilityType';
COMMENT ON COLUMN dorm_utility_bill.usage IS 'usage';
COMMENT ON COLUMN dorm_utility_bill.unit_price IS 'unitPrice';
COMMENT ON COLUMN dorm_utility_bill.total_amount IS 'totalAmount';
COMMENT ON COLUMN dorm_utility_bill.status IS 'status';
COMMENT ON COLUMN dorm_utility_bill.payment_time IS 'paymentTime';
COMMENT ON COLUMN dorm_utility_bill.payment_method IS 'paymentMethod';
COMMENT ON COLUMN dorm_utility_bill.remark IS 'remark';

CREATE INDEX IF NOT EXISTS idx_dorm_utility_bill_utility_type ON dorm_utility_bill(utility_type);
CREATE INDEX IF NOT EXISTS idx_dorm_utility_bill_status ON dorm_utility_bill(status);

-- 水电费抄表记录实体 (DormUtilityReading)
CREATE TABLE IF NOT EXISTS dorm_utility_reading (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    room_id BIGINT,
    reading_date DATE,
    utility_type INT,
    current_reading NUMERIC(19,2),
    previous_reading NUMERIC(19,2),
    usage NUMERIC(19,2),
    reader_id BIGINT,
    reader_name VARCHAR(255),
    remark VARCHAR(255)
);

COMMENT ON TABLE dorm_utility_reading IS '水电费抄表记录实体';
COMMENT ON COLUMN dorm_utility_reading.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN dorm_utility_reading.create_time IS '创建时间';
COMMENT ON COLUMN dorm_utility_reading.update_time IS '更新时间';
COMMENT ON COLUMN dorm_utility_reading.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN dorm_utility_reading.room_id IS '水电费抄表记录实体  @author BaSui @date 2025-10-17';
COMMENT ON COLUMN dorm_utility_reading.reading_date IS 'readingDate';
COMMENT ON COLUMN dorm_utility_reading.utility_type IS 'utilityType';
COMMENT ON COLUMN dorm_utility_reading.current_reading IS 'currentReading';
COMMENT ON COLUMN dorm_utility_reading.previous_reading IS 'previousReading';
COMMENT ON COLUMN dorm_utility_reading.usage IS 'usage';
COMMENT ON COLUMN dorm_utility_reading.reader_id IS 'readerId';
COMMENT ON COLUMN dorm_utility_reading.reader_name IS 'readerName';
COMMENT ON COLUMN dorm_utility_reading.remark IS 'remark';

CREATE INDEX IF NOT EXISTS idx_dorm_utility_reading_utility_type ON dorm_utility_reading(utility_type);

-- 宿舍来访登记实体 (DormVisit)
CREATE TABLE IF NOT EXISTS dorm_visit (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    visit_no VARCHAR(255),
    visitor_name VARCHAR(255),
    visitor_phone VARCHAR(255),
    visitor_id_card VARCHAR(255),
    visitor_gender INT,
    visit_reason VARCHAR(255),
    target_student_id BIGINT,
    target_student_name VARCHAR(255),
    target_student_no VARCHAR(255),
    building_id BIGINT,
    building_name VARCHAR(255),
    room_id BIGINT,
    room_number VARCHAR(255),
    visit_date DATE,
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    visit_status INT,
    companion_count INT,
    approved_by VARCHAR(255),
    approve_time TIMESTAMP,
    remark VARCHAR(255)
);

COMMENT ON TABLE dorm_visit IS '宿舍来访登记实体';
COMMENT ON COLUMN dorm_visit.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN dorm_visit.create_time IS '创建时间';
COMMENT ON COLUMN dorm_visit.update_time IS '更新时间';
COMMENT ON COLUMN dorm_visit.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN dorm_visit.visit_no IS '来访单号';
COMMENT ON COLUMN dorm_visit.visitor_name IS '访客姓名';
COMMENT ON COLUMN dorm_visit.visitor_phone IS '访客电话';
COMMENT ON COLUMN dorm_visit.visitor_id_card IS '访客身份证号';
COMMENT ON COLUMN dorm_visit.visitor_gender IS '访客性别（1-男，2-女）';
COMMENT ON COLUMN dorm_visit.visit_reason IS '来访事由';
COMMENT ON COLUMN dorm_visit.target_student_id IS '被访学生ID';
COMMENT ON COLUMN dorm_visit.target_student_name IS '被访学生姓名';
COMMENT ON COLUMN dorm_visit.target_student_no IS '被访学生学号';
COMMENT ON COLUMN dorm_visit.building_id IS '楼栋ID';
COMMENT ON COLUMN dorm_visit.building_name IS '楼栋名称（冗余）';
COMMENT ON COLUMN dorm_visit.room_id IS '房间ID';
COMMENT ON COLUMN dorm_visit.room_number IS '房间号';
COMMENT ON COLUMN dorm_visit.visit_date IS '来访日期';
COMMENT ON COLUMN dorm_visit.start_time IS '进入时间';
COMMENT ON COLUMN dorm_visit.end_time IS '离开时间';
COMMENT ON COLUMN dorm_visit.visit_status IS '来访状态（1-进行中，2-已结束，3-已取消）';
COMMENT ON COLUMN dorm_visit.companion_count IS '陪同人数';
COMMENT ON COLUMN dorm_visit.approved_by IS '审批人';
COMMENT ON COLUMN dorm_visit.approve_time IS '审批时间';
COMMENT ON COLUMN dorm_visit.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_dorm_visit_target_student_id ON dorm_visit(target_student_id);
CREATE INDEX IF NOT EXISTS idx_dorm_visit_visit_status ON dorm_visit(visit_status);

-- 访客黑名单实体 (DormVisitorBlacklist)
CREATE TABLE IF NOT EXISTS dorm_visitor_blacklist (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    id_card VARCHAR(255),
    phone VARCHAR(255),
    visitor_name VARCHAR(255),
    blacklist_reason VARCHAR(255),
    blacklist_status INT,
    blacklist_date DATE,
    expiry_date DATE,
    last_visit_time TIMESTAMP,
    violation_count INT,
    remark VARCHAR(255)
);

COMMENT ON TABLE dorm_visitor_blacklist IS '访客黑名单实体';
COMMENT ON COLUMN dorm_visitor_blacklist.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN dorm_visitor_blacklist.create_time IS '创建时间';
COMMENT ON COLUMN dorm_visitor_blacklist.update_time IS '更新时间';
COMMENT ON COLUMN dorm_visitor_blacklist.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN dorm_visitor_blacklist.id_card IS '身份证号（唯一标识）';
COMMENT ON COLUMN dorm_visitor_blacklist.phone IS '手机号';
COMMENT ON COLUMN dorm_visitor_blacklist.visitor_name IS '访客姓名';
COMMENT ON COLUMN dorm_visitor_blacklist.blacklist_reason IS '拉黑原因（如：多次违规、安全隐患）';
COMMENT ON COLUMN dorm_visitor_blacklist.blacklist_status IS '黑名单状态（1-启用，2-禁用）';
COMMENT ON COLUMN dorm_visitor_blacklist.blacklist_date IS '拉黑日期';
COMMENT ON COLUMN dorm_visitor_blacklist.expiry_date IS '到期日期（为空表示永久）';
COMMENT ON COLUMN dorm_visitor_blacklist.last_visit_time IS '最后一次来访时间';
COMMENT ON COLUMN dorm_visitor_blacklist.violation_count IS '违规次数';
COMMENT ON COLUMN dorm_visitor_blacklist.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_dorm_visitor_blacklist_blacklist_status ON dorm_visitor_blacklist(blacklist_status);
