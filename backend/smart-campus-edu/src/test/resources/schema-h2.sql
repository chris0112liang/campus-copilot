-- H2测试数据库Schema
-- 用于edu模块的单元测试和并发测试
-- @author BaSui
-- @date 2025-10-20

-- ============================================
-- 1. 基础表（用户、专业、班级）
-- ============================================

-- 用户表（简化版，测试用）
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    real_name VARCHAR(50),
    email VARCHAR(100),
    phone VARCHAR(20),
    status INT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 专业表
CREATE TABLE IF NOT EXISTS edu_major (
    id BIGINT PRIMARY KEY,
    major_code VARCHAR(50) NOT NULL UNIQUE,
    major_name VARCHAR(255) NOT NULL,
    faculty VARCHAR(255),
    degree_type VARCHAR(50),
    duration INT DEFAULT 4,
    description TEXT,
    enrollment_plan INT,
    total_credits INT,
    required_credits INT,
    elective_credits INT,
    status INT DEFAULT 1,
    sort_order INT DEFAULT 0,
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 班级表
CREATE TABLE IF NOT EXISTS edu_class (
    id BIGINT PRIMARY KEY,
    class_name VARCHAR(255) NOT NULL,
    class_code VARCHAR(100) NOT NULL UNIQUE,
    major_id BIGINT,
    grade INT,
    advisor_id BIGINT,
    student_count INT DEFAULT 0,
    max_capacity INT DEFAULT 50,
    classroom VARCHAR(100),
    status INT DEFAULT 1,
    sort_order INT DEFAULT 0,
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- ============================================
-- 2. 教师表
-- ============================================

-- 教师表
CREATE TABLE IF NOT EXISTS edu_teacher (
    id BIGINT PRIMARY KEY,
    user_id BIGINT,
    teacher_no VARCHAR(50) NOT NULL UNIQUE,
    department VARCHAR(255),
    title INT,
    qualification INT,
    specialty VARCHAR(255),
    hire_date DATE,
    status INT DEFAULT 1,
    research_direction TEXT,
    office_location VARCHAR(255),
    office_phone VARCHAR(50),
    email VARCHAR(100),
    profile TEXT,
    preferred_time_slots TEXT,
    unavailable_time_slots TEXT,
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- ============================================
-- 3. 课程相关表
-- ============================================

-- 课程表
CREATE TABLE IF NOT EXISTS edu_course (
    id BIGINT PRIMARY KEY,
    course_name VARCHAR(255) NOT NULL,
    course_code VARCHAR(100) NOT NULL UNIQUE,
    teacher_id BIGINT,
    credit INT,
    total_hours INT,
    semester VARCHAR(50),
    capacity INT DEFAULT 50,
    enrolled INT DEFAULT 0,
    status INT DEFAULT 1,
    description TEXT,
    remark TEXT,
    enroll_start_time TIMESTAMP,
    enroll_end_time TIMESTAMP,
    drop_end_time TIMESTAMP,
    version INT DEFAULT 0,
    course_type VARCHAR(50),
    course_level VARCHAR(50),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 选课记录表
CREATE TABLE IF NOT EXISTS edu_enrollment (
    id BIGINT PRIMARY KEY,
    course_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    semester VARCHAR(50),
    status INT DEFAULT 0,
    enroll_time TIMESTAMP,
    withdraw_time TIMESTAMP,
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 课程分类表
CREATE TABLE IF NOT EXISTS edu_course_category (
    id BIGINT PRIMARY KEY,
    category_name VARCHAR(255) NOT NULL,
    parent_id BIGINT DEFAULT 0,
    level INT DEFAULT 1,
    sort_order INT DEFAULT 0,
    status INT DEFAULT 1,
    description TEXT,
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 课程开课规则表
CREATE TABLE IF NOT EXISTS edu_course_offering_rule (
    id BIGINT PRIMARY KEY,
    course_id BIGINT NOT NULL,
    semester VARCHAR(50),
    min_students INT DEFAULT 10,
    max_students INT DEFAULT 100,
    priority INT DEFAULT 5,
    auto_open INT DEFAULT 0,
    status INT DEFAULT 1,
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 课程调整记录表
CREATE TABLE IF NOT EXISTS edu_course_adjustment_record (
    id BIGINT PRIMARY KEY,
    course_id BIGINT NOT NULL,
    adjustment_type INT,
    old_value TEXT,
    new_value TEXT,
    reason TEXT,
    operator_id BIGINT,
    approval_status INT DEFAULT 0,
    approver_id BIGINT,
    approval_time TIMESTAMP,
    approval_remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 课程表（排课）
CREATE TABLE IF NOT EXISTS edu_course_schedule (
    id BIGINT PRIMARY KEY,
    course_id BIGINT NOT NULL,
    classroom_id BIGINT,
    classroom VARCHAR(100),
    building VARCHAR(100),
    teacher_id BIGINT,
    semester VARCHAR(50),
    week_day INT,
    start_week INT DEFAULT 1,
    end_week INT DEFAULT 18,
    start_time TIME,
    end_time TIME,
    status INT DEFAULT 1,
    conflict_check INT DEFAULT 1,
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- ============================================
-- 4. 教室相关表
-- ============================================

-- 教室表
CREATE TABLE IF NOT EXISTS edu_classroom (
    id BIGINT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    building VARCHAR(100),
    floor INT,
    capacity INT DEFAULT 50,
    type INT DEFAULT 1,
    facilities TEXT,
    status INT DEFAULT 1,
    available_time TEXT,
    unavailable_periods TEXT,
    priority INT DEFAULT 5,
    usage_rate DECIMAL(5,2) DEFAULT 0.00,
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 教室设备表
CREATE TABLE IF NOT EXISTS edu_classroom_equipment (
    id BIGINT PRIMARY KEY,
    classroom_id BIGINT NOT NULL,
    equipment_name VARCHAR(255) NOT NULL,
    equipment_type VARCHAR(100),
    quantity INT DEFAULT 1,
    status INT DEFAULT 1,
    purchase_date DATE,
    warranty_period INT,
    last_maintenance_date DATE,
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 教室预约表
CREATE TABLE IF NOT EXISTS edu_classroom_reservation (
    id BIGINT PRIMARY KEY,
    classroom_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    reservation_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    purpose VARCHAR(255),
    status INT DEFAULT 0,
    approval_status INT DEFAULT 0,
    approver_id BIGINT,
    approval_time TIMESTAMP,
    approval_remark TEXT,
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- ============================================
-- 5. 考试相关表
-- ============================================

-- 考试表
CREATE TABLE IF NOT EXISTS edu_exam (
    id BIGINT PRIMARY KEY,
    exam_name VARCHAR(255) NOT NULL,
    course_id BIGINT,
    exam_type INT DEFAULT 1,
    exam_time TIMESTAMP,
    duration INT,
    exam_room VARCHAR(255),
    invigilators TEXT,
    status INT DEFAULT 0,
    required_equipment TEXT,
    requires_special_setup INT DEFAULT 0,
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 考试安排表
CREATE TABLE IF NOT EXISTS edu_exam_schedule (
    id BIGINT PRIMARY KEY,
    exam_id BIGINT NOT NULL,
    semester VARCHAR(50),
    exam_date_time TIMESTAMP,
    classroom_id BIGINT NOT NULL,
    classroom_name VARCHAR(255),
    exam_date DATE,
    start_time TIME,
    end_time TIME,
    invigilators TEXT,
    invigilator_ids TEXT,
    student_count INT DEFAULT 0,
    classroom_capacity INT,
    status INT DEFAULT 0,
    conflict_info TEXT,
    algorithm_version VARCHAR(50),
    scheduled_at TIMESTAMP,
    fitness_score DOUBLE,
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 补考申请表
CREATE TABLE IF NOT EXISTS edu_makeup_exam_application (
    id BIGINT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    exam_id BIGINT,
    application_type INT,
    application_reason TEXT,
    proof_file_url VARCHAR(500),
    status INT DEFAULT 0,
    reviewer_id BIGINT,
    review_time TIMESTAMP,
    review_remark TEXT,
    exam_time TIMESTAMP,
    exam_room VARCHAR(255),
    score DECIMAL(5,2),
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- ============================================
-- 6. 成绩相关表
-- ============================================

-- 成绩表
CREATE TABLE IF NOT EXISTS edu_score (
    id BIGINT PRIMARY KEY,
    course_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    semester VARCHAR(50),
    usual_score DECIMAL(5,2),
    exam_score DECIMAL(5,2),
    total_score DECIMAL(5,2),
    grade VARCHAR(10),
    gpa DECIMAL(3,2),
    status INT DEFAULT 0,
    is_retake INT DEFAULT 0,
    comment TEXT,
    remark TEXT,
    exam_id BIGINT,
    student_no VARCHAR(50),
    is_locked INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 成绩锁定表
CREATE TABLE IF NOT EXISTS edu_score_lock (
    id BIGINT PRIMARY KEY,
    course_id BIGINT NOT NULL,
    semester VARCHAR(50),
    lock_status INT DEFAULT 0,
    lock_time TIMESTAMP,
    lock_user_id BIGINT,
    unlock_time TIMESTAMP,
    unlock_user_id BIGINT,
    lock_reason TEXT,
    unlock_reason TEXT,
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 成绩修改申请表
CREATE TABLE IF NOT EXISTS edu_score_modification_request (
    id BIGINT PRIMARY KEY,
    score_id BIGINT NOT NULL,
    old_score DECIMAL(5,2),
    new_score DECIMAL(5,2),
    modification_reason TEXT,
    applicant_id BIGINT,
    status INT DEFAULT 0,
    reviewer_id BIGINT,
    review_time TIMESTAMP,
    review_remark TEXT,
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- ============================================
-- 7. 学生相关表
-- ============================================

-- 学生档案表
CREATE TABLE IF NOT EXISTS edu_student_profile (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    student_no VARCHAR(50) NOT NULL UNIQUE,
    class_id BIGINT,
    major_id BIGINT,
    grade INT,
    enrollment_date DATE,
    expected_graduation_date DATE,
    status INT DEFAULT 1,
    political_status VARCHAR(50),
    native_place VARCHAR(255),
    id_card VARCHAR(50),
    emergency_contact VARCHAR(100),
    emergency_phone VARCHAR(50),
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 学生学分表
CREATE TABLE IF NOT EXISTS edu_student_credits (
    id BIGINT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    semester VARCHAR(50),
    required_credits DECIMAL(5,2) DEFAULT 0.00,
    elective_credits DECIMAL(5,2) DEFAULT 0.00,
    total_credits DECIMAL(5,2) DEFAULT 0.00,
    gpa DECIMAL(3,2) DEFAULT 0.00,
    rank_in_class INT,
    rank_in_major INT,
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 学生预警表
CREATE TABLE IF NOT EXISTS edu_student_warning (
    id BIGINT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    warning_type INT,
    warning_level INT,
    warning_reason TEXT,
    warning_time TIMESTAMP,
    handler_id BIGINT,
    handle_status INT DEFAULT 0,
    handle_time TIMESTAMP,
    handle_result TEXT,
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 学籍变动记录表
CREATE TABLE IF NOT EXISTS edu_student_status_change_record (
    id BIGINT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    change_type INT,
    old_status INT,
    new_status INT,
    change_reason TEXT,
    change_date DATE,
    operator_id BIGINT,
    approval_status INT DEFAULT 0,
    approver_id BIGINT,
    approval_time TIMESTAMP,
    approval_remark TEXT,
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- ============================================
-- 8. 其他表
-- ============================================

-- 培养方案表
CREATE TABLE IF NOT EXISTS edu_training_program (
    id BIGINT PRIMARY KEY,
    program_name VARCHAR(255) NOT NULL,
    major_id BIGINT,
    grade INT,
    total_credits INT,
    required_credits INT,
    elective_credits INT,
    status INT DEFAULT 1,
    effective_date DATE,
    expiry_date DATE,
    description TEXT,
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 培养方案课程表
CREATE TABLE IF NOT EXISTS edu_training_program_course (
    id BIGINT PRIMARY KEY,
    program_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    course_type INT,
    semester INT,
    is_required INT DEFAULT 1,
    prerequisite_course_ids TEXT,
    sort_order INT DEFAULT 0,
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 教师评价表
CREATE TABLE IF NOT EXISTS edu_teacher_evaluation (
    id BIGINT PRIMARY KEY,
    teacher_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    semester VARCHAR(50),
    teaching_attitude INT,
    teaching_content INT,
    teaching_method INT,
    teaching_effect INT,
    overall_score DECIMAL(3,2),
    comment TEXT,
    is_anonymous INT DEFAULT 1,
    status INT DEFAULT 1,
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 教师工作量表
CREATE TABLE IF NOT EXISTS edu_teacher_workload (
    id BIGINT PRIMARY KEY,
    teacher_id BIGINT NOT NULL,
    semester VARCHAR(50),
    course_id BIGINT,
    class_hours DECIMAL(6,2) DEFAULT 0.00,
    theory_hours DECIMAL(6,2) DEFAULT 0.00,
    experiment_hours DECIMAL(6,2) DEFAULT 0.00,
    practice_hours DECIMAL(6,2) DEFAULT 0.00,
    workload_coefficient DECIMAL(5,2) DEFAULT 1.00,
    total_workload DECIMAL(8,2) DEFAULT 0.00,
    salary DECIMAL(10,2) DEFAULT 0.00,
    status INT DEFAULT 0,
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 毕业审核表
CREATE TABLE IF NOT EXISTS edu_graduation_audit (
    id BIGINT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    audit_year INT,
    total_credits DECIMAL(5,2),
    required_credits DECIMAL(5,2),
    elective_credits DECIMAL(5,2),
    gpa DECIMAL(3,2),
    audit_status INT DEFAULT 0,
    audit_result INT DEFAULT 0,
    auditor_id BIGINT,
    audit_time TIMESTAMP,
    audit_remark TEXT,
    degree_eligible INT DEFAULT 0,
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 毕业要求表
CREATE TABLE IF NOT EXISTS edu_graduation_requirement (
    id BIGINT PRIMARY KEY,
    major_id BIGINT NOT NULL,
    requirement_type INT,
    requirement_name VARCHAR(255),
    requirement_value DECIMAL(10,2),
    description TEXT,
    status INT DEFAULT 1,
    sort_order INT DEFAULT 0,
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 预警规则表
CREATE TABLE IF NOT EXISTS edu_warning_rule (
    id BIGINT PRIMARY KEY,
    rule_name VARCHAR(255) NOT NULL,
    warning_type INT,
    warning_level INT,
    condition_expression TEXT,
    trigger_value DECIMAL(10,2),
    description TEXT,
    status INT DEFAULT 1,
    sort_order INT DEFAULT 0,
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 预警处理表
CREATE TABLE IF NOT EXISTS edu_warning_handle (
    id BIGINT PRIMARY KEY,
    warning_id BIGINT NOT NULL,
    handler_id BIGINT,
    handle_action VARCHAR(255),
    handle_result TEXT,
    handle_time TIMESTAMP,
    follow_up_required INT DEFAULT 0,
    next_follow_up_time TIMESTAMP,
    status INT DEFAULT 0,
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 专业变更记录表
CREATE TABLE IF NOT EXISTS edu_major_change_record (
    id BIGINT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    original_major_id BIGINT,
    new_major_id BIGINT,
    change_reason TEXT,
    application_time TIMESTAMP,
    approval_status INT DEFAULT 0,
    approver_id BIGINT,
    approval_time TIMESTAMP,
    approval_remark TEXT,
    effective_date DATE,
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 选课约束表
CREATE TABLE IF NOT EXISTS edu_enrollment_constraint (
    id BIGINT PRIMARY KEY,
    constraint_name VARCHAR(255) NOT NULL,
    constraint_type INT,
    target_type INT,
    target_id BIGINT,
    condition_expression TEXT,
    error_message TEXT,
    status INT DEFAULT 1,
    priority INT DEFAULT 5,
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 选课策略配置表
CREATE TABLE IF NOT EXISTS edu_enrollment_strategy_config (
    id BIGINT PRIMARY KEY,
    config_key VARCHAR(100) NOT NULL UNIQUE,
    config_value TEXT,
    config_type VARCHAR(50),
    description TEXT,
    status INT DEFAULT 1,
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 选课补选记录表
CREATE TABLE IF NOT EXISTS edu_enrollment_supplement_record (
    id BIGINT PRIMARY KEY,
    enrollment_id BIGINT NOT NULL,
    original_course_id BIGINT,
    new_course_id BIGINT,
    supplement_type INT,
    supplement_reason TEXT,
    application_time TIMESTAMP,
    approval_status INT DEFAULT 0,
    approver_id BIGINT,
    approval_time TIMESTAMP,
    approval_remark TEXT,
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 补选窗口配置表
CREATE TABLE IF NOT EXISTS edu_supplement_window_config (
    id BIGINT PRIMARY KEY,
    semester VARCHAR(50) NOT NULL,
    window_name VARCHAR(255),
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    allowed_operations TEXT,
    status INT DEFAULT 1,
    remark TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- ============================================
-- 创建索引
-- ============================================

-- 课程索引
CREATE INDEX IF NOT EXISTS idx_course_code ON edu_course(course_code);
CREATE INDEX IF NOT EXISTS idx_course_teacher ON edu_course(teacher_id);
CREATE INDEX IF NOT EXISTS idx_course_semester ON edu_course(semester);

-- 选课索引
CREATE INDEX IF NOT EXISTS idx_enrollment_student ON edu_enrollment(student_id);
CREATE INDEX IF NOT EXISTS idx_enrollment_course ON edu_enrollment(course_id);
CREATE INDEX IF NOT EXISTS idx_enrollment_semester ON edu_enrollment(semester);
-- H2不支持部分索引（WHERE子句），简化为普通唯一索引
CREATE UNIQUE INDEX IF NOT EXISTS idx_enrollment_unique ON edu_enrollment(student_id, course_id, deleted);

-- 教师索引
CREATE INDEX IF NOT EXISTS idx_teacher_no ON edu_teacher(teacher_no);
CREATE INDEX IF NOT EXISTS idx_teacher_user ON edu_teacher(user_id);
CREATE INDEX IF NOT EXISTS idx_teacher_dept ON edu_teacher(department);

-- 教室索引
CREATE INDEX IF NOT EXISTS idx_classroom_building ON edu_classroom(building);
CREATE INDEX IF NOT EXISTS idx_classroom_type ON edu_classroom(type);

-- 考试索引
CREATE INDEX IF NOT EXISTS idx_exam_course ON edu_exam(course_id);
CREATE INDEX IF NOT EXISTS idx_exam_time ON edu_exam(exam_time);
CREATE INDEX IF NOT EXISTS idx_exam_schedule_date ON edu_exam_schedule(exam_date);

-- 成绩索引
CREATE INDEX IF NOT EXISTS idx_score_student ON edu_score(student_id);
CREATE INDEX IF NOT EXISTS idx_score_course ON edu_score(course_id);
CREATE INDEX IF NOT EXISTS idx_score_semester ON edu_score(semester);

-- 学生索引
CREATE INDEX IF NOT EXISTS idx_student_no ON edu_student_profile(student_no);
CREATE INDEX IF NOT EXISTS idx_student_class ON edu_student_profile(class_id);
CREATE INDEX IF NOT EXISTS idx_student_major ON edu_student_profile(major_id);

-- 班级索引
CREATE INDEX IF NOT EXISTS idx_class_code ON edu_class(class_code);
CREATE INDEX IF NOT EXISTS idx_class_major ON edu_class(major_id);

-- 专业索引
CREATE INDEX IF NOT EXISTS idx_major_code ON edu_major(major_code);
