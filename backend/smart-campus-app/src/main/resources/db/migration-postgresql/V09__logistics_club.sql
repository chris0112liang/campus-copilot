-- ==========================================
-- V09  Logistics Club
-- 作者: BaSui (自动生成)
-- 日期: 2025-10-24
-- 说明: 共18张表
-- ==========================================

-- 活动信息实体类 (Activity)
CREATE TABLE IF NOT EXISTS activity (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    club_id BIGINT,
    club_name VARCHAR(255),
    activity_name VARCHAR(255),
    activity_type INT,
    description VARCHAR(255),
    cover_url VARCHAR(255),
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    location VARCHAR(255),
    max_participants INT,
    current_participants INT,
    second_class_credit INT,
    require_approval INT,
    status INT,
    reject_reason VARCHAR(255),
    qr_code VARCHAR(255),
    remark VARCHAR(255)
);

COMMENT ON TABLE activity IS '活动信息实体类';
COMMENT ON COLUMN activity.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN activity.create_time IS '创建时间';
COMMENT ON COLUMN activity.update_time IS '更新时间';
COMMENT ON COLUMN activity.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN activity.club_id IS '社团ID';
COMMENT ON COLUMN activity.club_name IS '社团名称';
COMMENT ON COLUMN activity.activity_name IS '活动名称';
COMMENT ON COLUMN activity.activity_type IS '活动类型（1-讲座，2-竞赛，3-文艺，4-体育，5-志愿服务）  @see com.smartcampus.club.enums.ActivityType';
COMMENT ON COLUMN activity.description IS '活动描述';
COMMENT ON COLUMN activity.cover_url IS '封面图片URL';
COMMENT ON COLUMN activity.start_time IS '开始时间';
COMMENT ON COLUMN activity.end_time IS '结束时间';
COMMENT ON COLUMN activity.location IS '活动地点';
COMMENT ON COLUMN activity.max_participants IS '最大参与人数（0表示不限制）';
COMMENT ON COLUMN activity.current_participants IS '当前报名人数';
COMMENT ON COLUMN activity.second_class_credit IS '第二课堂学分';
COMMENT ON COLUMN activity.require_approval IS '是否需要审核（0-否，1-是）';
COMMENT ON COLUMN activity.status IS '状态（0-待审批，1-报名中，2-进行中，3-已结束，4-已取消）  @see com.smartcampus.club.enums.ActivityStatus';
COMMENT ON COLUMN activity.reject_reason IS '驳回原因（审批不通过时填写）';
COMMENT ON COLUMN activity.qr_code IS '签到二维码（活动签到时使用）';
COMMENT ON COLUMN activity.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_activity_activity_type ON activity(activity_type);
CREATE INDEX IF NOT EXISTS idx_activity_status ON activity(status);

-- 活动签到实体类 (ActivityCheckIn)
CREATE TABLE IF NOT EXISTS activity_check_in (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    activity_id BIGINT,
    enrollment_id BIGINT,
    student_id BIGINT,
    student_name VARCHAR(255),
    check_in_time TIMESTAMP,
    check_in_location VARCHAR(255),
    check_in_type INT,
    qr_code VARCHAR(255),
    credit_awarded INT,
    remark VARCHAR(255)
);

COMMENT ON TABLE activity_check_in IS '活动签到实体类';
COMMENT ON COLUMN activity_check_in.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN activity_check_in.create_time IS '创建时间';
COMMENT ON COLUMN activity_check_in.update_time IS '更新时间';
COMMENT ON COLUMN activity_check_in.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN activity_check_in.activity_id IS '活动ID';
COMMENT ON COLUMN activity_check_in.enrollment_id IS '报名记录ID';
COMMENT ON COLUMN activity_check_in.student_id IS '学生ID';
COMMENT ON COLUMN activity_check_in.student_name IS '学生姓名';
COMMENT ON COLUMN activity_check_in.check_in_time IS '签到时间';
COMMENT ON COLUMN activity_check_in.check_in_location IS '签到位置（经纬度，格式：纬度,经度）';
COMMENT ON COLUMN activity_check_in.check_in_type IS '签到方式（1-二维码，2-手动）';
COMMENT ON COLUMN activity_check_in.qr_code IS '签到二维码（活动维度，所有人扫同一个码）';
COMMENT ON COLUMN activity_check_in.credit_awarded IS '是否已发放学分（0-否，1-是）';
COMMENT ON COLUMN activity_check_in.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_activity_check_in_student_id ON activity_check_in(student_id);
CREATE INDEX IF NOT EXISTS idx_activity_check_in_check_in_type ON activity_check_in(check_in_type);

-- 活动报名实体类 (ActivityEnrollment)
CREATE TABLE IF NOT EXISTS activity_enrollment (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    activity_id BIGINT,
    student_id BIGINT,
    student_name VARCHAR(255),
    student_phone VARCHAR(255),
    enroll_reason VARCHAR(255),
    status INT,
    enroll_time TIMESTAMP,
    approval_time TIMESTAMP,
    reject_reason VARCHAR(255),
    remark VARCHAR(255)
);

COMMENT ON TABLE activity_enrollment IS '活动报名实体类';
COMMENT ON COLUMN activity_enrollment.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN activity_enrollment.create_time IS '创建时间';
COMMENT ON COLUMN activity_enrollment.update_time IS '更新时间';
COMMENT ON COLUMN activity_enrollment.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN activity_enrollment.activity_id IS '活动ID';
COMMENT ON COLUMN activity_enrollment.student_id IS '学生ID';
COMMENT ON COLUMN activity_enrollment.student_name IS '学生姓名';
COMMENT ON COLUMN activity_enrollment.student_phone IS '学生手机号';
COMMENT ON COLUMN activity_enrollment.enroll_reason IS '报名理由';
COMMENT ON COLUMN activity_enrollment.status IS '状态（0-待审核，1-已通过，2-已拒绝，3-已取消）  @see com.smartcampus.club.enums.EnrollmentStatus';
COMMENT ON COLUMN activity_enrollment.enroll_time IS '报名时间';
COMMENT ON COLUMN activity_enrollment.approval_time IS '审核时间';
COMMENT ON COLUMN activity_enrollment.reject_reason IS '拒绝原因（审核不通过时填写）';
COMMENT ON COLUMN activity_enrollment.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_activity_enrollment_student_id ON activity_enrollment(student_id);
CREATE INDEX IF NOT EXISTS idx_activity_enrollment_status ON activity_enrollment(status);

-- 食堂菜品实体 (CanteenMenu)
CREATE TABLE IF NOT EXISTS canteen_menu (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    dish_name VARCHAR(255),
    category VARCHAR(255),
    price NUMERIC(19,2),
    image_url VARCHAR(255),
    nutrition_info VARCHAR(255),
    allergen_info VARCHAR(255),
    status VARCHAR(255)
);

COMMENT ON TABLE canteen_menu IS '食堂菜品实体';
COMMENT ON COLUMN canteen_menu.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN canteen_menu.create_time IS '创建时间';
COMMENT ON COLUMN canteen_menu.update_time IS '更新时间';
COMMENT ON COLUMN canteen_menu.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN canteen_menu.dish_name IS 'dishName';
COMMENT ON COLUMN canteen_menu.category IS 'category';
COMMENT ON COLUMN canteen_menu.price IS 'price';
COMMENT ON COLUMN canteen_menu.image_url IS 'imageUrl';
COMMENT ON COLUMN canteen_menu.nutrition_info IS 'nutritionInfo';
COMMENT ON COLUMN canteen_menu.allergen_info IS 'allergenInfo';
COMMENT ON COLUMN canteen_menu.status IS 'status';

CREATE INDEX IF NOT EXISTS idx_canteen_menu_status ON canteen_menu(status);

-- 食堂满意度调查实体 (CanteenSurvey)
CREATE TABLE IF NOT EXISTS canteen_survey (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    user_id BIGINT,
    survey_date DATE,
    food_rating INT,
    service_rating INT,
    hygiene_rating INT,
    overall_rating INT,
    suggestion VARCHAR(255),
    created_at TIMESTAMP
);

COMMENT ON TABLE canteen_survey IS '食堂满意度调查实体';
COMMENT ON COLUMN canteen_survey.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN canteen_survey.create_time IS '创建时间';
COMMENT ON COLUMN canteen_survey.update_time IS '更新时间';
COMMENT ON COLUMN canteen_survey.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN canteen_survey.user_id IS 'userId';
COMMENT ON COLUMN canteen_survey.survey_date IS 'surveyDate';
COMMENT ON COLUMN canteen_survey.food_rating IS 'foodRating';
COMMENT ON COLUMN canteen_survey.service_rating IS 'serviceRating';
COMMENT ON COLUMN canteen_survey.hygiene_rating IS 'hygieneRating';
COMMENT ON COLUMN canteen_survey.overall_rating IS 'overallRating';
COMMENT ON COLUMN canteen_survey.suggestion IS 'suggestion';
COMMENT ON COLUMN canteen_survey.created_at IS 'createdAt';

CREATE INDEX IF NOT EXISTS idx_canteen_survey_user_id ON canteen_survey(user_id);

-- 证书实体类 (Certificate)
CREATE TABLE IF NOT EXISTS certificate (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    certificate_no VARCHAR(255),
    certificate_type INT,
    student_id BIGINT,
    student_name VARCHAR(255),
    student_no VARCHAR(255),
    total_credit INT,
    required_credit INT,
    generate_time TIMESTAMP,
    pdf_file_path VARCHAR(255),
    status INT
);

COMMENT ON TABLE certificate IS '证书实体类';
COMMENT ON COLUMN certificate.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN certificate.create_time IS '创建时间';
COMMENT ON COLUMN certificate.update_time IS '更新时间';
COMMENT ON COLUMN certificate.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN certificate.certificate_no IS '证书编号（唯一标识）';
COMMENT ON COLUMN certificate.certificate_type IS '证书类型（1-第二课堂）';
COMMENT ON COLUMN certificate.student_id IS '学生ID';
COMMENT ON COLUMN certificate.student_name IS '学生姓名';
COMMENT ON COLUMN certificate.student_no IS '学生学号';
COMMENT ON COLUMN certificate.total_credit IS '总学分';
COMMENT ON COLUMN certificate.required_credit IS '要求学分';
COMMENT ON COLUMN certificate.generate_time IS '生成时间';
COMMENT ON COLUMN certificate.pdf_file_path IS 'PDF文件路径';
COMMENT ON COLUMN certificate.status IS '证书状态（0-待生成 1-已生成 2-已作废）';

CREATE INDEX IF NOT EXISTS idx_certificate_certificate_type ON certificate(certificate_type);
CREATE INDEX IF NOT EXISTS idx_certificate_student_id ON certificate(student_id);
CREATE INDEX IF NOT EXISTS idx_certificate_status ON certificate(status);

-- 保洁任务实体 (CleaningTask)
CREATE TABLE IF NOT EXISTS cleaning_task (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    task_name VARCHAR(255),
    area VARCHAR(255),
    task_type VARCHAR(255),
    assigned_to BIGINT,
    assigned_name VARCHAR(255),
    scheduled_date DATE,
    status VARCHAR(255),
    actual_start_time TIMESTAMP,
    actual_end_time TIMESTAMP,
    quality_score INT,
    quality_remark VARCHAR(255),
    photos VARCHAR(255)
);

COMMENT ON TABLE cleaning_task IS '保洁任务实体';
COMMENT ON COLUMN cleaning_task.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN cleaning_task.create_time IS '创建时间';
COMMENT ON COLUMN cleaning_task.update_time IS '更新时间';
COMMENT ON COLUMN cleaning_task.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN cleaning_task.task_name IS 'taskName';
COMMENT ON COLUMN cleaning_task.area IS 'area';
COMMENT ON COLUMN cleaning_task.task_type IS 'taskType';
COMMENT ON COLUMN cleaning_task.assigned_to IS 'assignedTo';
COMMENT ON COLUMN cleaning_task.assigned_name IS 'assignedName';
COMMENT ON COLUMN cleaning_task.scheduled_date IS 'scheduledDate';
COMMENT ON COLUMN cleaning_task.status IS 'status';
COMMENT ON COLUMN cleaning_task.actual_start_time IS 'actualStartTime';
COMMENT ON COLUMN cleaning_task.actual_end_time IS 'actualEndTime';
COMMENT ON COLUMN cleaning_task.quality_score IS 'qualityScore';
COMMENT ON COLUMN cleaning_task.quality_remark IS 'qualityRemark';
COMMENT ON COLUMN cleaning_task.photos IS 'photos';

CREATE INDEX IF NOT EXISTS idx_cleaning_task_task_type ON cleaning_task(task_type);
CREATE INDEX IF NOT EXISTS idx_cleaning_task_status ON cleaning_task(status);

-- 药品库存实体 (ClinicMedicine)
CREATE TABLE IF NOT EXISTS clinic_medicine (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    medicine_name VARCHAR(255),
    medicine_code VARCHAR(255),
    specification VARCHAR(255),
    unit VARCHAR(255),
    quantity INT,
    safety_stock INT,
    unit_price NUMERIC(19,2),
    expiry_date DATE,
    supplier VARCHAR(255)
);

COMMENT ON TABLE clinic_medicine IS '药品库存实体';
COMMENT ON COLUMN clinic_medicine.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN clinic_medicine.create_time IS '创建时间';
COMMENT ON COLUMN clinic_medicine.update_time IS '更新时间';
COMMENT ON COLUMN clinic_medicine.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN clinic_medicine.medicine_name IS '药品名称';
COMMENT ON COLUMN clinic_medicine.medicine_code IS '药品编码';
COMMENT ON COLUMN clinic_medicine.specification IS '规格';
COMMENT ON COLUMN clinic_medicine.unit IS '单位';
COMMENT ON COLUMN clinic_medicine.quantity IS '库存数量';
COMMENT ON COLUMN clinic_medicine.safety_stock IS '安全库存';
COMMENT ON COLUMN clinic_medicine.unit_price IS '单价';
COMMENT ON COLUMN clinic_medicine.expiry_date IS '有效期';
COMMENT ON COLUMN clinic_medicine.supplier IS '供应商';

-- 就诊记录实体 (ClinicVisit)
CREATE TABLE IF NOT EXISTS clinic_visit (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    patient_id BIGINT,
    patient_name VARCHAR(255),
    patient_type VARCHAR(255),
    visit_date TIMESTAMP,
    symptoms VARCHAR(255),
    diagnosis VARCHAR(255),
    prescription VARCHAR(255),
    doctor_id BIGINT,
    doctor_name VARCHAR(255),
    fee NUMERIC(19,2),
    remark VARCHAR(255),
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

COMMENT ON TABLE clinic_visit IS '就诊记录实体';
COMMENT ON COLUMN clinic_visit.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN clinic_visit.create_time IS '创建时间';
COMMENT ON COLUMN clinic_visit.update_time IS '更新时间';
COMMENT ON COLUMN clinic_visit.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN clinic_visit.patient_id IS 'patientId';
COMMENT ON COLUMN clinic_visit.patient_name IS 'patientName';
COMMENT ON COLUMN clinic_visit.patient_type IS 'patientType';
COMMENT ON COLUMN clinic_visit.visit_date IS 'visitDate';
COMMENT ON COLUMN clinic_visit.symptoms IS 'symptoms';
COMMENT ON COLUMN clinic_visit.diagnosis IS 'diagnosis';
COMMENT ON COLUMN clinic_visit.prescription IS 'prescription';
COMMENT ON COLUMN clinic_visit.doctor_id IS 'doctorId';
COMMENT ON COLUMN clinic_visit.doctor_name IS 'doctorName';
COMMENT ON COLUMN clinic_visit.fee IS 'fee';
COMMENT ON COLUMN clinic_visit.remark IS 'remark';
COMMENT ON COLUMN clinic_visit.created_at IS 'createdAt';
COMMENT ON COLUMN clinic_visit.updated_at IS 'updatedAt';

CREATE INDEX IF NOT EXISTS idx_clinic_visit_patient_type ON clinic_visit(patient_type);

-- 社团信息实体类 (Club)
CREATE TABLE IF NOT EXISTS club (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    club_name VARCHAR(255),
    club_code VARCHAR(255),
    club_level INT,
    club_type INT,
    description VARCHAR(255),
    logo_url VARCHAR(255),
    advisor_id BIGINT,
    advisor_name VARCHAR(255),
    president_id BIGINT,
    president_name VARCHAR(255),
    member_count INT,
    status INT,
    establish_date TIMESTAMP,
    annual_review_date TIMESTAMP,
    reject_reason VARCHAR(255),
    remark VARCHAR(255)
);

COMMENT ON TABLE club IS '社团信息实体类';
COMMENT ON COLUMN club.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN club.create_time IS '创建时间';
COMMENT ON COLUMN club.update_time IS '更新时间';
COMMENT ON COLUMN club.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN club.club_name IS '社团名称（唯一）';
COMMENT ON COLUMN club.club_code IS '社团编号（唯一，格式：CS2025001）';
COMMENT ON COLUMN club.club_level IS '社团级别（1-校级，2-院级）  @see com.smartcampus.club.enums.ClubLevel';
COMMENT ON COLUMN club.club_type IS '社团类型（1-学术，2-文艺，3-体育，4-公益，5-创新创业）  @see com.smartcampus.club.enums.ClubType';
COMMENT ON COLUMN club.description IS '社团简介';
COMMENT ON COLUMN club.logo_url IS '社团Logo URL';
COMMENT ON COLUMN club.advisor_id IS '指导老师ID';
COMMENT ON COLUMN club.advisor_name IS '指导老师姓名';
COMMENT ON COLUMN club.president_id IS '社长ID';
COMMENT ON COLUMN club.president_name IS '社长姓名';
COMMENT ON COLUMN club.member_count IS '成员数量';
COMMENT ON COLUMN club.status IS '状态（0-待审批，1-正常，2-年审中，3-已注销）  @see com.smartcampus.club.enums.ClubStatus';
COMMENT ON COLUMN club.establish_date IS '成立日期';
COMMENT ON COLUMN club.annual_review_date IS '年审日期';
COMMENT ON COLUMN club.reject_reason IS '驳回原因（审批不通过/年审不通过时填写）';
COMMENT ON COLUMN club.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_club_club_type ON club(club_type);
CREATE INDEX IF NOT EXISTS idx_club_status ON club(status);

-- 社团预算实体类 (ClubBudget)
CREATE TABLE IF NOT EXISTS club_budget (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    club_id BIGINT,
    year INT,
    total_budget NUMERIC(19,2),
    used_budget NUMERIC(19,2),
    remaining_budget NUMERIC(19,2),
    budget_description VARCHAR(255),
    status INT,
    reject_reason VARCHAR(255),
    remark VARCHAR(255)
);

COMMENT ON TABLE club_budget IS '社团预算实体类';
COMMENT ON COLUMN club_budget.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN club_budget.create_time IS '创建时间';
COMMENT ON COLUMN club_budget.update_time IS '更新时间';
COMMENT ON COLUMN club_budget.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN club_budget.club_id IS '社团ID';
COMMENT ON COLUMN club_budget.year IS '年度';
COMMENT ON COLUMN club_budget.total_budget IS '总预算';
COMMENT ON COLUMN club_budget.used_budget IS '已使用预算';
COMMENT ON COLUMN club_budget.remaining_budget IS '剩余预算';
COMMENT ON COLUMN club_budget.budget_description IS '预算说明';
COMMENT ON COLUMN club_budget.status IS '状态（0-待审批，1-已批准，2-已拒绝）';
COMMENT ON COLUMN club_budget.reject_reason IS '驳回原因';
COMMENT ON COLUMN club_budget.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_club_budget_status ON club_budget(status);

-- 社团报销实体类 (ClubExpense)
CREATE TABLE IF NOT EXISTS club_expense (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    club_id BIGINT,
    activity_id BIGINT,
    expense_type VARCHAR(255),
    amount NUMERIC(19,2),
    description VARCHAR(255),
    invoice_urls VARCHAR(255),
    applicant_id BIGINT,
    applicant_name VARCHAR(255),
    status INT,
    apply_time TIMESTAMP,
    approval_time TIMESTAMP,
    payment_time TIMESTAMP,
    reject_reason VARCHAR(255),
    remark VARCHAR(255)
);

COMMENT ON TABLE club_expense IS '社团报销实体类';
COMMENT ON COLUMN club_expense.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN club_expense.create_time IS '创建时间';
COMMENT ON COLUMN club_expense.update_time IS '更新时间';
COMMENT ON COLUMN club_expense.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN club_expense.club_id IS '社团ID';
COMMENT ON COLUMN club_expense.activity_id IS '活动ID（可选，关联到具体活动）';
COMMENT ON COLUMN club_expense.expense_type IS '报销类型（活动经费/办公用品/其他）';
COMMENT ON COLUMN club_expense.amount IS '报销金额';
COMMENT ON COLUMN club_expense.description IS '报销说明';
COMMENT ON COLUMN club_expense.invoice_urls IS '发票图片URL（多个用逗号分隔）';
COMMENT ON COLUMN club_expense.applicant_id IS '申请人ID';
COMMENT ON COLUMN club_expense.applicant_name IS '申请人姓名';
COMMENT ON COLUMN club_expense.status IS '状态（0-待审批，1-已通过，2-已拒绝，3-已支付）';
COMMENT ON COLUMN club_expense.apply_time IS '申请时间';
COMMENT ON COLUMN club_expense.approval_time IS '审批时间';
COMMENT ON COLUMN club_expense.payment_time IS '支付时间';
COMMENT ON COLUMN club_expense.reject_reason IS '拒绝原因';
COMMENT ON COLUMN club_expense.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_club_expense_expense_type ON club_expense(expense_type);
CREATE INDEX IF NOT EXISTS idx_club_expense_status ON club_expense(status);

-- 快递包裹实体 (ExpressPackage)
CREATE TABLE IF NOT EXISTS express_package (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    tracking_no VARCHAR(255),
    courier VARCHAR(255),
    recipient_id BIGINT,
    recipient_name VARCHAR(255),
    recipient_phone VARCHAR(255),
    pickup_code VARCHAR(255),
    arrival_time TIMESTAMP,
    pickup_time TIMESTAMP,
    status TEXT,
    shelf_no VARCHAR(255),
    remark VARCHAR(255),
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

COMMENT ON TABLE express_package IS '快递包裹实体';
COMMENT ON COLUMN express_package.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN express_package.create_time IS '创建时间';
COMMENT ON COLUMN express_package.update_time IS '更新时间';
COMMENT ON COLUMN express_package.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN express_package.tracking_no IS '快递单号';
COMMENT ON COLUMN express_package.courier IS '快递公司';
COMMENT ON COLUMN express_package.recipient_id IS '收件人ID';
COMMENT ON COLUMN express_package.recipient_name IS '收件人姓名';
COMMENT ON COLUMN express_package.recipient_phone IS '收件人电话';
COMMENT ON COLUMN express_package.pickup_code IS '取件码（6位）';
COMMENT ON COLUMN express_package.arrival_time IS '到件时间';
COMMENT ON COLUMN express_package.pickup_time IS '取件时间';
COMMENT ON COLUMN express_package.status IS '快递状态';
COMMENT ON COLUMN express_package.shelf_no IS '货架号';
COMMENT ON COLUMN express_package.remark IS '备注';
COMMENT ON COLUMN express_package.created_at IS '创建时间';
COMMENT ON COLUMN express_package.updated_at IS '更新时间';

CREATE INDEX IF NOT EXISTS idx_express_package_status ON express_package(status);

-- 会议预约实体 (MeetingBooking)
CREATE TABLE IF NOT EXISTS meeting_booking (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    room_id BIGINT,
    booker_id BIGINT,
    booker_name VARCHAR(255),
    department VARCHAR(255),
    meeting_title VARCHAR(255),
    description VARCHAR(255),
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    participant_count INT,
    status TEXT,
    approval_remark VARCHAR(255),
    actual_start_time TIMESTAMP,
    actual_end_time TIMESTAMP
);

COMMENT ON TABLE meeting_booking IS '会议预约实体';
COMMENT ON COLUMN meeting_booking.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN meeting_booking.create_time IS '创建时间';
COMMENT ON COLUMN meeting_booking.update_time IS '更新时间';
COMMENT ON COLUMN meeting_booking.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN meeting_booking.room_id IS 'roomId';
COMMENT ON COLUMN meeting_booking.booker_id IS 'bookerId';
COMMENT ON COLUMN meeting_booking.booker_name IS 'bookerName';
COMMENT ON COLUMN meeting_booking.department IS 'department';
COMMENT ON COLUMN meeting_booking.meeting_title IS 'meetingTitle';
COMMENT ON COLUMN meeting_booking.description IS 'description';
COMMENT ON COLUMN meeting_booking.start_time IS 'startTime';
COMMENT ON COLUMN meeting_booking.end_time IS 'endTime';
COMMENT ON COLUMN meeting_booking.participant_count IS 'participantCount';
COMMENT ON COLUMN meeting_booking.status IS 'status';
COMMENT ON COLUMN meeting_booking.approval_remark IS 'approvalRemark';
COMMENT ON COLUMN meeting_booking.actual_start_time IS 'actualStartTime';
COMMENT ON COLUMN meeting_booking.actual_end_time IS 'actualEndTime';

CREATE INDEX IF NOT EXISTS idx_meeting_booking_status ON meeting_booking(status);

-- 会议室实体 (MeetingRoom)
CREATE TABLE IF NOT EXISTS meeting_room (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    room_name VARCHAR(255),
    room_no VARCHAR(255),
    location VARCHAR(255),
    capacity INT,
    equipment VARCHAR(255),
    status VARCHAR(255)
);

COMMENT ON TABLE meeting_room IS '会议室实体';
COMMENT ON COLUMN meeting_room.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN meeting_room.create_time IS '创建时间';
COMMENT ON COLUMN meeting_room.update_time IS '更新时间';
COMMENT ON COLUMN meeting_room.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN meeting_room.room_name IS '会议室名称';
COMMENT ON COLUMN meeting_room.room_no IS '会议室编号';
COMMENT ON COLUMN meeting_room.location IS '位置';
COMMENT ON COLUMN meeting_room.capacity IS '容纳人数';
COMMENT ON COLUMN meeting_room.equipment IS '设备清单（JSON格式）';
COMMENT ON COLUMN meeting_room.status IS '会议室状态';

CREATE INDEX IF NOT EXISTS idx_meeting_room_status ON meeting_room(status);

-- 第二课堂记录实体类 (SecondClassRecord)
CREATE TABLE IF NOT EXISTS second_class_record (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    student_id BIGINT,
    activity_id BIGINT,
    activity_name VARCHAR(255),
    activity_type INT,
    credit INT,
    earned_time TIMESTAMP,
    semester INT,
    academic_year INT,
    remark VARCHAR(255)
);

COMMENT ON TABLE second_class_record IS '第二课堂记录实体类';
COMMENT ON COLUMN second_class_record.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN second_class_record.create_time IS '创建时间';
COMMENT ON COLUMN second_class_record.update_time IS '更新时间';
COMMENT ON COLUMN second_class_record.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN second_class_record.student_id IS '学生ID';
COMMENT ON COLUMN second_class_record.activity_id IS '活动ID';
COMMENT ON COLUMN second_class_record.activity_name IS '活动名称';
COMMENT ON COLUMN second_class_record.activity_type IS '活动类型（1-讲座，2-竞赛，3-文艺，4-体育，5-志愿服务）  @see com.smartcampus.club.enums.ActivityType';
COMMENT ON COLUMN second_class_record.credit IS '获得学分';
COMMENT ON COLUMN second_class_record.earned_time IS '获得时间';
COMMENT ON COLUMN second_class_record.semester IS '学期';
COMMENT ON COLUMN second_class_record.academic_year IS '学年';
COMMENT ON COLUMN second_class_record.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_second_class_record_student_id ON second_class_record(student_id);
CREATE INDEX IF NOT EXISTS idx_second_class_record_activity_type ON second_class_record(activity_type);

-- 车辆档案实体 (Vehicle)
CREATE TABLE IF NOT EXISTS vehicle (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    vehicle_no VARCHAR(255),
    vehicle_type VARCHAR(255),
    brand VARCHAR(255),
    model VARCHAR(255),
    seats INT,
    purchase_date DATE,
    status TEXT,
    mileage NUMERIC(19,2),
    remark VARCHAR(255)
);

COMMENT ON TABLE vehicle IS '车辆档案实体';
COMMENT ON COLUMN vehicle.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN vehicle.create_time IS '创建时间';
COMMENT ON COLUMN vehicle.update_time IS '更新时间';
COMMENT ON COLUMN vehicle.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN vehicle.vehicle_no IS '车牌号';
COMMENT ON COLUMN vehicle.vehicle_type IS '车辆类型';
COMMENT ON COLUMN vehicle.brand IS '品牌';
COMMENT ON COLUMN vehicle.model IS '型号';
COMMENT ON COLUMN vehicle.seats IS '座位数';
COMMENT ON COLUMN vehicle.purchase_date IS '购置日期';
COMMENT ON COLUMN vehicle.status IS '车辆状态';
COMMENT ON COLUMN vehicle.mileage IS '当前里程（公里）';
COMMENT ON COLUMN vehicle.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_vehicle_vehicle_type ON vehicle(vehicle_type);
CREATE INDEX IF NOT EXISTS idx_vehicle_status ON vehicle(status);

-- 车辆调度实体 (VehicleDispatch)
CREATE TABLE IF NOT EXISTS vehicle_dispatch (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    vehicle_id BIGINT,
    applicant_id BIGINT,
    applicant_name VARCHAR(255),
    department VARCHAR(255),
    use_purpose VARCHAR(255),
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    destination VARCHAR(255),
    passenger_count INT,
    driver_id BIGINT,
    driver_name VARCHAR(255),
    status TEXT,
    approval_remark VARCHAR(255),
    start_mileage NUMERIC(19,2),
    end_mileage NUMERIC(19,2),
    actual_start_time TIMESTAMP,
    actual_end_time TIMESTAMP
);

COMMENT ON TABLE vehicle_dispatch IS '车辆调度实体';
COMMENT ON COLUMN vehicle_dispatch.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN vehicle_dispatch.create_time IS '创建时间';
COMMENT ON COLUMN vehicle_dispatch.update_time IS '更新时间';
COMMENT ON COLUMN vehicle_dispatch.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN vehicle_dispatch.vehicle_id IS 'vehicleId';
COMMENT ON COLUMN vehicle_dispatch.applicant_id IS 'applicantId';
COMMENT ON COLUMN vehicle_dispatch.applicant_name IS 'applicantName';
COMMENT ON COLUMN vehicle_dispatch.department IS 'department';
COMMENT ON COLUMN vehicle_dispatch.use_purpose IS 'usePurpose';
COMMENT ON COLUMN vehicle_dispatch.start_time IS 'startTime';
COMMENT ON COLUMN vehicle_dispatch.end_time IS 'endTime';
COMMENT ON COLUMN vehicle_dispatch.destination IS 'destination';
COMMENT ON COLUMN vehicle_dispatch.passenger_count IS 'passengerCount';
COMMENT ON COLUMN vehicle_dispatch.driver_id IS 'driverId';
COMMENT ON COLUMN vehicle_dispatch.driver_name IS 'driverName';
COMMENT ON COLUMN vehicle_dispatch.status IS 'status';
COMMENT ON COLUMN vehicle_dispatch.approval_remark IS 'approvalRemark';
COMMENT ON COLUMN vehicle_dispatch.start_mileage IS 'startMileage';
COMMENT ON COLUMN vehicle_dispatch.end_mileage IS 'endMileage';
COMMENT ON COLUMN vehicle_dispatch.actual_start_time IS 'actualStartTime';
COMMENT ON COLUMN vehicle_dispatch.actual_end_time IS 'actualEndTime';

CREATE INDEX IF NOT EXISTS idx_vehicle_dispatch_status ON vehicle_dispatch(status);
