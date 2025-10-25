-- ==========================================
-- V10  Others
-- 作者: BaSui (自动生成)
-- 日期: 2025-10-24
-- 说明: 共25张表
-- ==========================================

-- 报到流程实体 (CheckinProcess)
CREATE TABLE IF NOT EXISTS checkin_process (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    student_id BIGINT,
    freshman_id BIGINT,
    checkin_year INT,
    status VARCHAR(255),
    finance_status TEXT,
    finance_time TIMESTAMP,
    dorm_status TEXT,
    dorm_time TIMESTAMP,
    education_status TEXT,
    education_time TIMESTAMP,
    library_status TEXT,
    library_time TIMESTAMP,
    card_status TEXT,
    card_time TIMESTAMP,
    photo_status TEXT,
    photo_time TIMESTAMP,
    completion_status TEXT,
    completion_time TIMESTAMP,
    completed_steps INT,
    total_steps INT,
    progress NUMERIC(19,2),
    remark VARCHAR(255)
);

COMMENT ON TABLE checkin_process IS '报到流程实体';
COMMENT ON COLUMN checkin_process.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN checkin_process.create_time IS '创建时间';
COMMENT ON COLUMN checkin_process.update_time IS '更新时间';
COMMENT ON COLUMN checkin_process.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN checkin_process.student_id IS '学生ID';
COMMENT ON COLUMN checkin_process.freshman_id IS '新生ID';
COMMENT ON COLUMN checkin_process.checkin_year IS '报到年份';
COMMENT ON COLUMN checkin_process.status IS '状态：IN_PROGRESS-进行中/COMPLETED-已完成';
COMMENT ON COLUMN checkin_process.finance_status IS '财务缴费状态';
COMMENT ON COLUMN checkin_process.finance_time IS '财务签到时间';
COMMENT ON COLUMN checkin_process.dorm_status IS '宿舍分配状态';
COMMENT ON COLUMN checkin_process.dorm_time IS '宿舍签到时间';
COMMENT ON COLUMN checkin_process.education_status IS '教务报到状态';
COMMENT ON COLUMN checkin_process.education_time IS '教务签到时间';
COMMENT ON COLUMN checkin_process.library_status IS '图书馆开通状态';
COMMENT ON COLUMN checkin_process.library_time IS '图书馆签到时间';
COMMENT ON COLUMN checkin_process.card_status IS '一卡通办理状态';
COMMENT ON COLUMN checkin_process.card_time IS '一卡通签到时间';
COMMENT ON COLUMN checkin_process.photo_status IS '照片采集状态';
COMMENT ON COLUMN checkin_process.photo_time IS '照片签到时间';
COMMENT ON COLUMN checkin_process.completion_status IS '完成报到状态';
COMMENT ON COLUMN checkin_process.completion_time IS '完成报到时间';
COMMENT ON COLUMN checkin_process.completed_steps IS '已完成步骤数';
COMMENT ON COLUMN checkin_process.total_steps IS '总步骤数';
COMMENT ON COLUMN checkin_process.progress IS '进度百分比';
COMMENT ON COLUMN checkin_process.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_checkin_process_student_id ON checkin_process(student_id);
CREATE INDEX IF NOT EXISTS idx_checkin_process_status ON checkin_process(status);
CREATE INDEX IF NOT EXISTS idx_checkin_process_finance_status ON checkin_process(finance_status);
CREATE INDEX IF NOT EXISTS idx_checkin_process_dorm_status ON checkin_process(dorm_status);
CREATE INDEX IF NOT EXISTS idx_checkin_process_education_status ON checkin_process(education_status);
CREATE INDEX IF NOT EXISTS idx_checkin_process_library_status ON checkin_process(library_status);
CREATE INDEX IF NOT EXISTS idx_checkin_process_card_status ON checkin_process(card_status);
CREATE INDEX IF NOT EXISTS idx_checkin_process_photo_status ON checkin_process(photo_status);
CREATE INDEX IF NOT EXISTS idx_checkin_process_completion_status ON checkin_process(completion_status);

-- 投诉建议实体 (Complaint)
CREATE TABLE IF NOT EXISTS complaint (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    query_code VARCHAR(255),
    type VARCHAR(255),
    category VARCHAR(255),
    title VARCHAR(255),
    content VARCHAR(255),
    submitter_name VARCHAR(255),
    submitter_contact VARCHAR(255),
    is_anonymous BOOLEAN,
    status VARCHAR(255),
    assigned_dept_id BIGINT,
    assigned_user_id BIGINT,
    handle_result VARCHAR(255),
    ip_address VARCHAR(255)
);

COMMENT ON TABLE complaint IS '投诉建议实体';
COMMENT ON COLUMN complaint.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN complaint.create_time IS '创建时间';
COMMENT ON COLUMN complaint.update_time IS '更新时间';
COMMENT ON COLUMN complaint.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN complaint.query_code IS '查询码（唯一，用于匿名查询进度）';
COMMENT ON COLUMN complaint.type IS '类型（投诉/建议）';
COMMENT ON COLUMN complaint.category IS '类别';
COMMENT ON COLUMN complaint.title IS '标题';
COMMENT ON COLUMN complaint.content IS '内容';
COMMENT ON COLUMN complaint.submitter_name IS '提交人姓名（可选）';
COMMENT ON COLUMN complaint.submitter_contact IS '提交人联系方式（可选）';
COMMENT ON COLUMN complaint.is_anonymous IS '是否匿名';
COMMENT ON COLUMN complaint.status IS '状态（待处理/处理中/已处理/已关闭）';
COMMENT ON COLUMN complaint.assigned_dept_id IS '分配部门ID';
COMMENT ON COLUMN complaint.assigned_user_id IS '分配用户ID';
COMMENT ON COLUMN complaint.handle_result IS '处理结果';
COMMENT ON COLUMN complaint.ip_address IS 'IP地址';

CREATE INDEX IF NOT EXISTS idx_complaint_type ON complaint(type);
CREATE INDEX IF NOT EXISTS idx_complaint_status ON complaint(status);
CREATE INDEX IF NOT EXISTS idx_complaint_assigned_user_id ON complaint(assigned_user_id);

-- BI看板配置实体 (BiDashboard)
CREATE TABLE IF NOT EXISTS data_bi_dashboard (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    dashboard_code VARCHAR(255),
    dashboard_name VARCHAR(255),
    dashboard_type VARCHAR(255),
    description VARCHAR(255),
    data_source VARCHAR(255),
    chart_config VARCHAR(255),
    refresh_interval INT,
    cache_enabled BOOLEAN,
    cache_duration INT,
    is_public BOOLEAN,
    creator_id BIGINT,
    sort_order INT,
    enabled BOOLEAN
);

COMMENT ON TABLE data_bi_dashboard IS 'BI看板配置实体';
COMMENT ON COLUMN data_bi_dashboard.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN data_bi_dashboard.create_time IS '创建时间';
COMMENT ON COLUMN data_bi_dashboard.update_time IS '更新时间';
COMMENT ON COLUMN data_bi_dashboard.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN data_bi_dashboard.dashboard_code IS '看板编码';
COMMENT ON COLUMN data_bi_dashboard.dashboard_name IS '看板名称';
COMMENT ON COLUMN data_bi_dashboard.dashboard_type IS '看板类型（ENROLLMENT-招生，TEACHING-教学质量，EMPLOYMENT-就业，FINANCE-财务）';
COMMENT ON COLUMN data_bi_dashboard.description IS '看板描述';
COMMENT ON COLUMN data_bi_dashboard.data_source IS '数据源配置（JSON格式）';
COMMENT ON COLUMN data_bi_dashboard.chart_config IS '图表配置（JSON格式，包含图表类型、样式等）';
COMMENT ON COLUMN data_bi_dashboard.refresh_interval IS '刷新频率（分钟）';
COMMENT ON COLUMN data_bi_dashboard.cache_enabled IS '是否启用缓存';
COMMENT ON COLUMN data_bi_dashboard.cache_duration IS '缓存时长（分钟）';
COMMENT ON COLUMN data_bi_dashboard.is_public IS '是否公开（是否对所有用户可见）';
COMMENT ON COLUMN data_bi_dashboard.creator_id IS '创建人ID';
COMMENT ON COLUMN data_bi_dashboard.sort_order IS '排序号';
COMMENT ON COLUMN data_bi_dashboard.enabled IS '是否启用';

CREATE INDEX IF NOT EXISTS idx_data_bi_dashboard_dashboard_type ON data_bi_dashboard(dashboard_type);

-- 学生风险画像实体 (StudentRiskProfile)
CREATE TABLE IF NOT EXISTS data_student_risk_profile (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    student_id BIGINT,
    semester VARCHAR(255),
    fail_risk_score NUMERIC(19,2),
    dropout_risk_score NUMERIC(19,2),
    employment_risk_score NUMERIC(19,2),
    risk_level VARCHAR(255),
    current_gpa NUMERIC(19,2),
    total_failed_courses INT,
    semester_failed_courses INT,
    average_attendance_rate NUMERIC(19,2),
    average_completion_rate NUMERIC(19,2),
    risk_factors VARCHAR(255),
    recommendations VARCHAR(255),
    assessment_time TIMESTAMP,
    next_assessment_time TIMESTAMP
);

COMMENT ON TABLE data_student_risk_profile IS '学生风险画像实体';
COMMENT ON COLUMN data_student_risk_profile.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN data_student_risk_profile.create_time IS '创建时间';
COMMENT ON COLUMN data_student_risk_profile.update_time IS '更新时间';
COMMENT ON COLUMN data_student_risk_profile.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN data_student_risk_profile.student_id IS '学生ID';
COMMENT ON COLUMN data_student_risk_profile.semester IS '学期（如2025-1）';
COMMENT ON COLUMN data_student_risk_profile.fail_risk_score IS '挂科风险分数（0-100，越高风险越大）';
COMMENT ON COLUMN data_student_risk_profile.dropout_risk_score IS '辍学风险分数（0-100，越高风险越大）';
COMMENT ON COLUMN data_student_risk_profile.employment_risk_score IS '就业困难分数（0-100，越高风险越大）';
COMMENT ON COLUMN data_student_risk_profile.risk_level IS '综合风险等级（LOW-低风险，MEDIUM-中风险，HIGH-高风险，CRITICAL-极高风险）';
COMMENT ON COLUMN data_student_risk_profile.current_gpa IS '当前GPA';
COMMENT ON COLUMN data_student_risk_profile.total_failed_courses IS '累计挂科门数';
COMMENT ON COLUMN data_student_risk_profile.semester_failed_courses IS '本学期挂科门数';
COMMENT ON COLUMN data_student_risk_profile.average_attendance_rate IS '平均出勤率（百分比）';
COMMENT ON COLUMN data_student_risk_profile.average_completion_rate IS '平均课程完成度（百分比）';
COMMENT ON COLUMN data_student_risk_profile.risk_factors IS '风险因素分析（JSON格式）';
COMMENT ON COLUMN data_student_risk_profile.recommendations IS '建议措施（JSON格式）';
COMMENT ON COLUMN data_student_risk_profile.assessment_time IS '预警生成时间';
COMMENT ON COLUMN data_student_risk_profile.next_assessment_time IS '下次评估时间';

CREATE INDEX IF NOT EXISTS idx_data_student_risk_profile_student_id ON data_student_risk_profile(student_id);

-- 用户画像实体（学生/教师） (UserProfile)
CREATE TABLE IF NOT EXISTS data_user_profile (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    user_id BIGINT,
    user_type VARCHAR(255),
    learning_ability NUMERIC(19,2),
    self_discipline NUMERIC(19,2),
    activity_score NUMERIC(19,2),
    social_score NUMERIC(19,2),
    interest_tags VARCHAR(255),
    behavior_features VARCHAR(255),
    learning_style VARCHAR(255),
    consumption_habits VARCHAR(255),
    recommended_courses VARCHAR(255),
    similar_users VARCHAR(255),
    profile_update_time TIMESTAMP,
    data_source VARCHAR(255)
);

COMMENT ON TABLE data_user_profile IS '用户画像实体（学生/教师）';
COMMENT ON COLUMN data_user_profile.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN data_user_profile.create_time IS '创建时间';
COMMENT ON COLUMN data_user_profile.update_time IS '更新时间';
COMMENT ON COLUMN data_user_profile.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN data_user_profile.user_id IS '用户ID';
COMMENT ON COLUMN data_user_profile.user_type IS '用户类型（STUDENT-学生，TEACHER-教师）';
COMMENT ON COLUMN data_user_profile.learning_ability IS '学习能力评分（0-100）';
COMMENT ON COLUMN data_user_profile.self_discipline IS '自律性评分（0-100）';
COMMENT ON COLUMN data_user_profile.activity_score IS '活跃度评分（0-100）';
COMMENT ON COLUMN data_user_profile.social_score IS '社交能力评分（0-100）';
COMMENT ON COLUMN data_user_profile.interest_tags IS '兴趣标签（JSON数组，如["编程","数学","体育"]）';
COMMENT ON COLUMN data_user_profile.behavior_features IS '行为特征（JSON格式，记录各种行为模式）';
COMMENT ON COLUMN data_user_profile.learning_style IS '学习风格（VISUAL-视觉型，AUDITORY-听觉型，KINESTHETIC-动觉型，READING-阅读型）';
COMMENT ON COLUMN data_user_profile.consumption_habits IS '消费习惯（JSON格式）';
COMMENT ON COLUMN data_user_profile.recommended_courses IS '推荐课程列表（JSON数组）';
COMMENT ON COLUMN data_user_profile.similar_users IS '相似用户列表（JSON数组，存储用户ID）';
COMMENT ON COLUMN data_user_profile.profile_update_time IS '画像更新时间';
COMMENT ON COLUMN data_user_profile.data_source IS '数据来源（CALCULATED-计算得出，MANUAL-手动录入，AI-AI分析）';

CREATE INDEX IF NOT EXISTS idx_data_user_profile_user_id ON data_user_profile(user_id);
CREATE INDEX IF NOT EXISTS idx_data_user_profile_user_type ON data_user_profile(user_type);

-- 预警规则实体 (WarningRule)
CREATE TABLE IF NOT EXISTS data_warning_rule (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    rule_code VARCHAR(255),
    rule_name VARCHAR(255),
    warning_type VARCHAR(255),
    warning_level INT,
    description VARCHAR(255),
    threshold NUMERIC(19,2),
    conditions VARCHAR(255),
    weight NUMERIC(19,2),
    enabled BOOLEAN,
    priority INT,
    scope VARCHAR(255),
    scope_id BIGINT
);

COMMENT ON TABLE data_warning_rule IS '预警规则实体';
COMMENT ON COLUMN data_warning_rule.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN data_warning_rule.create_time IS '创建时间';
COMMENT ON COLUMN data_warning_rule.update_time IS '更新时间';
COMMENT ON COLUMN data_warning_rule.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN data_warning_rule.rule_code IS '规则编码';
COMMENT ON COLUMN data_warning_rule.rule_name IS '规则名称';
COMMENT ON COLUMN data_warning_rule.warning_type IS '预警类型（FAIL-挂科预警，DROPOUT-辍学预警，EMPLOYMENT-就业困难预警）';
COMMENT ON COLUMN data_warning_rule.warning_level IS '预警等级（1-黄色，2-橙色，3-红色）';
COMMENT ON COLUMN data_warning_rule.description IS '规则描述';
COMMENT ON COLUMN data_warning_rule.threshold IS '阈值（不同规则有不同含义，如GPA阈值、挂科数量阈值等）';
COMMENT ON COLUMN data_warning_rule.conditions IS '规则条件（JSON格式，存储复杂条件）';
COMMENT ON COLUMN data_warning_rule.weight IS '权重（用于综合评分）';
COMMENT ON COLUMN data_warning_rule.enabled IS '是否启用';
COMMENT ON COLUMN data_warning_rule.priority IS '优先级（数字越小优先级越高）';
COMMENT ON COLUMN data_warning_rule.scope IS '适用范围（ALL-所有，MAJOR-专业，CLASS-班级）';
COMMENT ON COLUMN data_warning_rule.scope_id IS '适用对象ID（专业ID或班级ID）';

CREATE INDEX IF NOT EXISTS idx_data_warning_rule_warning_type ON data_warning_rule(warning_type);

-- 部门签到记录实体 (DeptSignRecord)
CREATE TABLE IF NOT EXISTS dept_sign_record (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    process_id BIGINT,
    student_id BIGINT,
    dept_code VARCHAR(255),
    dept_name VARCHAR(255),
    operator_id BIGINT,
    operator_name VARCHAR(255),
    sign_time TIMESTAMP,
    remark VARCHAR(255)
);

COMMENT ON TABLE dept_sign_record IS '部门签到记录实体';
COMMENT ON COLUMN dept_sign_record.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN dept_sign_record.create_time IS '创建时间';
COMMENT ON COLUMN dept_sign_record.update_time IS '更新时间';
COMMENT ON COLUMN dept_sign_record.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN dept_sign_record.process_id IS '报到流程ID';
COMMENT ON COLUMN dept_sign_record.student_id IS '学生ID';
COMMENT ON COLUMN dept_sign_record.dept_code IS '部门代码';
COMMENT ON COLUMN dept_sign_record.dept_name IS '部门名称';
COMMENT ON COLUMN dept_sign_record.operator_id IS '操作员ID';
COMMENT ON COLUMN dept_sign_record.operator_name IS '操作员姓名';
COMMENT ON COLUMN dept_sign_record.sign_time IS '签到时间';
COMMENT ON COLUMN dept_sign_record.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_dept_sign_record_student_id ON dept_sign_record(student_id);

-- 宿舍预分配实体 (DormPreallocation)
CREATE TABLE IF NOT EXISTS dorm_preallocation (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    freshman_id BIGINT,
    dorm_building_id BIGINT,
    dorm_room_id BIGINT,
    bed_no VARCHAR(255),
    status TEXT,
    selection_time TIMESTAMP,
    confirmed_time TIMESTAMP,
    confirmed_by BIGINT,
    remark VARCHAR(255)
);

COMMENT ON TABLE dorm_preallocation IS '宿舍预分配实体';
COMMENT ON COLUMN dorm_preallocation.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN dorm_preallocation.create_time IS '创建时间';
COMMENT ON COLUMN dorm_preallocation.update_time IS '更新时间';
COMMENT ON COLUMN dorm_preallocation.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN dorm_preallocation.freshman_id IS '新生ID';
COMMENT ON COLUMN dorm_preallocation.dorm_building_id IS '宿舍楼ID';
COMMENT ON COLUMN dorm_preallocation.dorm_room_id IS '宿舍房间ID';
COMMENT ON COLUMN dorm_preallocation.bed_no IS '床位号';
COMMENT ON COLUMN dorm_preallocation.status IS '状态';
COMMENT ON COLUMN dorm_preallocation.selection_time IS '选择时间';
COMMENT ON COLUMN dorm_preallocation.confirmed_time IS '确认时间';
COMMENT ON COLUMN dorm_preallocation.confirmed_by IS '确认人ID';
COMMENT ON COLUMN dorm_preallocation.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_dorm_preallocation_status ON dorm_preallocation(status);

-- 考勤记录实体 (Attendance)
CREATE TABLE IF NOT EXISTS edu_attendance (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    course_id BIGINT,
    student_id BIGINT,
    student_name VARCHAR(255),
    teacher_id BIGINT,
    schedule_id BIGINT,
    attendance_date DATE,
    attendance_status VARCHAR(255),
    check_in_method VARCHAR(255),
    check_in_time TIMESTAMP,
    check_in_location VARCHAR(255),
    sign_code VARCHAR(255),
    leave_request_id BIGINT,
    late_minutes INT,
    is_warned BOOLEAN,
    remark VARCHAR(255)
);

COMMENT ON TABLE edu_attendance IS '考勤记录实体';
COMMENT ON COLUMN edu_attendance.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN edu_attendance.create_time IS '创建时间';
COMMENT ON COLUMN edu_attendance.update_time IS '更新时间';
COMMENT ON COLUMN edu_attendance.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN edu_attendance.course_id IS '课程ID';
COMMENT ON COLUMN edu_attendance.student_id IS '学生ID';
COMMENT ON COLUMN edu_attendance.student_name IS '学生姓名（冗余字段）';
COMMENT ON COLUMN edu_attendance.teacher_id IS '任课教师ID';
COMMENT ON COLUMN edu_attendance.schedule_id IS '课程排课ID（关联课程时间表，预留字段）';
COMMENT ON COLUMN edu_attendance.attendance_date IS '考勤日期';
COMMENT ON COLUMN edu_attendance.attendance_status IS '考勤状态: PRESENT(正常), LATE(迟到), EARLY_LEAVE(早退), ABSENT(旷课), LEAVE(请假)';
COMMENT ON COLUMN edu_attendance.check_in_method IS '签到方式: SIGN_CODE(签到码), GPS(GPS定位), FACE(人脸识别), MANUAL(手动点名)';
COMMENT ON COLUMN edu_attendance.check_in_time IS '签到时间';
COMMENT ON COLUMN edu_attendance.check_in_location IS '签到位置（GPS坐标：经度,纬度）';
COMMENT ON COLUMN edu_attendance.sign_code IS '签到码（6位随机码）';
COMMENT ON COLUMN edu_attendance.leave_request_id IS '请假申请ID（如果是请假状态）';
COMMENT ON COLUMN edu_attendance.late_minutes IS '迟到分钟数';
COMMENT ON COLUMN edu_attendance.is_warned IS '是否已预警（旷课达到阈值）';
COMMENT ON COLUMN edu_attendance.remark IS '备注（迟到原因、旷课说明等）';

CREATE INDEX IF NOT EXISTS idx_edu_attendance_student_id ON edu_attendance(student_id);
CREATE INDEX IF NOT EXISTS idx_edu_attendance_teacher_id ON edu_attendance(teacher_id);
CREATE INDEX IF NOT EXISTS idx_edu_attendance_attendance_status ON edu_attendance(attendance_status);

-- 请假申请实体 (LeaveRequest)
CREATE TABLE IF NOT EXISTS edu_leave_request (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    student_id BIGINT,
    student_name VARCHAR(255),
    student_no VARCHAR(255),
    class_name VARCHAR(255),
    leave_type VARCHAR(255),
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    leave_days NUMERIC(19,2),
    reason VARCHAR(255),
    attachment_ids VARCHAR(255),
    status VARCHAR(255),
    approver_id BIGINT,
    approver_name VARCHAR(255),
    approve_time TIMESTAMP,
    approve_comment VARCHAR(255),
    is_used BOOLEAN,
    used_count INT
);

COMMENT ON TABLE edu_leave_request IS '请假申请实体';
COMMENT ON COLUMN edu_leave_request.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN edu_leave_request.create_time IS '创建时间';
COMMENT ON COLUMN edu_leave_request.update_time IS '更新时间';
COMMENT ON COLUMN edu_leave_request.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN edu_leave_request.student_id IS '学生ID';
COMMENT ON COLUMN edu_leave_request.student_name IS '学生姓名';
COMMENT ON COLUMN edu_leave_request.student_no IS '学号';
COMMENT ON COLUMN edu_leave_request.class_name IS '班级名称';
COMMENT ON COLUMN edu_leave_request.leave_type IS '请假类型: PERSONAL(事假), SICK(病假), OFFICIAL(公假)';
COMMENT ON COLUMN edu_leave_request.start_time IS '请假开始时间';
COMMENT ON COLUMN edu_leave_request.end_time IS '请假结束时间';
COMMENT ON COLUMN edu_leave_request.leave_days IS '请假天数（支持0.5天）';
COMMENT ON COLUMN edu_leave_request.reason IS '请假原因';
COMMENT ON COLUMN edu_leave_request.attachment_ids IS '附件ID列表（逗号分隔，如医院证明）';
COMMENT ON COLUMN edu_leave_request.status IS '审批状态: PENDING(待审批), APPROVED(已通过), REJECTED(已拒绝), CANCELLED(已取消)';
COMMENT ON COLUMN edu_leave_request.approver_id IS '审批人ID（辅导员/班主任）';
COMMENT ON COLUMN edu_leave_request.approver_name IS '审批人姓名';
COMMENT ON COLUMN edu_leave_request.approve_time IS '审批时间';
COMMENT ON COLUMN edu_leave_request.approve_comment IS '审批意见';
COMMENT ON COLUMN edu_leave_request.is_used IS '是否已使用（是否已关联考勤记录）';
COMMENT ON COLUMN edu_leave_request.used_count IS '已使用次数（可能请假多节课）';

CREATE INDEX IF NOT EXISTS idx_edu_leave_request_student_id ON edu_leave_request(student_id);
CREATE INDEX IF NOT EXISTS idx_edu_leave_request_leave_type ON edu_leave_request(leave_type);
CREATE INDEX IF NOT EXISTS idx_edu_leave_request_status ON edu_leave_request(status);

-- 签到码实体 (SignCode)
CREATE TABLE IF NOT EXISTS edu_sign_code (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    course_id BIGINT,
    course_name VARCHAR(255),
    teacher_id BIGINT,
    teacher_name VARCHAR(255),
    sign_code VARCHAR(255),
    valid_start_time TIMESTAMP,
    valid_end_time TIMESTAMP,
    is_active BOOLEAN,
    total_students INT,
    checked_students INT
);

COMMENT ON TABLE edu_sign_code IS '签到码实体';
COMMENT ON COLUMN edu_sign_code.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN edu_sign_code.create_time IS '创建时间';
COMMENT ON COLUMN edu_sign_code.update_time IS '更新时间';
COMMENT ON COLUMN edu_sign_code.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN edu_sign_code.course_id IS '课程ID';
COMMENT ON COLUMN edu_sign_code.course_name IS '课程名称（冗余）';
COMMENT ON COLUMN edu_sign_code.teacher_id IS '教师ID';
COMMENT ON COLUMN edu_sign_code.teacher_name IS '教师姓名（冗余）';
COMMENT ON COLUMN edu_sign_code.sign_code IS '6位签到码';
COMMENT ON COLUMN edu_sign_code.valid_start_time IS '有效开始时间';
COMMENT ON COLUMN edu_sign_code.valid_end_time IS '有效结束时间（通常5分钟）';
COMMENT ON COLUMN edu_sign_code.is_active IS '是否激活';
COMMENT ON COLUMN edu_sign_code.total_students IS '应到学生数';
COMMENT ON COLUMN edu_sign_code.checked_students IS '已签到学生数';

CREATE INDEX IF NOT EXISTS idx_edu_sign_code_teacher_id ON edu_sign_code(teacher_id);

-- 工单流转日志实体 (FeedbackWorkflowLog)
CREATE TABLE IF NOT EXISTS feedback_workflow_log (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    feedback_type VARCHAR(255),
    feedback_id BIGINT,
    action VARCHAR(255),
    operator_id BIGINT,
    operator_name VARCHAR(255),
    remark VARCHAR(255)
);

COMMENT ON TABLE feedback_workflow_log IS '工单流转日志实体';
COMMENT ON COLUMN feedback_workflow_log.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN feedback_workflow_log.create_time IS '创建时间';
COMMENT ON COLUMN feedback_workflow_log.update_time IS '更新时间';
COMMENT ON COLUMN feedback_workflow_log.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN feedback_workflow_log.feedback_type IS '反馈类型（leader_mailbox/complaint/supervision）';
COMMENT ON COLUMN feedback_workflow_log.feedback_id IS '反馈记录ID';
COMMENT ON COLUMN feedback_workflow_log.action IS '操作动作（提交/分配/处理/回复/关闭）';
COMMENT ON COLUMN feedback_workflow_log.operator_id IS '操作人ID';
COMMENT ON COLUMN feedback_workflow_log.operator_name IS '操作人姓名';
COMMENT ON COLUMN feedback_workflow_log.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_feedback_workflow_log_feedback_type ON feedback_workflow_log(feedback_type);

-- 新生信息实体 (FreshmanInfo)
CREATE TABLE IF NOT EXISTS freshman_info (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    name VARCHAR(255),
    id_card VARCHAR(255),
    gender INT,
    birth_date DATE,
    admission_ticket_no VARCHAR(255),
    admission_year INT,
    major_id BIGINT,
    class_id BIGINT,
    student_no VARCHAR(255),
    phone VARCHAR(255),
    email VARCHAR(255),
    photo_url VARCHAR(255),
    home_address VARCHAR(255),
    parent_name VARCHAR(255),
    parent_phone VARCHAR(255),
    parent_relation VARCHAR(255),
    need_pickup BOOLEAN,
    arrival_station VARCHAR(255),
    arrival_date DATE,
    arrival_time TIME,
    is_arrived BOOLEAN,
    actual_arrival_time TIMESTAMP,
    status TEXT,
    auditor_id BIGINT,
    audit_time TIMESTAMP,
    audit_comment VARCHAR(255),
    remark VARCHAR(255)
);

COMMENT ON TABLE freshman_info IS '新生信息实体';
COMMENT ON COLUMN freshman_info.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN freshman_info.create_time IS '创建时间';
COMMENT ON COLUMN freshman_info.update_time IS '更新时间';
COMMENT ON COLUMN freshman_info.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN freshman_info.name IS '姓名';
COMMENT ON COLUMN freshman_info.id_card IS '身份证号';
COMMENT ON COLUMN freshman_info.gender IS '性别 (0-女 1-男)';
COMMENT ON COLUMN freshman_info.birth_date IS '出生日期';
COMMENT ON COLUMN freshman_info.admission_ticket_no IS '高考准考证号';
COMMENT ON COLUMN freshman_info.admission_year IS '录取年份';
COMMENT ON COLUMN freshman_info.major_id IS '专业ID';
COMMENT ON COLUMN freshman_info.class_id IS '班级ID';
COMMENT ON COLUMN freshman_info.student_no IS '学号';
COMMENT ON COLUMN freshman_info.phone IS '手机号';
COMMENT ON COLUMN freshman_info.email IS '邮箱';
COMMENT ON COLUMN freshman_info.photo_url IS '照片URL';
COMMENT ON COLUMN freshman_info.home_address IS '家庭地址';
COMMENT ON COLUMN freshman_info.parent_name IS '家长姓名';
COMMENT ON COLUMN freshman_info.parent_phone IS '家长电话';
COMMENT ON COLUMN freshman_info.parent_relation IS '家长关系';
COMMENT ON COLUMN freshman_info.need_pickup IS '是否需要接站';
COMMENT ON COLUMN freshman_info.arrival_station IS '到达车站';
COMMENT ON COLUMN freshman_info.arrival_date IS '到达日期';
COMMENT ON COLUMN freshman_info.arrival_time IS '到达时间';
COMMENT ON COLUMN freshman_info.is_arrived IS '是否已到校';
COMMENT ON COLUMN freshman_info.actual_arrival_time IS '实际到校时间';
COMMENT ON COLUMN freshman_info.status IS '状态';
COMMENT ON COLUMN freshman_info.auditor_id IS '审核人ID';
COMMENT ON COLUMN freshman_info.audit_time IS '审核时间';
COMMENT ON COLUMN freshman_info.audit_comment IS '审核意见';
COMMENT ON COLUMN freshman_info.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_freshman_info_status ON freshman_info(status);

-- API调用日志实体 (ApiCallLog)
CREATE TABLE IF NOT EXISTS gateway_api_call_log (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    app_id VARCHAR(255),
    api_path VARCHAR(255),
    http_method VARCHAR(255),
    request_params VARCHAR(255),
    response_status INT,
    response_time INT,
    success BOOLEAN,
    error_message VARCHAR(255),
    client_ip VARCHAR(255),
    user_agent VARCHAR(255),
    created_at TIMESTAMP
);

COMMENT ON TABLE gateway_api_call_log IS 'API调用日志实体';
COMMENT ON COLUMN gateway_api_call_log.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN gateway_api_call_log.create_time IS '创建时间';
COMMENT ON COLUMN gateway_api_call_log.update_time IS '更新时间';
COMMENT ON COLUMN gateway_api_call_log.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN gateway_api_call_log.app_id IS '应用ID';
COMMENT ON COLUMN gateway_api_call_log.api_path IS 'API路径';
COMMENT ON COLUMN gateway_api_call_log.http_method IS 'HTTP方法';
COMMENT ON COLUMN gateway_api_call_log.request_params IS '请求参数';
COMMENT ON COLUMN gateway_api_call_log.response_status IS '响应状态码';
COMMENT ON COLUMN gateway_api_call_log.response_time IS '响应时间（毫秒）';
COMMENT ON COLUMN gateway_api_call_log.success IS '是否成功';
COMMENT ON COLUMN gateway_api_call_log.error_message IS '错误信息';
COMMENT ON COLUMN gateway_api_call_log.client_ip IS '客户端IP';
COMMENT ON COLUMN gateway_api_call_log.user_agent IS 'User-Agent';
COMMENT ON COLUMN gateway_api_call_log.created_at IS '创建时间';

CREATE INDEX IF NOT EXISTS idx_gateway_api_call_log_response_status ON gateway_api_call_log(response_status);

-- API密钥实体 (ApiKey)
CREATE TABLE IF NOT EXISTS gateway_api_key (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    app_id VARCHAR(255),
    api_key VARCHAR(255),
    api_secret VARCHAR(255),
    app_name VARCHAR(255),
    status TEXT,
    permissions VARCHAR(255),
    rate_limit INT,
    expired_at TIMESTAMP,
    created_by VARCHAR(255),
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

COMMENT ON TABLE gateway_api_key IS 'API密钥实体';
COMMENT ON COLUMN gateway_api_key.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN gateway_api_key.create_time IS '创建时间';
COMMENT ON COLUMN gateway_api_key.update_time IS '更新时间';
COMMENT ON COLUMN gateway_api_key.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN gateway_api_key.app_id IS '应用ID（唯一标识）';
COMMENT ON COLUMN gateway_api_key.api_key IS 'API密钥';
COMMENT ON COLUMN gateway_api_key.api_secret IS 'API密钥Secret（加密存储）';
COMMENT ON COLUMN gateway_api_key.app_name IS '应用名称';
COMMENT ON COLUMN gateway_api_key.status IS '状态';
COMMENT ON COLUMN gateway_api_key.permissions IS '权限列表（JSON格式）';
COMMENT ON COLUMN gateway_api_key.rate_limit IS '限流配置 - 每分钟请求数';
COMMENT ON COLUMN gateway_api_key.expired_at IS '过期时间';
COMMENT ON COLUMN gateway_api_key.created_by IS '创建人';
COMMENT ON COLUMN gateway_api_key.created_at IS '创建时间';
COMMENT ON COLUMN gateway_api_key.updated_at IS '更新时间';

CREATE INDEX IF NOT EXISTS idx_gateway_api_key_status ON gateway_api_key(status);

-- 开放平台应用实体 (OpenApp)
CREATE TABLE IF NOT EXISTS gateway_open_app (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    app_id VARCHAR(255),
    app_name VARCHAR(255),
    app_desc VARCHAR(255),
    app_logo VARCHAR(255),
    company_name VARCHAR(255),
    contact_person VARCHAR(255),
    contact_email VARCHAR(255),
    contact_phone VARCHAR(255),
    status TEXT,
    reject_reason VARCHAR(255),
    approved_by VARCHAR(255),
    approved_at TIMESTAMP,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

COMMENT ON TABLE gateway_open_app IS '开放平台应用实体';
COMMENT ON COLUMN gateway_open_app.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN gateway_open_app.create_time IS '创建时间';
COMMENT ON COLUMN gateway_open_app.update_time IS '更新时间';
COMMENT ON COLUMN gateway_open_app.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN gateway_open_app.app_id IS '应用ID（唯一标识，与API Key关联）';
COMMENT ON COLUMN gateway_open_app.app_name IS '应用名称';
COMMENT ON COLUMN gateway_open_app.app_desc IS '应用描述';
COMMENT ON COLUMN gateway_open_app.app_logo IS '应用Logo URL';
COMMENT ON COLUMN gateway_open_app.company_name IS '公司名称';
COMMENT ON COLUMN gateway_open_app.contact_person IS '联系人';
COMMENT ON COLUMN gateway_open_app.contact_email IS '联系邮箱';
COMMENT ON COLUMN gateway_open_app.contact_phone IS '联系电话';
COMMENT ON COLUMN gateway_open_app.status IS '状态';
COMMENT ON COLUMN gateway_open_app.reject_reason IS '拒绝原因';
COMMENT ON COLUMN gateway_open_app.approved_by IS '审核人';
COMMENT ON COLUMN gateway_open_app.approved_at IS '审核时间';
COMMENT ON COLUMN gateway_open_app.created_at IS '创建时间';
COMMENT ON COLUMN gateway_open_app.updated_at IS '更新时间';

CREATE INDEX IF NOT EXISTS idx_gateway_open_app_status ON gateway_open_app(status);

-- 毕业证书实体 (GraduationCertificate)
CREATE TABLE IF NOT EXISTS graduation_certificate (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    checkout_id BIGINT,
    student_id BIGINT,
    student_no VARCHAR(255),
    student_name VARCHAR(255),
    certificate_no VARCHAR(255),
    degree_type TEXT,
    major_name VARCHAR(255),
    graduation_year INT,
    issue_date DATE,
    issuer_id BIGINT,
    issuer_name VARCHAR(255),
    certificate_url VARCHAR(255),
    qr_code_url VARCHAR(255),
    verification_code VARCHAR(255),
    remark VARCHAR(255)
);

COMMENT ON TABLE graduation_certificate IS '毕业证书实体';
COMMENT ON COLUMN graduation_certificate.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN graduation_certificate.create_time IS '创建时间';
COMMENT ON COLUMN graduation_certificate.update_time IS '更新时间';
COMMENT ON COLUMN graduation_certificate.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN graduation_certificate.checkout_id IS '离校申请ID';
COMMENT ON COLUMN graduation_certificate.student_id IS '学生ID';
COMMENT ON COLUMN graduation_certificate.student_no IS '学号';
COMMENT ON COLUMN graduation_certificate.student_name IS '姓名';
COMMENT ON COLUMN graduation_certificate.certificate_no IS '毕业证编号';
COMMENT ON COLUMN graduation_certificate.degree_type IS '学位类型';
COMMENT ON COLUMN graduation_certificate.major_name IS '专业名称';
COMMENT ON COLUMN graduation_certificate.graduation_year IS '毕业年份';
COMMENT ON COLUMN graduation_certificate.issue_date IS '发放日期';
COMMENT ON COLUMN graduation_certificate.issuer_id IS '发放人ID';
COMMENT ON COLUMN graduation_certificate.issuer_name IS '发放人姓名';
COMMENT ON COLUMN graduation_certificate.certificate_url IS '电子证书URL';
COMMENT ON COLUMN graduation_certificate.qr_code_url IS '二维码URL';
COMMENT ON COLUMN graduation_certificate.verification_code IS '验证码';
COMMENT ON COLUMN graduation_certificate.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_graduation_certificate_student_id ON graduation_certificate(student_id);
CREATE INDEX IF NOT EXISTS idx_graduation_certificate_degree_type ON graduation_certificate(degree_type);

-- 离校申请实体 (GraduationCheckout)
CREATE TABLE IF NOT EXISTS graduation_checkout (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    student_id BIGINT,
    student_no VARCHAR(255),
    student_name VARCHAR(255),
    major_id BIGINT,
    graduation_year INT,
    status TEXT,
    apply_time TIMESTAMP,
    library_clearance TEXT,
    library_time TIMESTAMP,
    library_reason VARCHAR(255),
    finance_clearance TEXT,
    finance_time TIMESTAMP,
    finance_reason VARCHAR(255),
    dorm_clearance TEXT,
    dorm_time TIMESTAMP,
    dorm_reason VARCHAR(255),
    education_clearance TEXT,
    education_time TIMESTAMP,
    education_reason VARCHAR(255),
    student_affairs_clearance TEXT,
    student_affairs_time TIMESTAMP,
    student_affairs_reason VARCHAR(255),
    certificate_issued BOOLEAN,
    certificate_time TIMESTAMP,
    cleared_depts INT,
    total_depts INT,
    progress NUMERIC(19,2)
);

COMMENT ON TABLE graduation_checkout IS '离校申请实体';
COMMENT ON COLUMN graduation_checkout.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN graduation_checkout.create_time IS '创建时间';
COMMENT ON COLUMN graduation_checkout.update_time IS '更新时间';
COMMENT ON COLUMN graduation_checkout.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN graduation_checkout.student_id IS '学生ID';
COMMENT ON COLUMN graduation_checkout.student_no IS '学号';
COMMENT ON COLUMN graduation_checkout.student_name IS '姓名';
COMMENT ON COLUMN graduation_checkout.major_id IS '专业ID';
COMMENT ON COLUMN graduation_checkout.graduation_year IS '毕业年份';
COMMENT ON COLUMN graduation_checkout.status IS '状态';
COMMENT ON COLUMN graduation_checkout.apply_time IS '申请时间';
COMMENT ON COLUMN graduation_checkout.library_clearance IS '图书馆清退状态';
COMMENT ON COLUMN graduation_checkout.library_time IS '图书馆清退时间';
COMMENT ON COLUMN graduation_checkout.library_reason IS '图书馆备注';
COMMENT ON COLUMN graduation_checkout.finance_clearance IS '财务清退状态';
COMMENT ON COLUMN graduation_checkout.finance_time IS '财务清退时间';
COMMENT ON COLUMN graduation_checkout.finance_reason IS '财务备注';
COMMENT ON COLUMN graduation_checkout.dorm_clearance IS '宿舍清退状态';
COMMENT ON COLUMN graduation_checkout.dorm_time IS '宿舍清退时间';
COMMENT ON COLUMN graduation_checkout.dorm_reason IS '宿舍备注';
COMMENT ON COLUMN graduation_checkout.education_clearance IS '教务清退状态';
COMMENT ON COLUMN graduation_checkout.education_time IS '教务清退时间';
COMMENT ON COLUMN graduation_checkout.education_reason IS '教务备注';
COMMENT ON COLUMN graduation_checkout.student_affairs_clearance IS '学生处清退状态';
COMMENT ON COLUMN graduation_checkout.student_affairs_time IS '学生处清退时间';
COMMENT ON COLUMN graduation_checkout.student_affairs_reason IS '学生处备注';
COMMENT ON COLUMN graduation_checkout.certificate_issued IS '是否已发放毕业证';
COMMENT ON COLUMN graduation_checkout.certificate_time IS '发放毕业证时间';
COMMENT ON COLUMN graduation_checkout.cleared_depts IS '已清退部门数';
COMMENT ON COLUMN graduation_checkout.total_depts IS '总部门数';
COMMENT ON COLUMN graduation_checkout.progress IS '进度百分比';

CREATE INDEX IF NOT EXISTS idx_graduation_checkout_student_id ON graduation_checkout(student_id);
CREATE INDEX IF NOT EXISTS idx_graduation_checkout_status ON graduation_checkout(status);

-- 绿色通道申请实体 (GreenChannelApplication)
CREATE TABLE IF NOT EXISTS green_channel_application (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    student_id BIGINT,
    freshman_id BIGINT,
    academic_year VARCHAR(255),
    semester INT,
    application_reason VARCHAR(255),
    family_situation VARCHAR(255),
    defer_amount NUMERIC(19,2),
    defer_deadline DATE,
    actual_pay_amount NUMERIC(19,2),
    actual_pay_time TIMESTAMP,
    is_paid BOOLEAN,
    status TEXT,
    approver_id BIGINT,
    approver_name VARCHAR(255),
    approve_time TIMESTAMP,
    approve_comment VARCHAR(255)
);

COMMENT ON TABLE green_channel_application IS '绿色通道申请实体';
COMMENT ON COLUMN green_channel_application.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN green_channel_application.create_time IS '创建时间';
COMMENT ON COLUMN green_channel_application.update_time IS '更新时间';
COMMENT ON COLUMN green_channel_application.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN green_channel_application.student_id IS '学生ID';
COMMENT ON COLUMN green_channel_application.freshman_id IS '新生ID（可为空，老生申请时为空）';
COMMENT ON COLUMN green_channel_application.academic_year IS '学年（如：2024-2025）';
COMMENT ON COLUMN green_channel_application.semester IS '学期 (1-第一学期 2-第二学期)';
COMMENT ON COLUMN green_channel_application.application_reason IS '申请原因';
COMMENT ON COLUMN green_channel_application.family_situation IS '家庭情况说明';
COMMENT ON COLUMN green_channel_application.defer_amount IS '缓缴金额';
COMMENT ON COLUMN green_channel_application.defer_deadline IS '缓缴截止日期';
COMMENT ON COLUMN green_channel_application.actual_pay_amount IS '实际缴费金额';
COMMENT ON COLUMN green_channel_application.actual_pay_time IS '实际缴费时间';
COMMENT ON COLUMN green_channel_application.is_paid IS '是否已缴清';
COMMENT ON COLUMN green_channel_application.status IS '状态';
COMMENT ON COLUMN green_channel_application.approver_id IS '审批人ID';
COMMENT ON COLUMN green_channel_application.approver_name IS '审批人姓名';
COMMENT ON COLUMN green_channel_application.approve_time IS '审批时间';
COMMENT ON COLUMN green_channel_application.approve_comment IS '审批意见';

CREATE INDEX IF NOT EXISTS idx_green_channel_application_student_id ON green_channel_application(student_id);
CREATE INDEX IF NOT EXISTS idx_green_channel_application_status ON green_channel_application(status);

-- 领导信箱实体 (LeaderMailbox)
CREATE TABLE IF NOT EXISTS leader_mailbox (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    query_code VARCHAR(255),
    title VARCHAR(255),
    content VARCHAR(255),
    category VARCHAR(255),
    submitter_name VARCHAR(255),
    submitter_contact VARCHAR(255),
    is_anonymous BOOLEAN,
    status VARCHAR(255),
    assigned_dept_id BIGINT,
    assigned_user_id BIGINT,
    reply_content VARCHAR(255),
    reply_at TIMESTAMP,
    satisfaction_score INT,
    ip_address VARCHAR(255)
);

COMMENT ON TABLE leader_mailbox IS '领导信箱实体';
COMMENT ON COLUMN leader_mailbox.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN leader_mailbox.create_time IS '创建时间';
COMMENT ON COLUMN leader_mailbox.update_time IS '更新时间';
COMMENT ON COLUMN leader_mailbox.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN leader_mailbox.query_code IS '查询码（唯一，用于匿名查询进度）';
COMMENT ON COLUMN leader_mailbox.title IS '标题';
COMMENT ON COLUMN leader_mailbox.content IS '内容';
COMMENT ON COLUMN leader_mailbox.category IS '类别（教学/管理/后勤/其他）';
COMMENT ON COLUMN leader_mailbox.submitter_name IS '提交人姓名（可选）';
COMMENT ON COLUMN leader_mailbox.submitter_contact IS '提交人联系方式（可选）';
COMMENT ON COLUMN leader_mailbox.is_anonymous IS '是否匿名';
COMMENT ON COLUMN leader_mailbox.status IS '状态（待处理/处理中/已回复/已关闭）';
COMMENT ON COLUMN leader_mailbox.assigned_dept_id IS '分配部门ID';
COMMENT ON COLUMN leader_mailbox.assigned_user_id IS '分配用户ID';
COMMENT ON COLUMN leader_mailbox.reply_content IS '回复内容';
COMMENT ON COLUMN leader_mailbox.reply_at IS '回复时间';
COMMENT ON COLUMN leader_mailbox.satisfaction_score IS '满意度评分（1-5分）';
COMMENT ON COLUMN leader_mailbox.ip_address IS 'IP地址';

CREATE INDEX IF NOT EXISTS idx_leader_mailbox_status ON leader_mailbox(status);
CREATE INDEX IF NOT EXISTS idx_leader_mailbox_assigned_user_id ON leader_mailbox(assigned_user_id);

-- 家庭经济情况信息实体类 (FamilyEconomicInfo)
CREATE TABLE IF NOT EXISTS sfa_family_economic_info (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    student_id BIGINT,
    student_name VARCHAR(255),
    student_no VARCHAR(255),
    academic_year VARCHAR(255),
    family_members INT,
    annual_income NUMERIC(19,2),
    income_source VARCHAR(255),
    per_capita_income NUMERIC(19,2),
    has_serious_illness BOOLEAN,
    has_disability BOOLEAN,
    students_count INT,
    dependents_count INT,
    is_orphan BOOLEAN,
    is_martyr_child BOOLEAN,
    is_single_parent BOOLEAN,
    has_self_disability BOOLEAN,
    province_code VARCHAR(255),
    city_code VARCHAR(255),
    county_code VARCHAR(255),
    is_poverty_county BOOLEAN,
    poverty_level TEXT,
    housing_status TEXT,
    has_emergency BOOLEAN,
    emergency_description VARCHAR(255),
    other_difficulties VARCHAR(255),
    attachments VARCHAR(255),
    difficulty_score INT,
    difficulty_level TEXT,
    score_details VARCHAR(255),
    verify_status TEXT,
    verifier_id BIGINT,
    verifier_name VARCHAR(255),
    verify_comment VARCHAR(255),
    verify_time TIMESTAMP,
    remark VARCHAR(255),
    create_by BIGINT,
    update_by BIGINT
);

COMMENT ON TABLE sfa_family_economic_info IS '家庭经济情况信息实体类';
COMMENT ON COLUMN sfa_family_economic_info.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN sfa_family_economic_info.create_time IS '创建时间';
COMMENT ON COLUMN sfa_family_economic_info.update_time IS '更新时间';
COMMENT ON COLUMN sfa_family_economic_info.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN sfa_family_economic_info.student_id IS '学生ID';
COMMENT ON COLUMN sfa_family_economic_info.student_name IS '学生姓名';
COMMENT ON COLUMN sfa_family_economic_info.student_no IS '学号';
COMMENT ON COLUMN sfa_family_economic_info.academic_year IS '学年';
COMMENT ON COLUMN sfa_family_economic_info.family_members IS '家庭人口数';
COMMENT ON COLUMN sfa_family_economic_info.annual_income IS '家庭年收入（元）';
COMMENT ON COLUMN sfa_family_economic_info.income_source IS '主要收入来源';
COMMENT ON COLUMN sfa_family_economic_info.per_capita_income IS '人均年收入（元，自动计算）';
COMMENT ON COLUMN sfa_family_economic_info.has_serious_illness IS '家中是否有重病患者';
COMMENT ON COLUMN sfa_family_economic_info.has_disability IS '家中是否有残疾人';
COMMENT ON COLUMN sfa_family_economic_info.students_count IS '家中同时就读学生人数';
COMMENT ON COLUMN sfa_family_economic_info.dependents_count IS '需要抚养/赡养的人数';
COMMENT ON COLUMN sfa_family_economic_info.is_orphan IS '是否孤儿';
COMMENT ON COLUMN sfa_family_economic_info.is_martyr_child IS '是否烈士子女';
COMMENT ON COLUMN sfa_family_economic_info.is_single_parent IS '是否单亲家庭';
COMMENT ON COLUMN sfa_family_economic_info.has_self_disability IS '本人是否残疾';
COMMENT ON COLUMN sfa_family_economic_info.province_code IS '省份代码';
COMMENT ON COLUMN sfa_family_economic_info.city_code IS '城市代码';
COMMENT ON COLUMN sfa_family_economic_info.county_code IS '县区代码';
COMMENT ON COLUMN sfa_family_economic_info.is_poverty_county IS '是否贫困县';
COMMENT ON COLUMN sfa_family_economic_info.poverty_level IS '贫困等级（NATIONAL/PROVINCIAL/REMOTE/NONE）';
COMMENT ON COLUMN sfa_family_economic_info.housing_status IS '住房状况（NO_HOUSE/DILAPIDATED/RENTED/OWNED）';
COMMENT ON COLUMN sfa_family_economic_info.has_emergency IS '是否有突发变故';
COMMENT ON COLUMN sfa_family_economic_info.emergency_description IS '突发变故说明';
COMMENT ON COLUMN sfa_family_economic_info.other_difficulties IS '其他困难说明';
COMMENT ON COLUMN sfa_family_economic_info.attachments IS '证明材料（文件路径，逗号分隔）';
COMMENT ON COLUMN sfa_family_economic_info.difficulty_score IS '困难评分（0-100，分数越低越困难）';
COMMENT ON COLUMN sfa_family_economic_info.difficulty_level IS '困难等级（SPECIAL/DIFFICULT/GENERAL/NONE）';
COMMENT ON COLUMN sfa_family_economic_info.score_details IS '评分详情（JSON格式，记录各维度得分）';
COMMENT ON COLUMN sfa_family_economic_info.verify_status IS '审核状态（PENDING/APPROVED/REJECTED）';
COMMENT ON COLUMN sfa_family_economic_info.verifier_id IS '审核人ID';
COMMENT ON COLUMN sfa_family_economic_info.verifier_name IS '审核人姓名';
COMMENT ON COLUMN sfa_family_economic_info.verify_comment IS '审核意见';
COMMENT ON COLUMN sfa_family_economic_info.verify_time IS '审核时间';
COMMENT ON COLUMN sfa_family_economic_info.remark IS '备注';
COMMENT ON COLUMN sfa_family_economic_info.create_by IS '创建人ID';
COMMENT ON COLUMN sfa_family_economic_info.update_by IS '更新人ID';

CREATE INDEX IF NOT EXISTS idx_sfa_family_economic_info_student_id ON sfa_family_economic_info(student_id);
CREATE INDEX IF NOT EXISTS idx_sfa_family_economic_info_housing_status ON sfa_family_economic_info(housing_status);
CREATE INDEX IF NOT EXISTS idx_sfa_family_economic_info_verify_status ON sfa_family_economic_info(verify_status);

-- 奖学金设置实体类 (Scholarship)
CREATE TABLE IF NOT EXISTS sfa_scholarship (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    name VARCHAR(255),
    level TEXT,
    amount NUMERIC(19,2),
    academic_year VARCHAR(255),
    semester VARCHAR(255),
    criteria VARCHAR(255),
    gpa_requirement NUMERIC(19,2),
    evaluation_requirement NUMERIC(19,2),
    quota INT,
    used_quota INT,
    application_start_time TIMESTAMP,
    application_end_time TIMESTAMP,
    status TEXT,
    remark VARCHAR(255),
    create_by BIGINT,
    update_by BIGINT
);

COMMENT ON TABLE sfa_scholarship IS '奖学金设置实体类';
COMMENT ON COLUMN sfa_scholarship.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN sfa_scholarship.create_time IS '创建时间';
COMMENT ON COLUMN sfa_scholarship.update_time IS '更新时间';
COMMENT ON COLUMN sfa_scholarship.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN sfa_scholarship.name IS '奖学金名称';
COMMENT ON COLUMN sfa_scholarship.level IS '奖学金等级';
COMMENT ON COLUMN sfa_scholarship.amount IS '奖学金金额（元）';
COMMENT ON COLUMN sfa_scholarship.academic_year IS '学年';
COMMENT ON COLUMN sfa_scholarship.semester IS '学期';
COMMENT ON COLUMN sfa_scholarship.criteria IS '评定条件说明';
COMMENT ON COLUMN sfa_scholarship.gpa_requirement IS '绩点要求';
COMMENT ON COLUMN sfa_scholarship.evaluation_requirement IS '综合测评分数要求';
COMMENT ON COLUMN sfa_scholarship.quota IS '名额';
COMMENT ON COLUMN sfa_scholarship.used_quota IS '已使用名额';
COMMENT ON COLUMN sfa_scholarship.application_start_time IS '申请开始时间';
COMMENT ON COLUMN sfa_scholarship.application_end_time IS '申请截止时间';
COMMENT ON COLUMN sfa_scholarship.status IS '状态（启用/禁用）';
COMMENT ON COLUMN sfa_scholarship.remark IS '备注';
COMMENT ON COLUMN sfa_scholarship.create_by IS '创建人ID';
COMMENT ON COLUMN sfa_scholarship.update_by IS '更新人ID';

CREATE INDEX IF NOT EXISTS idx_sfa_scholarship_status ON sfa_scholarship(status);

-- 奖学金申请实体类 (ScholarshipApplication)
CREATE TABLE IF NOT EXISTS sfa_scholarship_application (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    scholarship_id BIGINT,
    student_id BIGINT,
    student_name VARCHAR(255),
    student_no VARCHAR(255),
    major_id BIGINT,
    major_name VARCHAR(255),
    class_id BIGINT,
    class_name VARCHAR(255),
    academic_year VARCHAR(255),
    semester VARCHAR(255),
    gpa NUMERIC(19,2),
    evaluation_score NUMERIC(19,2),
    grade_rank INT,
    class_total_count INT,
    reason VARCHAR(255),
    attachments VARCHAR(255),
    status TEXT,
    first_reviewer_id BIGINT,
    first_reviewer_name VARCHAR(255),
    first_review_comment VARCHAR(255),
    first_review_time TIMESTAMP,
    second_reviewer_id BIGINT,
    second_reviewer_name VARCHAR(255),
    second_review_comment VARCHAR(255),
    second_review_time TIMESTAMP,
    publicize_start_time TIMESTAMP,
    publicize_end_time TIMESTAMP,
    paid_time TIMESTAMP,
    paid_amount NUMERIC(19,2),
    remark VARCHAR(255),
    create_by BIGINT,
    update_by BIGINT
);

COMMENT ON TABLE sfa_scholarship_application IS '奖学金申请实体类';
COMMENT ON COLUMN sfa_scholarship_application.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN sfa_scholarship_application.create_time IS '创建时间';
COMMENT ON COLUMN sfa_scholarship_application.update_time IS '更新时间';
COMMENT ON COLUMN sfa_scholarship_application.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN sfa_scholarship_application.scholarship_id IS '奖学金ID';
COMMENT ON COLUMN sfa_scholarship_application.student_id IS '学生ID';
COMMENT ON COLUMN sfa_scholarship_application.student_name IS '学生姓名';
COMMENT ON COLUMN sfa_scholarship_application.student_no IS '学号';
COMMENT ON COLUMN sfa_scholarship_application.major_id IS '专业ID';
COMMENT ON COLUMN sfa_scholarship_application.major_name IS '专业名称';
COMMENT ON COLUMN sfa_scholarship_application.class_id IS '班级ID';
COMMENT ON COLUMN sfa_scholarship_application.class_name IS '班级名称';
COMMENT ON COLUMN sfa_scholarship_application.academic_year IS '学年';
COMMENT ON COLUMN sfa_scholarship_application.semester IS '学期';
COMMENT ON COLUMN sfa_scholarship_application.gpa IS '平均绩点';
COMMENT ON COLUMN sfa_scholarship_application.evaluation_score IS '综合测评分数';
COMMENT ON COLUMN sfa_scholarship_application.grade_rank IS '成绩排名';
COMMENT ON COLUMN sfa_scholarship_application.class_total_count IS '班级总人数';
COMMENT ON COLUMN sfa_scholarship_application.reason IS '申请理由';
COMMENT ON COLUMN sfa_scholarship_application.attachments IS '证明材料（文件路径，逗号分隔）';
COMMENT ON COLUMN sfa_scholarship_application.status IS '申请状态';
COMMENT ON COLUMN sfa_scholarship_application.first_reviewer_id IS '初审人ID';
COMMENT ON COLUMN sfa_scholarship_application.first_reviewer_name IS '初审人姓名';
COMMENT ON COLUMN sfa_scholarship_application.first_review_comment IS '初审意见';
COMMENT ON COLUMN sfa_scholarship_application.first_review_time IS '初审时间';
COMMENT ON COLUMN sfa_scholarship_application.second_reviewer_id IS '复审人ID';
COMMENT ON COLUMN sfa_scholarship_application.second_reviewer_name IS '复审人姓名';
COMMENT ON COLUMN sfa_scholarship_application.second_review_comment IS '复审意见';
COMMENT ON COLUMN sfa_scholarship_application.second_review_time IS '复审时间';
COMMENT ON COLUMN sfa_scholarship_application.publicize_start_time IS '公示开始时间';
COMMENT ON COLUMN sfa_scholarship_application.publicize_end_time IS '公示结束时间';
COMMENT ON COLUMN sfa_scholarship_application.paid_time IS '发放时间';
COMMENT ON COLUMN sfa_scholarship_application.paid_amount IS '发放金额';
COMMENT ON COLUMN sfa_scholarship_application.remark IS '备注';
COMMENT ON COLUMN sfa_scholarship_application.create_by IS '创建人ID';
COMMENT ON COLUMN sfa_scholarship_application.update_by IS '更新人ID';

CREATE INDEX IF NOT EXISTS idx_sfa_scholarship_application_student_id ON sfa_scholarship_application(student_id);
CREATE INDEX IF NOT EXISTS idx_sfa_scholarship_application_status ON sfa_scholarship_application(status);

-- 纪检举报实体（高度敏感，内容加密存储） (SupervisionReport)
CREATE TABLE IF NOT EXISTS supervision_report (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    query_code VARCHAR(255),
    content_encrypted VARCHAR(255),
    category VARCHAR(255),
    evidence_urls VARCHAR(255),
    is_anonymous BOOLEAN,
    status VARCHAR(255),
    assigned_supervisor_id BIGINT,
    ip_address_encrypted VARCHAR(255)
);

COMMENT ON TABLE supervision_report IS '纪检举报实体（高度敏感，内容加密存储）';
COMMENT ON COLUMN supervision_report.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN supervision_report.create_time IS '创建时间';
COMMENT ON COLUMN supervision_report.update_time IS '更新时间';
COMMENT ON COLUMN supervision_report.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN supervision_report.query_code IS '查询码（唯一，用于匿名查询进度）';
COMMENT ON COLUMN supervision_report.content_encrypted IS '举报内容（AES加密存储）';
COMMENT ON COLUMN supervision_report.category IS '类别（违纪/违法/其他）';
COMMENT ON COLUMN supervision_report.evidence_urls IS '证据文件URL（加密存储，逗号分隔）';
COMMENT ON COLUMN supervision_report.is_anonymous IS '是否匿名（默认匿名）';
COMMENT ON COLUMN supervision_report.status IS '状态（待处理/调查中/已办结/已关闭）';
COMMENT ON COLUMN supervision_report.assigned_supervisor_id IS '分配监察人员ID';
COMMENT ON COLUMN supervision_report.ip_address_encrypted IS 'IP地址（加密存储）';

CREATE INDEX IF NOT EXISTS idx_supervision_report_status ON supervision_report(status);

-- 流程SLA配置实体 (ProcessSla)
CREATE TABLE IF NOT EXISTS wf_process_sla (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    process_definition_key VARCHAR(255),
    process_definition_name VARCHAR(255),
    task_definition_key VARCHAR(255),
    task_definition_name VARCHAR(255),
    warning_hours INT,
    timeout_hours INT,
    enabled BOOLEAN,
    email_notification BOOLEAN,
    message_notification BOOLEAN,
    remark VARCHAR(255)
);

COMMENT ON TABLE wf_process_sla IS '流程SLA配置实体';
COMMENT ON COLUMN wf_process_sla.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN wf_process_sla.create_time IS '创建时间';
COMMENT ON COLUMN wf_process_sla.update_time IS '更新时间';
COMMENT ON COLUMN wf_process_sla.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN wf_process_sla.process_definition_key IS '流程定义Key';
COMMENT ON COLUMN wf_process_sla.process_definition_name IS '流程定义名称';
COMMENT ON COLUMN wf_process_sla.task_definition_key IS '任务节点Key（为空表示整个流程）';
COMMENT ON COLUMN wf_process_sla.task_definition_name IS '任务节点名称';
COMMENT ON COLUMN wf_process_sla.warning_hours IS '预警时长（小时）';
COMMENT ON COLUMN wf_process_sla.timeout_hours IS '超时时长（小时）';
COMMENT ON COLUMN wf_process_sla.enabled IS '是否启用';
COMMENT ON COLUMN wf_process_sla.email_notification IS '是否发送邮件通知';
COMMENT ON COLUMN wf_process_sla.message_notification IS '是否发送站内信';
COMMENT ON COLUMN wf_process_sla.remark IS '备注';
