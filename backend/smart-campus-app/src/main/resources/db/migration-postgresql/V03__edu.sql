-- ==========================================
-- V03  Edu
-- 作者: BaSui (自动生成)
-- 日期: 2025-10-24
-- 说明: 共36张表
-- ==========================================

-- 教室设备实体 (ClassroomEquipment)
CREATE TABLE IF NOT EXISTS classroom_equipment (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    classroom_id BIGINT,
    type TEXT,
    model VARCHAR(255),
    quantity INT,
    status TEXT,
    purchase_date DATE
);

COMMENT ON TABLE classroom_equipment IS '教室设备实体';
COMMENT ON COLUMN classroom_equipment.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN classroom_equipment.create_time IS '创建时间';
COMMENT ON COLUMN classroom_equipment.update_time IS '更新时间';
COMMENT ON COLUMN classroom_equipment.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN classroom_equipment.classroom_id IS '教室ID';
COMMENT ON COLUMN classroom_equipment.type IS '设备类型';
COMMENT ON COLUMN classroom_equipment.model IS '设备型号';
COMMENT ON COLUMN classroom_equipment.quantity IS '数量';
COMMENT ON COLUMN classroom_equipment.status IS '状态';
COMMENT ON COLUMN classroom_equipment.purchase_date IS '购买日期';

CREATE INDEX IF NOT EXISTS idx_classroom_equipment_type ON classroom_equipment(type);
CREATE INDEX IF NOT EXISTS idx_classroom_equipment_status ON classroom_equipment(status);

-- 调停课记录实体 (CourseAdjustmentRecord)
CREATE TABLE IF NOT EXISTS course_adjustment_record (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    schedule_id BIGINT,
    type TEXT,
    original_start_time TIMESTAMP,
    original_end_time TIMESTAMP,
    new_start_time TIMESTAMP,
    new_end_time TIMESTAMP,
    original_classroom_id BIGINT,
    new_classroom_id BIGINT,
    reason VARCHAR(255),
    status TEXT,
    apply_time TIMESTAMP,
    apply_user_id BIGINT,
    approval_time TIMESTAMP,
    approval_user_id BIGINT,
    approval_comment VARCHAR(255)
);

COMMENT ON TABLE course_adjustment_record IS '调停课记录实体';
COMMENT ON COLUMN course_adjustment_record.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN course_adjustment_record.create_time IS '创建时间';
COMMENT ON COLUMN course_adjustment_record.update_time IS '更新时间';
COMMENT ON COLUMN course_adjustment_record.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN course_adjustment_record.schedule_id IS '课程安排ID';
COMMENT ON COLUMN course_adjustment_record.type IS '类型：调课/停课';
COMMENT ON COLUMN course_adjustment_record.original_start_time IS '原开始时间';
COMMENT ON COLUMN course_adjustment_record.original_end_time IS '原结束时间';
COMMENT ON COLUMN course_adjustment_record.new_start_time IS '新开始时间';
COMMENT ON COLUMN course_adjustment_record.new_end_time IS '新结束时间';
COMMENT ON COLUMN course_adjustment_record.original_classroom_id IS '原教室ID';
COMMENT ON COLUMN course_adjustment_record.new_classroom_id IS '新教室ID';
COMMENT ON COLUMN course_adjustment_record.reason IS '调停课原因';
COMMENT ON COLUMN course_adjustment_record.status IS '状态';
COMMENT ON COLUMN course_adjustment_record.apply_time IS '申请时间';
COMMENT ON COLUMN course_adjustment_record.apply_user_id IS '申请人ID';
COMMENT ON COLUMN course_adjustment_record.approval_time IS '审批时间';
COMMENT ON COLUMN course_adjustment_record.approval_user_id IS '审批人ID';
COMMENT ON COLUMN course_adjustment_record.approval_comment IS '审批意见';

CREATE INDEX IF NOT EXISTS idx_course_adjustment_record_type ON course_adjustment_record(type);
CREATE INDEX IF NOT EXISTS idx_course_adjustment_record_status ON course_adjustment_record(status);
CREATE INDEX IF NOT EXISTS idx_course_adjustment_record_apply_user_id ON course_adjustment_record(apply_user_id);
CREATE INDEX IF NOT EXISTS idx_course_adjustment_record_approval_user_id ON course_adjustment_record(approval_user_id);

-- 审批人配置实体类 (ApproverConfig)
CREATE TABLE IF NOT EXISTS edu_approver_config (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    user_id BIGINT,
    approval_level INT,
    scope_type VARCHAR(255),
    scope_value VARCHAR(255),
    is_active INT,
    created_by BIGINT,
    created_time TIMESTAMP,
    updated_by BIGINT,
    updated_time TIMESTAMP,
    remark VARCHAR(255)
);

COMMENT ON TABLE edu_approver_config IS '审批人配置实体类';
COMMENT ON COLUMN edu_approver_config.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN edu_approver_config.create_time IS '创建时间';
COMMENT ON COLUMN edu_approver_config.update_time IS '更新时间';
COMMENT ON COLUMN edu_approver_config.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN edu_approver_config.user_id IS '审批人用户ID';
COMMENT ON COLUMN edu_approver_config.approval_level IS '审批级别 1 = 系主任（一级审批） 2 = 教务处（二级审批）';
COMMENT ON COLUMN edu_approver_config.scope_type IS '权限范围类型 DEPARTMENT = 按部门审批 MAJOR = 按专业审批 ALL = 全部权限';
COMMENT ON COLUMN edu_approver_config.scope_value IS '范围值 - scopeType=DEPARTMENT时，存储部门ID - scopeType=MAJOR时，存储专业ID - scopeType=ALL时，为NULL';
COMMENT ON COLUMN edu_approver_config.is_active IS '是否启用 0 = 禁用 1 = 启用';
COMMENT ON COLUMN edu_approver_config.created_by IS '创建人ID';
COMMENT ON COLUMN edu_approver_config.created_time IS '创建时间';
COMMENT ON COLUMN edu_approver_config.updated_by IS '更新人ID';
COMMENT ON COLUMN edu_approver_config.updated_time IS '更新时间';
COMMENT ON COLUMN edu_approver_config.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_edu_approver_config_user_id ON edu_approver_config(user_id);
CREATE INDEX IF NOT EXISTS idx_edu_approver_config_scope_type ON edu_approver_config(scope_type);

-- 班级实体类 (Class)
CREATE TABLE IF NOT EXISTS edu_class (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    class_name VARCHAR(255),
    class_code VARCHAR(255),
    major_id BIGINT,
    grade INT,
    advisor_id BIGINT,
    student_count INT,
    max_capacity INT,
    classroom VARCHAR(255),
    status INT,
    sort_order INT,
    remark VARCHAR(255)
);

COMMENT ON TABLE edu_class IS '班级实体类';
COMMENT ON COLUMN edu_class.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN edu_class.create_time IS '创建时间';
COMMENT ON COLUMN edu_class.update_time IS '更新时间';
COMMENT ON COLUMN edu_class.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN edu_class.class_name IS '班级名称（如：计算机2021级1班）';
COMMENT ON COLUMN edu_class.class_code IS '班级编码（唯一标识，如：CS2021-01）';
COMMENT ON COLUMN edu_class.major_id IS '所属专业ID（外键关联edu_major）';
COMMENT ON COLUMN edu_class.grade IS '年级（如：2021、2022）';
COMMENT ON COLUMN edu_class.advisor_id IS '班主任ID（外键关联sys_user）';
COMMENT ON COLUMN edu_class.student_count IS '学生人数（实时统计）';
COMMENT ON COLUMN edu_class.max_capacity IS '班级容量上限';
COMMENT ON COLUMN edu_class.classroom IS '固定教室（如：教学楼A-301）';
COMMENT ON COLUMN edu_class.status IS '状态（1-正常，0-停用）';
COMMENT ON COLUMN edu_class.sort_order IS '排序号（数字越小越靠前）';
COMMENT ON COLUMN edu_class.remark IS '备注信息';

CREATE INDEX IF NOT EXISTS idx_edu_class_status ON edu_class(status);

-- 教室实体 (Classroom)
CREATE TABLE IF NOT EXISTS edu_classroom (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    name VARCHAR(255),
    building VARCHAR(255),
    floor INT,
    capacity INT,
    type INT,
    facilities VARCHAR(255),
    status INT,
    available_time VARCHAR(255),
    unavailable_periods VARCHAR(255),
    priority INT,
    usage_rate TEXT,
    remark VARCHAR(255)
);

COMMENT ON TABLE edu_classroom IS '教室实体';
COMMENT ON COLUMN edu_classroom.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN edu_classroom.create_time IS '创建时间';
COMMENT ON COLUMN edu_classroom.update_time IS '更新时间';
COMMENT ON COLUMN edu_classroom.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN edu_classroom.name IS '教室名称（如：A101）';
COMMENT ON COLUMN edu_classroom.building IS '所在楼栋（如：教学楼A栋）';
COMMENT ON COLUMN edu_classroom.floor IS '楼层';
COMMENT ON COLUMN edu_classroom.capacity IS '容量（座位数）';
COMMENT ON COLUMN edu_classroom.type IS '教室类型（1-普通教室，2-多媒体教室，3-实验室，4-阶梯教室）';
COMMENT ON COLUMN edu_classroom.facilities IS '设施设备（JSON格式存储，如：{"投影仪": true, "空调": true}）';
COMMENT ON COLUMN edu_classroom.status IS '状态（0-停用，1-启用）';
COMMENT ON COLUMN edu_classroom.available_time IS '可用时间（JSON格式，如：{"monday": ["1-2", "3-4"], "tuesday": ["5-6"]}）';
COMMENT ON COLUMN edu_classroom.unavailable_periods IS '不可用时间段（JSON格式，如：[{"date": "2025-10-15", "periods": ["1-2"]}]）';
COMMENT ON COLUMN edu_classroom.priority IS '教室优先级（1-10，越大越优先分配）';
COMMENT ON COLUMN edu_classroom.usage_rate IS '教室利用率（%，0.00-100.00）';
COMMENT ON COLUMN edu_classroom.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_edu_classroom_type ON edu_classroom(type);
CREATE INDEX IF NOT EXISTS idx_edu_classroom_status ON edu_classroom(status);

-- 教室预约实体 (ClassroomReservation)
CREATE TABLE IF NOT EXISTS edu_classroom_reservation (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    classroom_id BIGINT,
    reservation_date DATE,
    period_start INT,
    period_end INT,
    purpose VARCHAR(255),
    activity_name VARCHAR(255),
    participant_count INT,
    contact_person VARCHAR(255),
    contact_phone VARCHAR(255),
    apply_by BIGINT,
    apply_time TIMESTAMP,
    status INT,
    approve_by BIGINT,
    approve_time TIMESTAMP,
    approve_remark VARCHAR(255),
    actual_start_time TIMESTAMP,
    actual_end_time TIMESTAMP,
    feedback VARCHAR(255),
    remark VARCHAR(255)
);

COMMENT ON TABLE edu_classroom_reservation IS '教室预约实体';
COMMENT ON COLUMN edu_classroom_reservation.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN edu_classroom_reservation.create_time IS '创建时间';
COMMENT ON COLUMN edu_classroom_reservation.update_time IS '更新时间';
COMMENT ON COLUMN edu_classroom_reservation.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN edu_classroom_reservation.classroom_id IS '教室ID（外键关联edu_classroom）';
COMMENT ON COLUMN edu_classroom_reservation.reservation_date IS '预约日期';
COMMENT ON COLUMN edu_classroom_reservation.period_start IS '开始节次（1-12）';
COMMENT ON COLUMN edu_classroom_reservation.period_end IS '结束节次（1-12）';
COMMENT ON COLUMN edu_classroom_reservation.purpose IS '使用目的';
COMMENT ON COLUMN edu_classroom_reservation.activity_name IS '活动名称';
COMMENT ON COLUMN edu_classroom_reservation.participant_count IS '参与人数';
COMMENT ON COLUMN edu_classroom_reservation.contact_person IS '联系人';
COMMENT ON COLUMN edu_classroom_reservation.contact_phone IS '联系电话';
COMMENT ON COLUMN edu_classroom_reservation.apply_by IS '申请人ID';
COMMENT ON COLUMN edu_classroom_reservation.apply_time IS '申请时间';
COMMENT ON COLUMN edu_classroom_reservation.status IS '状态（0-待审批，1-已通过，2-已拒绝，3-已取消，4-已完成）';
COMMENT ON COLUMN edu_classroom_reservation.approve_by IS '审批人ID';
COMMENT ON COLUMN edu_classroom_reservation.approve_time IS '审批时间';
COMMENT ON COLUMN edu_classroom_reservation.approve_remark IS '审批意见';
COMMENT ON COLUMN edu_classroom_reservation.actual_start_time IS '实际开始时间';
COMMENT ON COLUMN edu_classroom_reservation.actual_end_time IS '实际结束时间';
COMMENT ON COLUMN edu_classroom_reservation.feedback IS '使用反馈';
COMMENT ON COLUMN edu_classroom_reservation.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_edu_classroom_reservation_status ON edu_classroom_reservation(status);

-- 课程实体 (Course)
CREATE TABLE IF NOT EXISTS edu_course (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    course_name VARCHAR(255),
    course_code VARCHAR(255),
    teacher_id BIGINT,
    credit INT,
    total_hours INT,
    semester VARCHAR(255),
    capacity INT,
    enrolled INT,
    status INT,
    description VARCHAR(255),
    remark VARCHAR(255),
    enroll_start_time TIMESTAMP,
    enroll_end_time TIMESTAMP,
    drop_end_time TIMESTAMP,
    version INT,
    course_type VARCHAR(255),
    course_level VARCHAR(255)
);

COMMENT ON TABLE edu_course IS '课程实体';
COMMENT ON COLUMN edu_course.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN edu_course.create_time IS '创建时间';
COMMENT ON COLUMN edu_course.update_time IS '更新时间';
COMMENT ON COLUMN edu_course.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN edu_course.course_name IS '课程名称';
COMMENT ON COLUMN edu_course.course_code IS '课程编码（唯一标识）';
COMMENT ON COLUMN edu_course.teacher_id IS '授课教师ID';
COMMENT ON COLUMN edu_course.credit IS '学分';
COMMENT ON COLUMN edu_course.total_hours IS '总学时';
COMMENT ON COLUMN edu_course.semester IS '学期（如 "2025-1" 表示2025年第1学期）';
COMMENT ON COLUMN edu_course.capacity IS '课程容量（最大选课人数）';
COMMENT ON COLUMN edu_course.enrolled IS '已选人数';
COMMENT ON COLUMN edu_course.status IS '课程状态（0-未开课，1-开课中，2-已结课）';
COMMENT ON COLUMN edu_course.description IS '课程简介';
COMMENT ON COLUMN edu_course.remark IS '备注';
COMMENT ON COLUMN edu_course.enroll_start_time IS '选课开始时间（NULL表示不限制）';
COMMENT ON COLUMN edu_course.enroll_end_time IS '选课结束时间（NULL表示不限制）';
COMMENT ON COLUMN edu_course.drop_end_time IS '退课截止时间（NULL表示不限制）';
COMMENT ON COLUMN edu_course.version IS '版本号（乐观锁，用于并发控制）';
COMMENT ON COLUMN edu_course.course_type IS '课程类型（THEORY-理论课/LAB-实验课/PRACTICE-实习课）';
COMMENT ON COLUMN edu_course.course_level IS '课程难度（BASIC-基础课/MAJOR-专业课/CORE-核心课）';

CREATE INDEX IF NOT EXISTS idx_edu_course_teacher_id ON edu_course(teacher_id);
CREATE INDEX IF NOT EXISTS idx_edu_course_status ON edu_course(status);
CREATE INDEX IF NOT EXISTS idx_edu_course_course_type ON edu_course(course_type);

-- 课程分类实体 (CourseCategory)
CREATE TABLE IF NOT EXISTS edu_course_category (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    course_id BIGINT,
    major_id BIGINT,
    category_type VARCHAR(255),
    is_required BOOLEAN,
    credits NUMERIC(19,2),
    remark VARCHAR(255)
);

COMMENT ON TABLE edu_course_category IS '课程分类实体';
COMMENT ON COLUMN edu_course_category.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN edu_course_category.create_time IS '创建时间';
COMMENT ON COLUMN edu_course_category.update_time IS '更新时间';
COMMENT ON COLUMN edu_course_category.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN edu_course_category.course_id IS '课程ID';
COMMENT ON COLUMN edu_course_category.major_id IS '专业ID（NULL表示全专业通用）';
COMMENT ON COLUMN edu_course_category.category_type IS '课程类型 PUBLIC_REQUIRED - 公共必修 MAJOR_REQUIRED - 专业必修 PUBLIC_ELECTIVE - 公共选修 MAJOR_ELECTIVE - 专业选修 PRACTICE - 实践';
COMMENT ON COLUMN edu_course_category.is_required IS '是否必修';
COMMENT ON COLUMN edu_course_category.credits IS '学分';
COMMENT ON COLUMN edu_course_category.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_edu_course_category_category_type ON edu_course_category(category_type);

-- 课程开设规则实体 (CourseOfferingRule)
CREATE TABLE IF NOT EXISTS edu_course_offering_rule (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    course_id BIGINT,
    target_major_ids VARCHAR(255),
    target_grades VARCHAR(255),
    prerequisite_course_ids VARCHAR(255),
    prerequisite_logic INT,
    max_students_per_semester INT,
    min_credits_required INT,
    exclude_course_ids VARCHAR(255),
    special_conditions VARCHAR(255)
);

COMMENT ON TABLE edu_course_offering_rule IS '课程开设规则实体';
COMMENT ON COLUMN edu_course_offering_rule.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN edu_course_offering_rule.create_time IS '创建时间';
COMMENT ON COLUMN edu_course_offering_rule.update_time IS '更新时间';
COMMENT ON COLUMN edu_course_offering_rule.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN edu_course_offering_rule.course_id IS '课程ID';
COMMENT ON COLUMN edu_course_offering_rule.target_major_ids IS '适用专业ID列表（JSON数组，如"[1,2,3]"，NULL表示不限专业）';
COMMENT ON COLUMN edu_course_offering_rule.target_grades IS '适用年级列表（JSON数组，如"[1,2]"，NULL表示不限年级）';
COMMENT ON COLUMN edu_course_offering_rule.prerequisite_course_ids IS '前置课程ID列表（JSON数组，如"[10,20]"）';
COMMENT ON COLUMN edu_course_offering_rule.prerequisite_logic IS '前置课程逻辑（0-全部通过，1-任意一门通过）';
COMMENT ON COLUMN edu_course_offering_rule.max_students_per_semester IS '每学期选课人数上限';
COMMENT ON COLUMN edu_course_offering_rule.min_credits_required IS '选课所需最低学分';
COMMENT ON COLUMN edu_course_offering_rule.exclude_course_ids IS '互斥课程ID列表（JSON数组，如"[30,40]"，表示已选这些课程的学生不能再选本课程）';
COMMENT ON COLUMN edu_course_offering_rule.special_conditions IS '特殊条件（JSON格式，扩展字段）';

-- 课程时间表实体 (CourseSchedule)
CREATE TABLE IF NOT EXISTS edu_course_schedule (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    course_id BIGINT,
    semester VARCHAR(255),
    teacher_id BIGINT,
    week_day INT,
    start_week INT,
    end_week INT,
    start_time TIME,
    end_time TIME,
    classroom_id BIGINT,
    classroom VARCHAR(255),
    building VARCHAR(255),
    remark VARCHAR(255)
);

COMMENT ON TABLE edu_course_schedule IS '课程时间表实体';
COMMENT ON COLUMN edu_course_schedule.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN edu_course_schedule.create_time IS '创建时间';
COMMENT ON COLUMN edu_course_schedule.update_time IS '更新时间';
COMMENT ON COLUMN edu_course_schedule.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN edu_course_schedule.course_id IS '课程ID（外键关联edu_course）';
COMMENT ON COLUMN edu_course_schedule.semester IS '学期（如：2025-1表示2025年第1学期）';
COMMENT ON COLUMN edu_course_schedule.teacher_id IS '授课教师ID（用于权限控制和成绩录入验证）';
COMMENT ON COLUMN edu_course_schedule.week_day IS '星期几（1-7，1表示周一，7表示周日）';
COMMENT ON COLUMN edu_course_schedule.start_week IS '开始周次（第几周开始上课，默认第1周）';
COMMENT ON COLUMN edu_course_schedule.end_week IS '结束周次（第几周结束，默认第18周）';
COMMENT ON COLUMN edu_course_schedule.start_time IS '开始时间（如：08:00）';
COMMENT ON COLUMN edu_course_schedule.end_time IS '结束时间（如：09:40）';
COMMENT ON COLUMN edu_course_schedule.classroom_id IS '教室ID（外键关联edu_classroom，可为空）';
COMMENT ON COLUMN edu_course_schedule.classroom IS '教室名称（如：A101）';
COMMENT ON COLUMN edu_course_schedule.building IS '教学楼（如：教学楼A栋）';
COMMENT ON COLUMN edu_course_schedule.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_edu_course_schedule_teacher_id ON edu_course_schedule(teacher_id);

-- 选课记录实体 (Enrollment)
CREATE TABLE IF NOT EXISTS edu_enrollment (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    course_id BIGINT,
    student_id BIGINT,
    semester VARCHAR(255),
    status INT,
    enroll_time TIMESTAMP,
    withdraw_time TIMESTAMP,
    remark VARCHAR(255)
);

COMMENT ON TABLE edu_enrollment IS '选课记录实体';
COMMENT ON COLUMN edu_enrollment.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN edu_enrollment.create_time IS '创建时间';
COMMENT ON COLUMN edu_enrollment.update_time IS '更新时间';
COMMENT ON COLUMN edu_enrollment.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN edu_enrollment.course_id IS '课程ID';
COMMENT ON COLUMN edu_enrollment.student_id IS '学生ID';
COMMENT ON COLUMN edu_enrollment.semester IS '学期（如 "2025-1"）';
COMMENT ON COLUMN edu_enrollment.status IS '选课状态（0-待审核，1-已选中，2-已退选）';
COMMENT ON COLUMN edu_enrollment.enroll_time IS '选课时间';
COMMENT ON COLUMN edu_enrollment.withdraw_time IS '退选时间';
COMMENT ON COLUMN edu_enrollment.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_edu_enrollment_student_id ON edu_enrollment(student_id);
CREATE INDEX IF NOT EXISTS idx_edu_enrollment_status ON edu_enrollment(status);

-- 选课约束配置实体 (EnrollmentConstraint)
CREATE TABLE IF NOT EXISTS edu_enrollment_constraint (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    constraint_name VARCHAR(255),
    constraint_type INT,
    grade INT,
    max_credits_per_semester INT,
    max_courses_per_semester INT,
    allow_time_conflict BOOLEAN,
    check_tuition_payment BOOLEAN,
    is_active BOOLEAN
);

COMMENT ON TABLE edu_enrollment_constraint IS '选课约束配置实体';
COMMENT ON COLUMN edu_enrollment_constraint.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN edu_enrollment_constraint.create_time IS '创建时间';
COMMENT ON COLUMN edu_enrollment_constraint.update_time IS '更新时间';
COMMENT ON COLUMN edu_enrollment_constraint.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN edu_enrollment_constraint.constraint_name IS '约束名称';
COMMENT ON COLUMN edu_enrollment_constraint.constraint_type IS '约束类型（1-学分上限，2-课程数量上限，3-时间冲突检测）';
COMMENT ON COLUMN edu_enrollment_constraint.grade IS '适用年级（NULL表示全部年级）';
COMMENT ON COLUMN edu_enrollment_constraint.max_credits_per_semester IS '每学期最多选课学分';
COMMENT ON COLUMN edu_enrollment_constraint.max_courses_per_semester IS '每学期最多选课门数';
COMMENT ON COLUMN edu_enrollment_constraint.allow_time_conflict IS '是否允许时间冲突（false-不允许，true-允许）';
COMMENT ON COLUMN edu_enrollment_constraint.check_tuition_payment IS '是否检查学费缴纳（false-不检查，true-检查）';
COMMENT ON COLUMN edu_enrollment_constraint.is_active IS '是否启用';

CREATE INDEX IF NOT EXISTS idx_edu_enrollment_constraint_constraint_type ON edu_enrollment_constraint(constraint_type);

-- 选课策略配置实体 (EnrollmentStrategyConfig)
CREATE TABLE IF NOT EXISTS edu_enrollment_strategy_config (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    course_id BIGINT,
    strategy_type VARCHAR(255),
    strategy_config VARCHAR(255),
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    enabled BOOLEAN,
    remark VARCHAR(255)
);

COMMENT ON TABLE edu_enrollment_strategy_config IS '选课策略配置实体';
COMMENT ON COLUMN edu_enrollment_strategy_config.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN edu_enrollment_strategy_config.create_time IS '创建时间';
COMMENT ON COLUMN edu_enrollment_strategy_config.update_time IS '更新时间';
COMMENT ON COLUMN edu_enrollment_strategy_config.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN edu_enrollment_strategy_config.course_id IS '课程ID（为NULL表示全局默认策略）';
COMMENT ON COLUMN edu_enrollment_strategy_config.strategy_type IS '策略类型（priority-优先级，lottery-抽签，fcfs-先到先得，mixed-混合）';
COMMENT ON COLUMN edu_enrollment_strategy_config.strategy_config IS '策略配置（JSON格式，存储策略特定的配置参数）  优先级策略示例： { "priorityRules": [ {"type": "grade", "order": "desc", "weight": 3}, {"type": "credits", "order": "asc", "weight": 2}, {"type": "gpa", "order": "desc", "weight": 1} ] }  抽签策略示例： { "winRate": 0.8, "waitlistEnabled": true }  混合策略示例： { "phases": [ {"strategy": "priority", "startTime": "2025-10-20 08:00:00", "endTime": "2025-10-22 18:00:00"}, {"strategy": "lottery", "startTime": "2025-10-22 18:00:01", "endTime": "2025-10-24 18:00:00"}, {"strategy": "fcfs", "startTime": "2025-10-24 18:00:01", "endTime": "2025-10-31 23:59:59"} ] }';
COMMENT ON COLUMN edu_enrollment_strategy_config.start_time IS '开始时间';
COMMENT ON COLUMN edu_enrollment_strategy_config.end_time IS '结束时间';
COMMENT ON COLUMN edu_enrollment_strategy_config.enabled IS '是否启用';
COMMENT ON COLUMN edu_enrollment_strategy_config.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_edu_enrollment_strategy_config_strategy_type ON edu_enrollment_strategy_config(strategy_type);

-- 考试实体 (Exam)
CREATE TABLE IF NOT EXISTS edu_exam (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    exam_name VARCHAR(255),
    course_id BIGINT,
    exam_type INT,
    exam_time TIMESTAMP,
    duration INT,
    exam_room VARCHAR(255),
    invigilators VARCHAR(255),
    status INT,
    required_equipment VARCHAR(255),
    requires_special_setup INT,
    remark VARCHAR(255)
);

COMMENT ON TABLE edu_exam IS '考试实体';
COMMENT ON COLUMN edu_exam.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN edu_exam.create_time IS '创建时间';
COMMENT ON COLUMN edu_exam.update_time IS '更新时间';
COMMENT ON COLUMN edu_exam.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN edu_exam.exam_name IS '考试名称';
COMMENT ON COLUMN edu_exam.course_id IS '课程ID';
COMMENT ON COLUMN edu_exam.exam_type IS '考试类型（1-期中考试，2-期末考试，3-补考，4-重修考试）';
COMMENT ON COLUMN edu_exam.exam_time IS '考试时间';
COMMENT ON COLUMN edu_exam.duration IS '考试时长（分钟）';
COMMENT ON COLUMN edu_exam.exam_room IS '考场';
COMMENT ON COLUMN edu_exam.invigilators IS '监考老师ID列表（JSON数组）';
COMMENT ON COLUMN edu_exam.status IS '考试状态（0-未开始，1-进行中，2-已结束，3-已取消）';
COMMENT ON COLUMN edu_exam.required_equipment IS '所需设备（JSON数组，如 ["PROJECTOR", "SOUND_SYSTEM", "COMPUTER"]） 用于智能排考时匹配合适的教室';
COMMENT ON COLUMN edu_exam.requires_special_setup IS '是否需要特殊布置（0-否，1-是）';
COMMENT ON COLUMN edu_exam.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_edu_exam_exam_type ON edu_exam(exam_type);
CREATE INDEX IF NOT EXISTS idx_edu_exam_status ON edu_exam(status);

-- 考试排期实体 (ExamSchedule)
CREATE TABLE IF NOT EXISTS edu_exam_schedule (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    exam_id BIGINT,
    semester VARCHAR(255),
    exam_date_time TIMESTAMP,
    exam_date DATE,
    start_time TIME,
    end_time TIME,
    classroom_id BIGINT,
    classroom_name VARCHAR(255),
    invigilators VARCHAR(255),
    status INT,
    student_count INT,
    classroom_capacity INT,
    algorithm_version VARCHAR(255),
    scheduled_at TIMESTAMP,
    fitness_score DOUBLE PRECISION,
    remark VARCHAR(255)
);

COMMENT ON TABLE edu_exam_schedule IS '考试排期实体';
COMMENT ON COLUMN edu_exam_schedule.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN edu_exam_schedule.create_time IS '创建时间';
COMMENT ON COLUMN edu_exam_schedule.update_time IS '更新时间';
COMMENT ON COLUMN edu_exam_schedule.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN edu_exam_schedule.exam_id IS '考试ID';
COMMENT ON COLUMN edu_exam_schedule.semester IS '学期（如 "2025-1"）';
COMMENT ON COLUMN edu_exam_schedule.exam_date_time IS '考试日期时间';
COMMENT ON COLUMN edu_exam_schedule.exam_date IS '考试日期（从 examDateTime 提取）';
COMMENT ON COLUMN edu_exam_schedule.start_time IS '开始时间（从 examDateTime 提取）';
COMMENT ON COLUMN edu_exam_schedule.end_time IS '结束时间（根据考试时长计算）';
COMMENT ON COLUMN edu_exam_schedule.classroom_id IS '考场ID（教室ID）';
COMMENT ON COLUMN edu_exam_schedule.classroom_name IS '考场名称（冗余字段）';
COMMENT ON COLUMN edu_exam_schedule.invigilators IS '监考教师ID列表（JSON数组，如 "[1,2]"）';
COMMENT ON COLUMN edu_exam_schedule.status IS '考试状态（0-未开始，1-进行中，2-已结束，3-已取消）';
COMMENT ON COLUMN edu_exam_schedule.student_count IS '考生人数';
COMMENT ON COLUMN edu_exam_schedule.classroom_capacity IS '教室容量';
COMMENT ON COLUMN edu_exam_schedule.algorithm_version IS '排考算法版本（如 "GA-v1.0"）';
COMMENT ON COLUMN edu_exam_schedule.scheduled_at IS '排考时间';
COMMENT ON COLUMN edu_exam_schedule.fitness_score IS '适应度分数';
COMMENT ON COLUMN edu_exam_schedule.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_edu_exam_schedule_status ON edu_exam_schedule(status);

-- 毕业审核记录实体 (GraduationAudit)
CREATE TABLE IF NOT EXISTS edu_graduation_audit (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    student_id BIGINT,
    audit_type INT,
    audit_result INT,
    audit_status INT,
    total_credits_check BOOLEAN,
    required_credits_check BOOLEAN,
    elective_credits_check BOOLEAN,
    gpa_check BOOLEAN,
    required_courses_check BOOLEAN,
    failed_courses_check BOOLEAN,
    audit_comment VARCHAR(255),
    improvement_suggestions VARCHAR(255),
    auditor_id BIGINT,
    auditor_name VARCHAR(255),
    audit_time TIMESTAMP,
    remark VARCHAR(255)
);

COMMENT ON TABLE edu_graduation_audit IS '毕业审核记录实体';
COMMENT ON COLUMN edu_graduation_audit.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN edu_graduation_audit.create_time IS '创建时间';
COMMENT ON COLUMN edu_graduation_audit.update_time IS '更新时间';
COMMENT ON COLUMN edu_graduation_audit.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN edu_graduation_audit.student_id IS '学生ID';
COMMENT ON COLUMN edu_graduation_audit.audit_type IS '审核类型（1-系统自动审核，2-人工复核）';
COMMENT ON COLUMN edu_graduation_audit.audit_result IS '审核结果（0-不通过，1-通过，2-待复核）';
COMMENT ON COLUMN edu_graduation_audit.audit_status IS '审核状态（0-待审核，1-审核中，2-已完成）';
COMMENT ON COLUMN edu_graduation_audit.total_credits_check IS '总学分检查结果';
COMMENT ON COLUMN edu_graduation_audit.required_credits_check IS '必修学分检查结果';
COMMENT ON COLUMN edu_graduation_audit.elective_credits_check IS '选修学分检查结果';
COMMENT ON COLUMN edu_graduation_audit.gpa_check IS 'GPA检查结果';
COMMENT ON COLUMN edu_graduation_audit.required_courses_check IS '必修课检查结果';
COMMENT ON COLUMN edu_graduation_audit.failed_courses_check IS '挂科检查结果';
COMMENT ON COLUMN edu_graduation_audit.audit_comment IS '审核意见';
COMMENT ON COLUMN edu_graduation_audit.improvement_suggestions IS '改进建议';
COMMENT ON COLUMN edu_graduation_audit.auditor_id IS '审核人ID';
COMMENT ON COLUMN edu_graduation_audit.auditor_name IS '审核人姓名';
COMMENT ON COLUMN edu_graduation_audit.audit_time IS '审核时间';
COMMENT ON COLUMN edu_graduation_audit.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_edu_graduation_audit_student_id ON edu_graduation_audit(student_id);
CREATE INDEX IF NOT EXISTS idx_edu_graduation_audit_audit_type ON edu_graduation_audit(audit_type);
CREATE INDEX IF NOT EXISTS idx_edu_graduation_audit_audit_status ON edu_graduation_audit(audit_status);

-- 毕业要求配置实体 (GraduationRequirement)
CREATE TABLE IF NOT EXISTS edu_graduation_requirement (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    major_id BIGINT,
    major_name VARCHAR(255),
    enrollment_year INT,
    total_credits_required NUMERIC(19,2),
    required_credits_min NUMERIC(19,2),
    elective_credits_min NUMERIC(19,2),
    public_credits_min NUMERIC(19,2),
    major_credits_min NUMERIC(19,2),
    practice_credits_min NUMERIC(19,2),
    min_gpa NUMERIC(19,2),
    special_requirements VARCHAR(255),
    english_requirement VARCHAR(255),
    thesis_required BOOLEAN,
    internship_required BOOLEAN,
    status INT,
    remark VARCHAR(255)
);

COMMENT ON TABLE edu_graduation_requirement IS '毕业要求配置实体';
COMMENT ON COLUMN edu_graduation_requirement.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN edu_graduation_requirement.create_time IS '创建时间';
COMMENT ON COLUMN edu_graduation_requirement.update_time IS '更新时间';
COMMENT ON COLUMN edu_graduation_requirement.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN edu_graduation_requirement.major_id IS '专业ID';
COMMENT ON COLUMN edu_graduation_requirement.major_name IS '专业名称';
COMMENT ON COLUMN edu_graduation_requirement.enrollment_year IS '入学年份（如：2024）';
COMMENT ON COLUMN edu_graduation_requirement.total_credits_required IS '总学分要求';
COMMENT ON COLUMN edu_graduation_requirement.required_credits_min IS '必修学分最低要求';
COMMENT ON COLUMN edu_graduation_requirement.elective_credits_min IS '选修学分最低要求';
COMMENT ON COLUMN edu_graduation_requirement.public_credits_min IS '公共课学分最低要求';
COMMENT ON COLUMN edu_graduation_requirement.major_credits_min IS '专业课学分最低要求';
COMMENT ON COLUMN edu_graduation_requirement.practice_credits_min IS '实践学分最低要求';
COMMENT ON COLUMN edu_graduation_requirement.min_gpa IS '最低GPA要求';
COMMENT ON COLUMN edu_graduation_requirement.special_requirements IS '特殊要求（JSON格式）';
COMMENT ON COLUMN edu_graduation_requirement.english_requirement IS '英语要求（如：英语四级通过）';
COMMENT ON COLUMN edu_graduation_requirement.thesis_required IS '是否要求毕业论文';
COMMENT ON COLUMN edu_graduation_requirement.internship_required IS '是否要求实习';
COMMENT ON COLUMN edu_graduation_requirement.status IS '状态（0-停用，1-启用）';
COMMENT ON COLUMN edu_graduation_requirement.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_edu_graduation_requirement_status ON edu_graduation_requirement(status);

-- 专业信息实体 (Major)
CREATE TABLE IF NOT EXISTS edu_major (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    major_code VARCHAR(255),
    major_name VARCHAR(255),
    department_id BIGINT,
    faculty VARCHAR(255),
    degree_type VARCHAR(255),
    duration INT,
    description VARCHAR(255),
    enrollment_plan INT,
    total_credits INT,
    required_credits INT,
    elective_credits INT,
    status INT,
    sort_order INT,
    remark VARCHAR(255)
);

COMMENT ON TABLE edu_major IS '专业信息实体';
COMMENT ON COLUMN edu_major.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN edu_major.create_time IS '创建时间';
COMMENT ON COLUMN edu_major.update_time IS '更新时间';
COMMENT ON COLUMN edu_major.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN edu_major.major_code IS '专业编码（唯一）';
COMMENT ON COLUMN edu_major.major_name IS '专业名称';
COMMENT ON COLUMN edu_major.department_id IS '所属院系ID（关联sys_department.id）';
COMMENT ON COLUMN edu_major.faculty IS '所属院系名称（冗余字段，方便显示）';
COMMENT ON COLUMN edu_major.degree_type IS '学位类型（本科/专科/硕士/博士）';
COMMENT ON COLUMN edu_major.duration IS '学制（年）';
COMMENT ON COLUMN edu_major.description IS '专业简介';
COMMENT ON COLUMN edu_major.enrollment_plan IS '年度招生计划';
COMMENT ON COLUMN edu_major.total_credits IS '总学分要求';
COMMENT ON COLUMN edu_major.required_credits IS '必修学分';
COMMENT ON COLUMN edu_major.elective_credits IS '选修学分';
COMMENT ON COLUMN edu_major.status IS '状态（1-启用，0-停用）';
COMMENT ON COLUMN edu_major.sort_order IS '排序号';
COMMENT ON COLUMN edu_major.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_edu_major_degree_type ON edu_major(degree_type);
CREATE INDEX IF NOT EXISTS idx_edu_major_status ON edu_major(status);

-- 成绩实体 (Score)
CREATE TABLE IF NOT EXISTS edu_score (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    course_id BIGINT,
    student_id BIGINT,
    semester VARCHAR(255),
    usual_score NUMERIC(19,2),
    exam_score NUMERIC(19,2),
    total_score NUMERIC(19,2),
    grade VARCHAR(255),
    gpa NUMERIC(19,2),
    status INT,
    is_retake INT,
    comment VARCHAR(255),
    remark VARCHAR(255),
    exam_id BIGINT,
    student_no VARCHAR(255),
    is_locked INT
);

COMMENT ON TABLE edu_score IS '成绩实体';
COMMENT ON COLUMN edu_score.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN edu_score.create_time IS '创建时间';
COMMENT ON COLUMN edu_score.update_time IS '更新时间';
COMMENT ON COLUMN edu_score.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN edu_score.course_id IS '课程ID';
COMMENT ON COLUMN edu_score.student_id IS '学生ID';
COMMENT ON COLUMN edu_score.semester IS '学期（如 "2025-1"）';
COMMENT ON COLUMN edu_score.usual_score IS '平时成绩（满分100）';
COMMENT ON COLUMN edu_score.exam_score IS '考试成绩（满分100）';
COMMENT ON COLUMN edu_score.total_score IS '总评成绩（平时*30% + 考试*70%）';
COMMENT ON COLUMN edu_score.grade IS '成绩等级（A: ≥90, B: ≥80, C: ≥70, D: ≥60, F: <60）';
COMMENT ON COLUMN edu_score.gpa IS '绩点（A:4.0, B:3.0, C:2.0, D:1.0, F:0）';
COMMENT ON COLUMN edu_score.status IS '发布状态（0-未发布，1-已发布）';
COMMENT ON COLUMN edu_score.is_retake IS '是否重修（0-否，1-是）';
COMMENT ON COLUMN edu_score.comment IS '教师评语';
COMMENT ON COLUMN edu_score.remark IS '备注';
COMMENT ON COLUMN edu_score.exam_id IS '考试ID（用于关联考试记录）';
COMMENT ON COLUMN edu_score.student_no IS '学号（冗余字段，便于查询）';
COMMENT ON COLUMN edu_score.is_locked IS '是否锁定（0-未锁定，1-已锁定） 已锁定的成绩不允许修改，需要教务处解锁';

CREATE INDEX IF NOT EXISTS idx_edu_score_student_id ON edu_score(student_id);
CREATE INDEX IF NOT EXISTS idx_edu_score_status ON edu_score(status);

-- 成绩修改申请实体 (ScoreModificationRequest)
CREATE TABLE IF NOT EXISTS edu_score_modification_request (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    request_no VARCHAR(255),
    score_id BIGINT,
    student_id BIGINT,
    course_id BIGINT,
    old_score NUMERIC(19,2),
    new_score NUMERIC(19,2),
    reason VARCHAR(255),
    attachment_url VARCHAR(255),
    applicant_id BIGINT,
    applicant_name VARCHAR(255),
    status INT,
    approval_level INT,
    workflow_instance_id VARCHAR(255),
    request_time TIMESTAMP,
    completed_time TIMESTAMP
);

COMMENT ON TABLE edu_score_modification_request IS '成绩修改申请实体';
COMMENT ON COLUMN edu_score_modification_request.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN edu_score_modification_request.create_time IS '创建时间';
COMMENT ON COLUMN edu_score_modification_request.update_time IS '更新时间';
COMMENT ON COLUMN edu_score_modification_request.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN edu_score_modification_request.request_no IS '申请编号（唯一，格式：SM{yyyyMMdd}{4位序号}）';
COMMENT ON COLUMN edu_score_modification_request.score_id IS '成绩ID';
COMMENT ON COLUMN edu_score_modification_request.student_id IS '学生ID';
COMMENT ON COLUMN edu_score_modification_request.course_id IS '课程ID';
COMMENT ON COLUMN edu_score_modification_request.old_score IS '原成绩';
COMMENT ON COLUMN edu_score_modification_request.new_score IS '新成绩';
COMMENT ON COLUMN edu_score_modification_request.reason IS '修改原因';
COMMENT ON COLUMN edu_score_modification_request.attachment_url IS '证明材料URL（可选）';
COMMENT ON COLUMN edu_score_modification_request.applicant_id IS '申请人ID（教师ID）';
COMMENT ON COLUMN edu_score_modification_request.applicant_name IS '申请人姓名';
COMMENT ON COLUMN edu_score_modification_request.status IS '状态（0-待审批，1-已通过，2-已拒绝）';
COMMENT ON COLUMN edu_score_modification_request.approval_level IS '审批级别（0-待系主任/1-待教务处/2-已完成）';
COMMENT ON COLUMN edu_score_modification_request.workflow_instance_id IS '工作流实例ID（Flowable）';
COMMENT ON COLUMN edu_score_modification_request.request_time IS '申请时间';
COMMENT ON COLUMN edu_score_modification_request.completed_time IS '完成时间';

CREATE INDEX IF NOT EXISTS idx_edu_score_modification_request_student_id ON edu_score_modification_request(student_id);
CREATE INDEX IF NOT EXISTS idx_edu_score_modification_request_status ON edu_score_modification_request(status);

-- 学生学分统计实体 (StudentCredits)
CREATE TABLE IF NOT EXISTS edu_student_credits (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    student_id BIGINT,
    semester VARCHAR(255),
    total_credits_earned NUMERIC(19,2),
    required_credits NUMERIC(19,2),
    elective_credits NUMERIC(19,2),
    public_credits NUMERIC(19,2),
    major_credits NUMERIC(19,2),
    practice_credits NUMERIC(19,2),
    avg_gpa NUMERIC(19,2),
    weighted_gpa NUMERIC(19,2),
    failed_courses INT,
    failed_credits NUMERIC(19,2),
    retake_passed_credits NUMERIC(19,2),
    major_rank INT,
    class_rank INT,
    graduation_status INT,
    is_eligible BOOLEAN,
    last_calculated_time TIMESTAMP
);

COMMENT ON TABLE edu_student_credits IS '学生学分统计实体';
COMMENT ON COLUMN edu_student_credits.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN edu_student_credits.create_time IS '创建时间';
COMMENT ON COLUMN edu_student_credits.update_time IS '更新时间';
COMMENT ON COLUMN edu_student_credits.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN edu_student_credits.student_id IS '学生ID';
COMMENT ON COLUMN edu_student_credits.semester IS '学期（如：2025-1）';
COMMENT ON COLUMN edu_student_credits.total_credits_earned IS '已获总学分';
COMMENT ON COLUMN edu_student_credits.required_credits IS '已获必修学分';
COMMENT ON COLUMN edu_student_credits.elective_credits IS '已获选修学分';
COMMENT ON COLUMN edu_student_credits.public_credits IS '已获公共课学分';
COMMENT ON COLUMN edu_student_credits.major_credits IS '已获专业课学分';
COMMENT ON COLUMN edu_student_credits.practice_credits IS '已获实践学分';
COMMENT ON COLUMN edu_student_credits.avg_gpa IS '平均GPA（0-4.0）';
COMMENT ON COLUMN edu_student_credits.weighted_gpa IS '加权GPA';
COMMENT ON COLUMN edu_student_credits.failed_courses IS '挂科门数';
COMMENT ON COLUMN edu_student_credits.failed_credits IS '挂科学分';
COMMENT ON COLUMN edu_student_credits.retake_passed_credits IS '重修通过学分';
COMMENT ON COLUMN edu_student_credits.major_rank IS '专业排名';
COMMENT ON COLUMN edu_student_credits.class_rank IS '班级排名';
COMMENT ON COLUMN edu_student_credits.graduation_status IS '毕业状态（0-未审核，1-符合条件，2-不符合条件，3-已毕业）';
COMMENT ON COLUMN edu_student_credits.is_eligible IS '是否符合毕业条件';
COMMENT ON COLUMN edu_student_credits.last_calculated_time IS '最后计算时间';

CREATE INDEX IF NOT EXISTS idx_edu_student_credits_student_id ON edu_student_credits(student_id);
CREATE INDEX IF NOT EXISTS idx_edu_student_credits_graduation_status ON edu_student_credits(graduation_status);

-- 学生预警记录实体 (StudentWarning)
CREATE TABLE IF NOT EXISTS edu_student_warning (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    student_id BIGINT,
    warning_type INT,
    warning_level INT,
    warning_reason VARCHAR(255),
    warning_content VARCHAR(255),
    warning_time TIMESTAMP,
    status INT,
    handle_result VARCHAR(255),
    handler_id BIGINT,
    handle_time TIMESTAMP,
    notification_sent BOOLEAN,
    notification_channels VARCHAR(255),
    notification_time TIMESTAMP,
    semester VARCHAR(255)
);

COMMENT ON TABLE edu_student_warning IS '学生预警记录实体';
COMMENT ON COLUMN edu_student_warning.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN edu_student_warning.create_time IS '创建时间';
COMMENT ON COLUMN edu_student_warning.update_time IS '更新时间';
COMMENT ON COLUMN edu_student_warning.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN edu_student_warning.student_id IS '学生ID';
COMMENT ON COLUMN edu_student_warning.warning_type IS '预警类型（1-学分，2-GPA，3-挂科，4-考勤，5-毕业）';
COMMENT ON COLUMN edu_student_warning.warning_level IS '预警等级（1-黄色，2-橙色，3-红色）';
COMMENT ON COLUMN edu_student_warning.warning_reason IS '预警原因';
COMMENT ON COLUMN edu_student_warning.warning_content IS '预警详情（JSON格式）';
COMMENT ON COLUMN edu_student_warning.warning_time IS '预警时间';
COMMENT ON COLUMN edu_student_warning.status IS '处理状态（0-待处理，1-处理中，2-已处理，3-已解除）';
COMMENT ON COLUMN edu_student_warning.handle_result IS '处理结果';
COMMENT ON COLUMN edu_student_warning.handler_id IS '处理人ID';
COMMENT ON COLUMN edu_student_warning.handle_time IS '处理时间';
COMMENT ON COLUMN edu_student_warning.notification_sent IS '是否已发送通知';
COMMENT ON COLUMN edu_student_warning.notification_channels IS '已发送的通知渠道';
COMMENT ON COLUMN edu_student_warning.notification_time IS '通知发送时间';
COMMENT ON COLUMN edu_student_warning.semester IS '学期（如2025-1）';

CREATE INDEX IF NOT EXISTS idx_edu_student_warning_student_id ON edu_student_warning(student_id);
CREATE INDEX IF NOT EXISTS idx_edu_student_warning_warning_type ON edu_student_warning(warning_type);
CREATE INDEX IF NOT EXISTS idx_edu_student_warning_status ON edu_student_warning(status);

-- 教师实体 (Teacher)
CREATE TABLE IF NOT EXISTS edu_teacher (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    user_id BIGINT,
    teacher_no VARCHAR(255),
    department VARCHAR(255),
    title INT,
    qualification INT,
    specialty VARCHAR(255),
    hire_date DATE,
    status INT,
    research_direction VARCHAR(255),
    office_location VARCHAR(255),
    office_phone VARCHAR(255),
    email VARCHAR(255),
    profile VARCHAR(255),
    preferred_time_slots VARCHAR(255),
    unavailable_time_slots VARCHAR(255),
    remark VARCHAR(255)
);

COMMENT ON TABLE edu_teacher IS '教师实体';
COMMENT ON COLUMN edu_teacher.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN edu_teacher.create_time IS '创建时间';
COMMENT ON COLUMN edu_teacher.update_time IS '更新时间';
COMMENT ON COLUMN edu_teacher.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN edu_teacher.user_id IS '关联用户ID（sys_user表）';
COMMENT ON COLUMN edu_teacher.teacher_no IS '教师工号（唯一标识）';
COMMENT ON COLUMN edu_teacher.department IS '所属院系/部门';
COMMENT ON COLUMN edu_teacher.title IS '职称（1-助教，2-讲师，3-副教授，4-教授）';
COMMENT ON COLUMN edu_teacher.qualification IS '学历（1-本科，2-硕士，3-博士）';
COMMENT ON COLUMN edu_teacher.specialty IS '专业方向';
COMMENT ON COLUMN edu_teacher.hire_date IS '入职日期';
COMMENT ON COLUMN edu_teacher.status IS '在职状态（1-在职，2-休假，3-离职）';
COMMENT ON COLUMN edu_teacher.research_direction IS '研究方向';
COMMENT ON COLUMN edu_teacher.office_location IS '办公室位置';
COMMENT ON COLUMN edu_teacher.office_phone IS '办公电话';
COMMENT ON COLUMN edu_teacher.email IS '电子邮箱';
COMMENT ON COLUMN edu_teacher.profile IS '个人简介';
COMMENT ON COLUMN edu_teacher.preferred_time_slots IS '偏好时间段（JSON数组，如 ["MON_MORNING", "TUE_AFTERNOON"]） 用于智能排考时优先安排教师偏好的时间段';
COMMENT ON COLUMN edu_teacher.unavailable_time_slots IS '不可用时间段（JSON数组，如 ["2025-10-20_09:00", "2025-10-21_14:00"]） 教师明确不可监考的时间段';
COMMENT ON COLUMN edu_teacher.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_edu_teacher_user_id ON edu_teacher(user_id);
CREATE INDEX IF NOT EXISTS idx_edu_teacher_status ON edu_teacher(status);

-- 教师评价实体 (TeacherEvaluation)
CREATE TABLE IF NOT EXISTS edu_teacher_evaluation (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    teacher_id BIGINT,
    course_id BIGINT,
    student_id BIGINT,
    score INT,
    attitude_score INT,
    content_score INT,
    method_score INT,
    comment VARCHAR(255),
    semester VARCHAR(255),
    anonymous INT,
    remark VARCHAR(255)
);

COMMENT ON TABLE edu_teacher_evaluation IS '教师评价实体';
COMMENT ON COLUMN edu_teacher_evaluation.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN edu_teacher_evaluation.create_time IS '创建时间';
COMMENT ON COLUMN edu_teacher_evaluation.update_time IS '更新时间';
COMMENT ON COLUMN edu_teacher_evaluation.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN edu_teacher_evaluation.teacher_id IS '教师ID';
COMMENT ON COLUMN edu_teacher_evaluation.course_id IS '课程ID';
COMMENT ON COLUMN edu_teacher_evaluation.student_id IS '学生ID';
COMMENT ON COLUMN edu_teacher_evaluation.score IS '评分（1-5分，5分最高）';
COMMENT ON COLUMN edu_teacher_evaluation.attitude_score IS '教学态度评分（1-5分）';
COMMENT ON COLUMN edu_teacher_evaluation.content_score IS '教学内容评分（1-5分）';
COMMENT ON COLUMN edu_teacher_evaluation.method_score IS '教学方法评分（1-5分）';
COMMENT ON COLUMN edu_teacher_evaluation.comment IS '评价内容';
COMMENT ON COLUMN edu_teacher_evaluation.semester IS '学期（如 "2025-1"）';
COMMENT ON COLUMN edu_teacher_evaluation.anonymous IS '是否匿名（1-匿名，0-实名）';
COMMENT ON COLUMN edu_teacher_evaluation.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_edu_teacher_evaluation_teacher_id ON edu_teacher_evaluation(teacher_id);
CREATE INDEX IF NOT EXISTS idx_edu_teacher_evaluation_student_id ON edu_teacher_evaluation(student_id);

-- 教师工作量实体 (TeacherWorkload)
CREATE TABLE IF NOT EXISTS edu_teacher_workload (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    teacher_id BIGINT,
    semester VARCHAR(255),
    course_count INT,
    student_count INT,
    total_hours NUMERIC(19,2),
    workload_coefficient NUMERIC(19,2),
    workload NUMERIC(19,2),
    statistics_date VARCHAR(255),
    remark VARCHAR(255),
    theory_hours INT,
    lab_hours INT,
    practice_hours INT,
    class_size_coefficient NUMERIC(19,2),
    course_level_coefficient NUMERIC(19,2),
    course_type_coefficient NUMERIC(19,2),
    base_salary NUMERIC(19,2),
    hourly_pay NUMERIC(19,2),
    performance NUMERIC(19,2),
    total_salary NUMERIC(19,2)
);

COMMENT ON TABLE edu_teacher_workload IS '教师工作量实体';
COMMENT ON COLUMN edu_teacher_workload.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN edu_teacher_workload.create_time IS '创建时间';
COMMENT ON COLUMN edu_teacher_workload.update_time IS '更新时间';
COMMENT ON COLUMN edu_teacher_workload.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN edu_teacher_workload.teacher_id IS '教师ID';
COMMENT ON COLUMN edu_teacher_workload.semester IS '学期（如 "2025-1" 表示2025年第1学期）';
COMMENT ON COLUMN edu_teacher_workload.course_count IS '授课门数';
COMMENT ON COLUMN edu_teacher_workload.student_count IS '授课学生总数';
COMMENT ON COLUMN edu_teacher_workload.total_hours IS '总学时';
COMMENT ON COLUMN edu_teacher_workload.workload_coefficient IS '工作量系数';
COMMENT ON COLUMN edu_teacher_workload.workload IS '计算后的工作量（总学时 × 系数）';
COMMENT ON COLUMN edu_teacher_workload.statistics_date IS '统计日期';
COMMENT ON COLUMN edu_teacher_workload.remark IS '备注';
COMMENT ON COLUMN edu_teacher_workload.theory_hours IS '理论课时';
COMMENT ON COLUMN edu_teacher_workload.lab_hours IS '实验课时';
COMMENT ON COLUMN edu_teacher_workload.practice_hours IS '实习课时';
COMMENT ON COLUMN edu_teacher_workload.class_size_coefficient IS '班级人数系数';
COMMENT ON COLUMN edu_teacher_workload.course_level_coefficient IS '课程难度系数';
COMMENT ON COLUMN edu_teacher_workload.course_type_coefficient IS '课程类型系数';
COMMENT ON COLUMN edu_teacher_workload.base_salary IS '基础工资';
COMMENT ON COLUMN edu_teacher_workload.hourly_pay IS '课时费';
COMMENT ON COLUMN edu_teacher_workload.performance IS '绩效奖金';
COMMENT ON COLUMN edu_teacher_workload.total_salary IS '总工资';

CREATE INDEX IF NOT EXISTS idx_edu_teacher_workload_teacher_id ON edu_teacher_workload(teacher_id);
CREATE INDEX IF NOT EXISTS idx_edu_teacher_workload_course_type_coefficient ON edu_teacher_workload(course_type_coefficient);

-- 培养方案实体 (TrainingProgram)
CREATE TABLE IF NOT EXISTS edu_training_program (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    name VARCHAR(255),
    major_id BIGINT,
    education_level VARCHAR(255),
    study_period INT,
    degree_type VARCHAR(255),
    total_credits_required NUMERIC(19,2),
    required_credits NUMERIC(19,2),
    elective_credits NUMERIC(19,2),
    practice_credits NUMERIC(19,2),
    innovation_credits NUMERIC(19,2),
    graduation_requirements VARCHAR(255),
    status INT,
    effective_year VARCHAR(255),
    expiry_year VARCHAR(255),
    creator_id BIGINT,
    reviewer_id BIGINT,
    review_time TIMESTAMP,
    review_comment VARCHAR(255),
    remark VARCHAR(255),
    sort_order INT
);

COMMENT ON TABLE edu_training_program IS '培养方案实体';
COMMENT ON COLUMN edu_training_program.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN edu_training_program.create_time IS '创建时间';
COMMENT ON COLUMN edu_training_program.update_time IS '更新时间';
COMMENT ON COLUMN edu_training_program.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN edu_training_program.name IS '方案名称';
COMMENT ON COLUMN edu_training_program.major_id IS '专业ID';
COMMENT ON COLUMN edu_training_program.education_level IS '培养层次（本科、专科、研究生）';
COMMENT ON COLUMN edu_training_program.study_period IS '学制（年）';
COMMENT ON COLUMN edu_training_program.degree_type IS '授予学位门类';
COMMENT ON COLUMN edu_training_program.total_credits_required IS '总学分要求';
COMMENT ON COLUMN edu_training_program.required_credits IS '必修学分要求';
COMMENT ON COLUMN edu_training_program.elective_credits IS '选修学分要求';
COMMENT ON COLUMN edu_training_program.practice_credits IS '实践学分要求';
COMMENT ON COLUMN edu_training_program.innovation_credits IS '创新学分要求';
COMMENT ON COLUMN edu_training_program.graduation_requirements IS '毕业要求（GPA、英语等级等）';
COMMENT ON COLUMN edu_training_program.status IS '方案状态（0-草稿，1-生效，2-历史）';
COMMENT ON COLUMN edu_training_program.effective_year IS '生效学年';
COMMENT ON COLUMN edu_training_program.expiry_year IS '失效学年';
COMMENT ON COLUMN edu_training_program.creator_id IS '制定人';
COMMENT ON COLUMN edu_training_program.reviewer_id IS '审核人';
COMMENT ON COLUMN edu_training_program.review_time IS '审核时间';
COMMENT ON COLUMN edu_training_program.review_comment IS '审核意见';
COMMENT ON COLUMN edu_training_program.remark IS '备注';
COMMENT ON COLUMN edu_training_program.sort_order IS '排序字段';

CREATE INDEX IF NOT EXISTS idx_edu_training_program_degree_type ON edu_training_program(degree_type);
CREATE INDEX IF NOT EXISTS idx_edu_training_program_status ON edu_training_program(status);

-- 培养方案课程关联实体 (TrainingProgramCourse)
CREATE TABLE IF NOT EXISTS edu_training_program_course (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    program_id BIGINT,
    course_id BIGINT,
    course_category VARCHAR(255),
    semester INT,
    credits NUMERIC(19,2),
    course_nature VARCHAR(255),
    prerequisite_courses VARCHAR(255),
    assessment_method VARCHAR(255),
    weekly_hours INT,
    total_hours INT,
    lab_hours INT,
    is_degree_course BOOLEAN,
    course_description VARCHAR(255),
    sort_order INT,
    status INT
);

COMMENT ON TABLE edu_training_program_course IS '培养方案课程关联实体';
COMMENT ON COLUMN edu_training_program_course.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN edu_training_program_course.create_time IS '创建时间';
COMMENT ON COLUMN edu_training_program_course.update_time IS '更新时间';
COMMENT ON COLUMN edu_training_program_course.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN edu_training_program_course.program_id IS '培养方案ID';
COMMENT ON COLUMN edu_training_program_course.course_id IS '课程ID';
COMMENT ON COLUMN edu_training_program_course.course_category IS '课程类别（必修、选修、实践、创新）';
COMMENT ON COLUMN edu_training_program_course.semester IS '开课学期（1-8）';
COMMENT ON COLUMN edu_training_program_course.credits IS '课程学分';
COMMENT ON COLUMN edu_training_program_course.course_nature IS '课程性质（公共基础、专业基础、专业核心、专业选修）';
COMMENT ON COLUMN edu_training_program_course.prerequisite_courses IS '先修课程要求（JSON格式存储课程ID列表）';
COMMENT ON COLUMN edu_training_program_course.assessment_method IS '考核方式（考试、考查）';
COMMENT ON COLUMN edu_training_program_course.weekly_hours IS '周学时';
COMMENT ON COLUMN edu_training_program_course.total_hours IS '总学时';
COMMENT ON COLUMN edu_training_program_course.lab_hours IS '实验学时';
COMMENT ON COLUMN edu_training_program_course.is_degree_course IS '是否为学位课程';
COMMENT ON COLUMN edu_training_program_course.course_description IS '课程描述';
COMMENT ON COLUMN edu_training_program_course.sort_order IS '排序字段';
COMMENT ON COLUMN edu_training_program_course.status IS '状态（0-禁用，1-启用）';

CREATE INDEX IF NOT EXISTS idx_edu_training_program_course_status ON edu_training_program_course(status);

-- 预警处理记录实体 (WarningHandle)
CREATE TABLE IF NOT EXISTS edu_warning_handle (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    warning_id BIGINT,
    handle_type INT,
    handle_content VARCHAR(255),
    handler_id BIGINT,
    handler_name VARCHAR(255),
    handle_time TIMESTAMP,
    attachment VARCHAR(255),
    follow_up_required BOOLEAN,
    follow_up_content VARCHAR(255)
);

COMMENT ON TABLE edu_warning_handle IS '预警处理记录实体';
COMMENT ON COLUMN edu_warning_handle.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN edu_warning_handle.create_time IS '创建时间';
COMMENT ON COLUMN edu_warning_handle.update_time IS '更新时间';
COMMENT ON COLUMN edu_warning_handle.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN edu_warning_handle.warning_id IS '预警记录ID';
COMMENT ON COLUMN edu_warning_handle.handle_type IS '处理类型（1-辅导员谈话，2-家长通知，3-学业辅导，4-心理疏导，5-其他）';
COMMENT ON COLUMN edu_warning_handle.handle_content IS '处理内容';
COMMENT ON COLUMN edu_warning_handle.handler_id IS '处理人ID';
COMMENT ON COLUMN edu_warning_handle.handler_name IS '处理人姓名';
COMMENT ON COLUMN edu_warning_handle.handle_time IS '处理时间';
COMMENT ON COLUMN edu_warning_handle.attachment IS '附件URL';
COMMENT ON COLUMN edu_warning_handle.follow_up_required IS '是否需要后续跟踪';
COMMENT ON COLUMN edu_warning_handle.follow_up_content IS '后续跟踪内容';

CREATE INDEX IF NOT EXISTS idx_edu_warning_handle_handle_type ON edu_warning_handle(handle_type);

-- 预警规则配置实体 (WarningRule)
CREATE TABLE IF NOT EXISTS edu_warning_rule (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    rule_name VARCHAR(255),
    rule_type INT,
    warning_level INT,
    condition_config VARCHAR(255),
    notification_enabled BOOLEAN,
    notification_channels VARCHAR(255),
    notification_template VARCHAR(255),
    is_active BOOLEAN,
    priority INT
);

COMMENT ON TABLE edu_warning_rule IS '预警规则配置实体';
COMMENT ON COLUMN edu_warning_rule.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN edu_warning_rule.create_time IS '创建时间';
COMMENT ON COLUMN edu_warning_rule.update_time IS '更新时间';
COMMENT ON COLUMN edu_warning_rule.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN edu_warning_rule.rule_name IS '规则名称';
COMMENT ON COLUMN edu_warning_rule.rule_type IS '规则类型（1-学分预警，2-GPA预警，3-挂科预警，4-考勤预警，5-毕业预警）';
COMMENT ON COLUMN edu_warning_rule.warning_level IS '预警等级（1-黄色，2-橙色，3-红色）';
COMMENT ON COLUMN edu_warning_rule.condition_config IS '触发条件配置（JSON格式）';
COMMENT ON COLUMN edu_warning_rule.notification_enabled IS '是否发送通知';
COMMENT ON COLUMN edu_warning_rule.notification_channels IS '通知渠道（JSON数组）';
COMMENT ON COLUMN edu_warning_rule.notification_template IS '通知模板';
COMMENT ON COLUMN edu_warning_rule.is_active IS '是否启用';
COMMENT ON COLUMN edu_warning_rule.priority IS '优先级（1-10，数字越大优先级越高）';

CREATE INDEX IF NOT EXISTS idx_edu_warning_rule_rule_type ON edu_warning_rule(rule_type);

-- 补退选时间窗口配置 (SupplementWindowConfig)
CREATE TABLE IF NOT EXISTS enrollment_supplement_config (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    semester VARCHAR(255),
    supplement_start_time TIMESTAMP,
    supplement_end_time TIMESTAMP,
    withdrawal_start_time TIMESTAMP,
    withdrawal_end_time TIMESTAMP,
    auto_approve_supplement INT,
    auto_approve_withdrawal INT
);

COMMENT ON TABLE enrollment_supplement_config IS '补退选时间窗口配置';
COMMENT ON COLUMN enrollment_supplement_config.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN enrollment_supplement_config.create_time IS '创建时间';
COMMENT ON COLUMN enrollment_supplement_config.update_time IS '更新时间';
COMMENT ON COLUMN enrollment_supplement_config.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN enrollment_supplement_config.semester IS '学期';
COMMENT ON COLUMN enrollment_supplement_config.supplement_start_time IS '补选开始时间';
COMMENT ON COLUMN enrollment_supplement_config.supplement_end_time IS '补选结束时间';
COMMENT ON COLUMN enrollment_supplement_config.withdrawal_start_time IS '退选开始时间';
COMMENT ON COLUMN enrollment_supplement_config.withdrawal_end_time IS '退选结束时间';
COMMENT ON COLUMN enrollment_supplement_config.auto_approve_supplement IS '是否自动审批补选';
COMMENT ON COLUMN enrollment_supplement_config.auto_approve_withdrawal IS '是否自动审批退选';

-- 补退选记录实体 (EnrollmentSupplementRecord)
CREATE TABLE IF NOT EXISTS enrollment_supplement_record (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    student_id BIGINT,
    course_id BIGINT,
    course_name VARCHAR(255),
    course_code VARCHAR(255),
    semester VARCHAR(255),
    type TEXT,
    reason VARCHAR(255),
    status TEXT,
    apply_time TIMESTAMP,
    approval_time TIMESTAMP,
    approval_user_id BIGINT,
    approval_comment VARCHAR(255)
);

COMMENT ON TABLE enrollment_supplement_record IS '补退选记录实体';
COMMENT ON COLUMN enrollment_supplement_record.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN enrollment_supplement_record.create_time IS '创建时间';
COMMENT ON COLUMN enrollment_supplement_record.update_time IS '更新时间';
COMMENT ON COLUMN enrollment_supplement_record.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN enrollment_supplement_record.student_id IS '学生ID';
COMMENT ON COLUMN enrollment_supplement_record.course_id IS '课程ID';
COMMENT ON COLUMN enrollment_supplement_record.course_name IS '课程名称（展示用）';
COMMENT ON COLUMN enrollment_supplement_record.course_code IS '课程代码（展示用）';
COMMENT ON COLUMN enrollment_supplement_record.semester IS '学期';
COMMENT ON COLUMN enrollment_supplement_record.type IS '类型（SUPPLEMENT-补选，WITHDRAWAL-退选）';
COMMENT ON COLUMN enrollment_supplement_record.reason IS '申请理由';
COMMENT ON COLUMN enrollment_supplement_record.status IS '状态（PENDING-待审批，APPROVED-已通过，REJECTED-已拒绝）';
COMMENT ON COLUMN enrollment_supplement_record.apply_time IS '申请时间';
COMMENT ON COLUMN enrollment_supplement_record.approval_time IS '审批时间';
COMMENT ON COLUMN enrollment_supplement_record.approval_user_id IS '审批人ID';
COMMENT ON COLUMN enrollment_supplement_record.approval_comment IS '审批意见';

CREATE INDEX IF NOT EXISTS idx_enrollment_supplement_record_student_id ON enrollment_supplement_record(student_id);
CREATE INDEX IF NOT EXISTS idx_enrollment_supplement_record_type ON enrollment_supplement_record(type);
CREATE INDEX IF NOT EXISTS idx_enrollment_supplement_record_status ON enrollment_supplement_record(status);
CREATE INDEX IF NOT EXISTS idx_enrollment_supplement_record_approval_user_id ON enrollment_supplement_record(approval_user_id);

-- 转专业记录实体 (MajorChangeRecord)
CREATE TABLE IF NOT EXISTS major_change_record (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    student_id BIGINT,
    student_no VARCHAR(255),
    old_major_id BIGINT,
    old_major_name VARCHAR(255),
    new_major_id BIGINT,
    new_major_name VARCHAR(255),
    reason VARCHAR(255),
    attachment_url VARCHAR(255),
    approval_status INT,
    approver_id BIGINT,
    approval_comment VARCHAR(255),
    approval_time TIMESTAMP,
    operator_id BIGINT,
    operator_name VARCHAR(255),
    apply_time TIMESTAMP,
    effective_time TIMESTAMP,
    credit_transfer_rule VARCHAR(255),
    remark VARCHAR(255)
);

COMMENT ON TABLE major_change_record IS '转专业记录实体';
COMMENT ON COLUMN major_change_record.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN major_change_record.create_time IS '创建时间';
COMMENT ON COLUMN major_change_record.update_time IS '更新时间';
COMMENT ON COLUMN major_change_record.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN major_change_record.student_id IS '学生ID';
COMMENT ON COLUMN major_change_record.student_no IS '学号（冗余字段）';
COMMENT ON COLUMN major_change_record.old_major_id IS '原专业ID';
COMMENT ON COLUMN major_change_record.old_major_name IS '原专业名称';
COMMENT ON COLUMN major_change_record.new_major_id IS '新专业ID';
COMMENT ON COLUMN major_change_record.new_major_name IS '新专业名称';
COMMENT ON COLUMN major_change_record.reason IS '转专业原因';
COMMENT ON COLUMN major_change_record.attachment_url IS '附件URL（申请材料）';
COMMENT ON COLUMN major_change_record.approval_status IS '审批状态（0-待审批/1-已通过/2-已拒绝）';
COMMENT ON COLUMN major_change_record.approver_id IS '审批人ID';
COMMENT ON COLUMN major_change_record.approval_comment IS '审批意见';
COMMENT ON COLUMN major_change_record.approval_time IS '审批时间';
COMMENT ON COLUMN major_change_record.operator_id IS '操作人ID（申请人）';
COMMENT ON COLUMN major_change_record.operator_name IS '操作人姓名';
COMMENT ON COLUMN major_change_record.apply_time IS '申请时间';
COMMENT ON COLUMN major_change_record.effective_time IS '生效时间（审批通过后）';
COMMENT ON COLUMN major_change_record.credit_transfer_rule IS '学分转换规则（JSON格式，记录学分如何转换）';
COMMENT ON COLUMN major_change_record.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_major_change_record_student_id ON major_change_record(student_id);
CREATE INDEX IF NOT EXISTS idx_major_change_record_approval_status ON major_change_record(approval_status);

-- 补考/缓考申请实体类 (MakeupExamApplication)
CREATE TABLE IF NOT EXISTS makeup_exam_application (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    student_id BIGINT,
    student_no VARCHAR(255),
    course_id BIGINT,
    exam_id BIGINT,
    original_score NUMERIC(19,2),
    exam_type INT,
    reason VARCHAR(255),
    attachment_url VARCHAR(255),
    approval_status INT,
    approver_id BIGINT,
    approver_name VARCHAR(255),
    approval_time TIMESTAMP,
    approval_comment VARCHAR(255),
    makeup_score NUMERIC(19,2),
    final_score NUMERIC(19,2),
    created_time TIMESTAMP,
    updated_time TIMESTAMP
);

COMMENT ON TABLE makeup_exam_application IS '补考/缓考申请实体类';
COMMENT ON COLUMN makeup_exam_application.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN makeup_exam_application.create_time IS '创建时间';
COMMENT ON COLUMN makeup_exam_application.update_time IS '更新时间';
COMMENT ON COLUMN makeup_exam_application.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN makeup_exam_application.student_id IS '学生ID';
COMMENT ON COLUMN makeup_exam_application.student_no IS '学号';
COMMENT ON COLUMN makeup_exam_application.course_id IS '课程ID';
COMMENT ON COLUMN makeup_exam_application.exam_id IS '考试ID';
COMMENT ON COLUMN makeup_exam_application.original_score IS '原始成绩（期末考试成绩）';
COMMENT ON COLUMN makeup_exam_application.exam_type IS '考试类型（1-补考/2-缓考）';
COMMENT ON COLUMN makeup_exam_application.reason IS '申请原因';
COMMENT ON COLUMN makeup_exam_application.attachment_url IS '附件URL（证明材料，如病假条）';
COMMENT ON COLUMN makeup_exam_application.approval_status IS '审批状态（0-待审批/1-通过/2-拒绝）';
COMMENT ON COLUMN makeup_exam_application.approver_id IS '审批人ID';
COMMENT ON COLUMN makeup_exam_application.approver_name IS '审批人姓名';
COMMENT ON COLUMN makeup_exam_application.approval_time IS '审批时间';
COMMENT ON COLUMN makeup_exam_application.approval_comment IS '审批意见';
COMMENT ON COLUMN makeup_exam_application.makeup_score IS '补考/缓考成绩';
COMMENT ON COLUMN makeup_exam_application.final_score IS '最终成绩 - 补考：最高60分 - 缓考：按实际成绩计算';
COMMENT ON COLUMN makeup_exam_application.created_time IS '创建时间';
COMMENT ON COLUMN makeup_exam_application.updated_time IS '更新时间';

CREATE INDEX IF NOT EXISTS idx_makeup_exam_application_student_id ON makeup_exam_application(student_id);
CREATE INDEX IF NOT EXISTS idx_makeup_exam_application_exam_type ON makeup_exam_application(exam_type);
CREATE INDEX IF NOT EXISTS idx_makeup_exam_application_approval_status ON makeup_exam_application(approval_status);

-- 成绩锁定实体 (ScoreLock)
CREATE TABLE IF NOT EXISTS score_lock (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    course_id BIGINT,
    semester VARCHAR(255),
    lock_status TEXT,
    locked_by BIGINT,
    locked_time TIMESTAMP,
    unlocked_by BIGINT,
    unlocked_time TIMESTAMP,
    unlock_reason VARCHAR(255)
);

COMMENT ON TABLE score_lock IS '成绩锁定实体';
COMMENT ON COLUMN score_lock.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN score_lock.create_time IS '创建时间';
COMMENT ON COLUMN score_lock.update_time IS '更新时间';
COMMENT ON COLUMN score_lock.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN score_lock.course_id IS '课程ID';
COMMENT ON COLUMN score_lock.semester IS '学期（如：2025-1）';
COMMENT ON COLUMN score_lock.lock_status IS '锁定状态：0-未锁定，1-已锁定';
COMMENT ON COLUMN score_lock.locked_by IS '锁定人ID（通常是发布成绩的教师）';
COMMENT ON COLUMN score_lock.locked_time IS '锁定时间';
COMMENT ON COLUMN score_lock.unlocked_by IS '解锁人ID';
COMMENT ON COLUMN score_lock.unlocked_time IS '解锁时间';
COMMENT ON COLUMN score_lock.unlock_reason IS '解锁原因（用于审计）';

CREATE INDEX IF NOT EXISTS idx_score_lock_lock_status ON score_lock(lock_status);

-- 学生档案实体 (StudentProfile)
CREATE TABLE IF NOT EXISTS student_profile (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    student_id BIGINT,
    student_no VARCHAR(255),
    major_id BIGINT,
    major_name VARCHAR(255),
    grade INT,
    class_id BIGINT,
    class_name VARCHAR(255),
    enrollment_year INT,
    id_card VARCHAR(255),
    phone VARCHAR(255),
    email VARCHAR(255),
    family_address VARCHAR(255),
    emergency_contact VARCHAR(255),
    emergency_phone VARCHAR(255),
    status INT
);

COMMENT ON TABLE student_profile IS '学生档案实体';
COMMENT ON COLUMN student_profile.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN student_profile.create_time IS '创建时间';
COMMENT ON COLUMN student_profile.update_time IS '更新时间';
COMMENT ON COLUMN student_profile.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN student_profile.student_id IS '学生用户ID（关联sys_user.id）';
COMMENT ON COLUMN student_profile.student_no IS '学号';
COMMENT ON COLUMN student_profile.major_id IS '专业ID';
COMMENT ON COLUMN student_profile.major_name IS '专业名称（冗余字段，方便显示）';
COMMENT ON COLUMN student_profile.grade IS '年级（如2024表示2024级）';
COMMENT ON COLUMN student_profile.class_id IS '班级ID';
COMMENT ON COLUMN student_profile.class_name IS '班级名称';
COMMENT ON COLUMN student_profile.enrollment_year IS '入学年份';
COMMENT ON COLUMN student_profile.id_card IS '身份证号';
COMMENT ON COLUMN student_profile.phone IS '手机号';
COMMENT ON COLUMN student_profile.email IS '邮箱';
COMMENT ON COLUMN student_profile.family_address IS '家庭住址';
COMMENT ON COLUMN student_profile.emergency_contact IS '紧急联系人';
COMMENT ON COLUMN student_profile.emergency_phone IS '紧急联系人电话';
COMMENT ON COLUMN student_profile.status IS '学籍状态（1-在读，2-休学，3-退学，4-毕业）';

CREATE INDEX IF NOT EXISTS idx_student_profile_student_id ON student_profile(student_id);
CREATE INDEX IF NOT EXISTS idx_student_profile_status ON student_profile(status);

-- 学籍状态变更记录实体 (StudentStatusChangeRecord)
CREATE TABLE IF NOT EXISTS student_status_change_record (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    student_id BIGINT,
    student_no VARCHAR(255),
    change_type VARCHAR(255),
    old_status INT,
    new_status INT,
    reason VARCHAR(255),
    attachment_url VARCHAR(255),
    approval_status INT,
    approver_id BIGINT,
    approval_comment VARCHAR(255),
    approval_time TIMESTAMP,
    operator_id BIGINT,
    operator_name VARCHAR(255),
    change_time TIMESTAMP,
    effective_time TIMESTAMP
);

COMMENT ON TABLE student_status_change_record IS '学籍状态变更记录实体';
COMMENT ON COLUMN student_status_change_record.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN student_status_change_record.create_time IS '创建时间';
COMMENT ON COLUMN student_status_change_record.update_time IS '更新时间';
COMMENT ON COLUMN student_status_change_record.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN student_status_change_record.student_id IS '学生ID';
COMMENT ON COLUMN student_status_change_record.student_no IS '学号（冗余字段，方便查询）';
COMMENT ON COLUMN student_status_change_record.change_type IS '变更类型（枚举名称） ENROLL_TO_LEAVE: 在读→休学 LEAVE_TO_ENROLL: 休学→在读（复学） ENROLL_TO_DROP: 在读→退学 ENROLL_TO_GRADUATE: 在读→毕业 LEAVE_TO_DROP: 休学→退学';
COMMENT ON COLUMN student_status_change_record.old_status IS '原状态（1-在读/2-休学/3-退学/4-毕业）';
COMMENT ON COLUMN student_status_change_record.new_status IS '新状态（1-在读/2-休学/3-退学/4-毕业）';
COMMENT ON COLUMN student_status_change_record.reason IS '变更原因';
COMMENT ON COLUMN student_status_change_record.attachment_url IS '附件URL（证明材料，如病历、休学申请书等）';
COMMENT ON COLUMN student_status_change_record.approval_status IS '审批状态（0-待审批/1-已通过/2-已拒绝/3-无需审批）';
COMMENT ON COLUMN student_status_change_record.approver_id IS '审批人ID';
COMMENT ON COLUMN student_status_change_record.approval_comment IS '审批意见';
COMMENT ON COLUMN student_status_change_record.approval_time IS '审批时间';
COMMENT ON COLUMN student_status_change_record.operator_id IS '操作人ID（申请人）';
COMMENT ON COLUMN student_status_change_record.operator_name IS '操作人姓名';
COMMENT ON COLUMN student_status_change_record.change_time IS '变更时间（申请时间）';
COMMENT ON COLUMN student_status_change_record.effective_time IS '生效时间（审批通过后自动设置）';

CREATE INDEX IF NOT EXISTS idx_student_status_change_record_student_id ON student_status_change_record(student_id);
CREATE INDEX IF NOT EXISTS idx_student_status_change_record_change_type ON student_status_change_record(change_type);
CREATE INDEX IF NOT EXISTS idx_student_status_change_record_old_status ON student_status_change_record(old_status);
CREATE INDEX IF NOT EXISTS idx_student_status_change_record_new_status ON student_status_change_record(new_status);
CREATE INDEX IF NOT EXISTS idx_student_status_change_record_approval_status ON student_status_change_record(approval_status);
