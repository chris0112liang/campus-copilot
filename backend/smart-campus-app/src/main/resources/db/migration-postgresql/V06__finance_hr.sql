-- ==========================================
-- V06  Finance Hr
-- 作者: BaSui (自动生成)
-- 日期: 2025-10-24
-- 说明: 共20张表
-- ==========================================

-- 学生缴费账单实体类 (StudentFee)
CREATE TABLE IF NOT EXISTS edu_student_fee (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    bill_no VARCHAR(255),
    student_id BIGINT,
    student_name VARCHAR(255),
    student_no VARCHAR(255),
    major_name VARCHAR(255),
    grade INT,
    academic_year VARCHAR(255),
    semester INT,
    standard_id BIGINT,
    tuition_fee NUMERIC(19,2),
    accommodation_fee NUMERIC(19,2),
    book_fee NUMERIC(19,2),
    insurance_fee NUMERIC(19,2),
    other_fee NUMERIC(19,2),
    scholarship_deduction NUMERIC(19,2),
    grant_deduction NUMERIC(19,2),
    total_amount NUMERIC(19,2),
    paid_amount NUMERIC(19,2),
    unpaid_amount NUMERIC(19,2),
    payment_status INT,
    due_date DATE,
    first_remind_time TIMESTAMP,
    last_remind_time TIMESTAMP,
    remind_count INT,
    remark VARCHAR(255)
);

COMMENT ON TABLE edu_student_fee IS '学生缴费账单实体类';
COMMENT ON COLUMN edu_student_fee.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN edu_student_fee.create_time IS '创建时间';
COMMENT ON COLUMN edu_student_fee.update_time IS '更新时间';
COMMENT ON COLUMN edu_student_fee.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN edu_student_fee.bill_no IS '账单编号（唯一） 格式: BILL + 年月日 + 6位序号，如: BILL202410090000001';
COMMENT ON COLUMN edu_student_fee.student_id IS '学生ID';
COMMENT ON COLUMN edu_student_fee.student_name IS '学生姓名';
COMMENT ON COLUMN edu_student_fee.student_no IS '学号';
COMMENT ON COLUMN edu_student_fee.major_name IS '专业名称';
COMMENT ON COLUMN edu_student_fee.grade IS '年级';
COMMENT ON COLUMN edu_student_fee.academic_year IS '学年（如：2024-2025）';
COMMENT ON COLUMN edu_student_fee.semester IS '学期（1-第一学期，2-第二学期）';
COMMENT ON COLUMN edu_student_fee.standard_id IS '学费标准ID（关联edu_tuition_standard）';
COMMENT ON COLUMN edu_student_fee.tuition_fee IS '应缴学费（元）';
COMMENT ON COLUMN edu_student_fee.accommodation_fee IS '应缴住宿费（元）';
COMMENT ON COLUMN edu_student_fee.book_fee IS '应缴书本费（元）';
COMMENT ON COLUMN edu_student_fee.insurance_fee IS '应缴保险费（元）';
COMMENT ON COLUMN edu_student_fee.other_fee IS '其他费用（元）';
COMMENT ON COLUMN edu_student_fee.scholarship_deduction IS '奖学金抵扣（元）';
COMMENT ON COLUMN edu_student_fee.grant_deduction IS '助学金抵扣（元）';
COMMENT ON COLUMN edu_student_fee.total_amount IS '应缴总额（元） 计算公式: tuitionFee + accommodationFee + bookFee + insuranceFee + otherFee - scholarshipDeduction - grantDeduction';
COMMENT ON COLUMN edu_student_fee.paid_amount IS '已缴金额（元）';
COMMENT ON COLUMN edu_student_fee.unpaid_amount IS '欠费金额（元） 计算公式: totalAmount - paidAmount';
COMMENT ON COLUMN edu_student_fee.payment_status IS '缴费状态（0-未缴费，1-部分缴费，2-已缴清）';
COMMENT ON COLUMN edu_student_fee.due_date IS '缴费截止日期';
COMMENT ON COLUMN edu_student_fee.first_remind_time IS '首次催缴时间';
COMMENT ON COLUMN edu_student_fee.last_remind_time IS '最后催缴时间';
COMMENT ON COLUMN edu_student_fee.remind_count IS '催缴次数';
COMMENT ON COLUMN edu_student_fee.remark IS '备注说明';

CREATE INDEX IF NOT EXISTS idx_edu_student_fee_student_id ON edu_student_fee(student_id);
CREATE INDEX IF NOT EXISTS idx_edu_student_fee_payment_status ON edu_student_fee(payment_status);

-- 学费标准实体类 (TuitionStandard)
CREATE TABLE IF NOT EXISTS edu_tuition_standard (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    major_id BIGINT,
    major_name VARCHAR(255),
    grade INT,
    tuition_fee NUMERIC(19,2),
    accommodation_fee NUMERIC(19,2),
    book_fee NUMERIC(19,2),
    insurance_fee NUMERIC(19,2),
    other_fee NUMERIC(19,2),
    total_fee NUMERIC(19,2),
    semester INT,
    academic_year VARCHAR(255),
    status INT,
    remark VARCHAR(255)
);

COMMENT ON TABLE edu_tuition_standard IS '学费标准实体类';
COMMENT ON COLUMN edu_tuition_standard.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN edu_tuition_standard.create_time IS '创建时间';
COMMENT ON COLUMN edu_tuition_standard.update_time IS '更新时间';
COMMENT ON COLUMN edu_tuition_standard.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN edu_tuition_standard.major_id IS '专业ID';
COMMENT ON COLUMN edu_tuition_standard.major_name IS '专业名称';
COMMENT ON COLUMN edu_tuition_standard.grade IS '年级（如：2024）';
COMMENT ON COLUMN edu_tuition_standard.tuition_fee IS '学费（元/年）';
COMMENT ON COLUMN edu_tuition_standard.accommodation_fee IS '住宿费（元/年）';
COMMENT ON COLUMN edu_tuition_standard.book_fee IS '书本费（元/年）';
COMMENT ON COLUMN edu_tuition_standard.insurance_fee IS '保险费（元/年）';
COMMENT ON COLUMN edu_tuition_standard.other_fee IS '其他费用（元/年）';
COMMENT ON COLUMN edu_tuition_standard.total_fee IS '总费用（元/年） 计算公式: tuitionFee + accommodationFee + bookFee + insuranceFee + otherFee';
COMMENT ON COLUMN edu_tuition_standard.semester IS '学期（1-第一学期，2-第二学期） 用于区分每学年的不同学期收费';
COMMENT ON COLUMN edu_tuition_standard.academic_year IS '学年（如：2024-2025）';
COMMENT ON COLUMN edu_tuition_standard.status IS '状态（0-停用，1-启用）';
COMMENT ON COLUMN edu_tuition_standard.remark IS '备注说明';

CREATE INDEX IF NOT EXISTS idx_edu_tuition_standard_status ON edu_tuition_standard(status);

-- 财务审计日志实体类 (FinanceAuditLog)
CREATE TABLE IF NOT EXISTS finance_audit_log (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    operation_type INT,
    table_name VARCHAR(255),
    business_id BIGINT,
    student_id BIGINT,
    student_name VARCHAR(255),
    operation_desc VARCHAR(255),
    before_data VARCHAR(255),
    after_data VARCHAR(255),
    operator_id BIGINT,
    operator_name VARCHAR(255),
    operation_time TIMESTAMP,
    ip_address VARCHAR(255),
    user_agent VARCHAR(255),
    data_hash VARCHAR(255),
    remark VARCHAR(255)
);

COMMENT ON TABLE finance_audit_log IS '财务审计日志实体类';
COMMENT ON COLUMN finance_audit_log.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN finance_audit_log.create_time IS '创建时间';
COMMENT ON COLUMN finance_audit_log.update_time IS '更新时间';
COMMENT ON COLUMN finance_audit_log.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN finance_audit_log.operation_type IS '操作类型 1-缴费, 2-退费, 3-账单生成, 4-账单修改, 5-账单删除, 6-催缴, 7-发票开具, 8-发票作废, 9-标准创建, 10-标准修改, 11-标准删除, 12-对账, 13-预算创建, 14-预算修改, 15-报表导出, 99-其他';
COMMENT ON COLUMN finance_audit_log.table_name IS '操作的表名';
COMMENT ON COLUMN finance_audit_log.business_id IS '业务主键ID';
COMMENT ON COLUMN finance_audit_log.student_id IS '关联学生ID（如果涉及学生）';
COMMENT ON COLUMN finance_audit_log.student_name IS '关联学生姓名';
COMMENT ON COLUMN finance_audit_log.operation_desc IS '操作描述';
COMMENT ON COLUMN finance_audit_log.before_data IS '操作前数据（JSON格式）';
COMMENT ON COLUMN finance_audit_log.after_data IS '操作后数据（JSON格式）';
COMMENT ON COLUMN finance_audit_log.operator_id IS '操作人ID';
COMMENT ON COLUMN finance_audit_log.operator_name IS '操作人姓名';
COMMENT ON COLUMN finance_audit_log.operation_time IS '操作时间';
COMMENT ON COLUMN finance_audit_log.ip_address IS '操作IP地址';
COMMENT ON COLUMN finance_audit_log.user_agent IS '用户代理（User-Agent）';
COMMENT ON COLUMN finance_audit_log.data_hash IS '数据哈希值（SHA-256） 用于验证数据完整性，防止篡改';
COMMENT ON COLUMN finance_audit_log.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_finance_audit_log_operation_type ON finance_audit_log(operation_type);
CREATE INDEX IF NOT EXISTS idx_finance_audit_log_student_id ON finance_audit_log(student_id);

-- 预算实体类 (Budget)
CREATE TABLE IF NOT EXISTS finance_budget (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    fiscal_year VARCHAR(255),
    budget_type INT,
    item_name VARCHAR(255),
    budget_amount NUMERIC(19,2),
    used_amount NUMERIC(19,2),
    remain_amount NUMERIC(19,2),
    execution_rate NUMERIC(19,2),
    status INT,
    remark VARCHAR(255)
);

COMMENT ON TABLE finance_budget IS '预算实体类';
COMMENT ON COLUMN finance_budget.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN finance_budget.create_time IS '创建时间';
COMMENT ON COLUMN finance_budget.update_time IS '更新时间';
COMMENT ON COLUMN finance_budget.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN finance_budget.fiscal_year IS '预算年度';
COMMENT ON COLUMN finance_budget.budget_type IS '预算类别（1-收入预算，2-支出预算）';
COMMENT ON COLUMN finance_budget.item_name IS '预算项目名称';
COMMENT ON COLUMN finance_budget.budget_amount IS '预算金额';
COMMENT ON COLUMN finance_budget.used_amount IS '已使用金额';
COMMENT ON COLUMN finance_budget.remain_amount IS '剩余金额';
COMMENT ON COLUMN finance_budget.execution_rate IS '执行进度（%）';
COMMENT ON COLUMN finance_budget.status IS '预算状态（0-草稿，1-审批中，2-已批准，3-执行中，4-已完成）';
COMMENT ON COLUMN finance_budget.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_finance_budget_budget_type ON finance_budget(budget_type);
CREATE INDEX IF NOT EXISTS idx_finance_budget_status ON finance_budget(status);

-- 电子发票实体类 (Invoice)
CREATE TABLE IF NOT EXISTS finance_invoice (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    invoice_no VARCHAR(255),
    invoice_code VARCHAR(255),
    payment_id BIGINT,
    fee_id BIGINT,
    student_id BIGINT,
    student_name VARCHAR(255),
    amount NUMERIC(19,2),
    invoice_type INT,
    status INT,
    title VARCHAR(255),
    tax_no VARCHAR(255),
    issue_time TIMESTAMP,
    file_url VARCHAR(255),
    void_reason VARCHAR(255),
    void_time TIMESTAMP
);

COMMENT ON TABLE finance_invoice IS '电子发票实体类';
COMMENT ON COLUMN finance_invoice.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN finance_invoice.create_time IS '创建时间';
COMMENT ON COLUMN finance_invoice.update_time IS '更新时间';
COMMENT ON COLUMN finance_invoice.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN finance_invoice.invoice_no IS '发票号码（唯一）';
COMMENT ON COLUMN finance_invoice.invoice_code IS '发票代码';
COMMENT ON COLUMN finance_invoice.payment_id IS '关联缴费记录ID';
COMMENT ON COLUMN finance_invoice.fee_id IS '关联账单ID';
COMMENT ON COLUMN finance_invoice.student_id IS '学生ID';
COMMENT ON COLUMN finance_invoice.student_name IS '学生姓名';
COMMENT ON COLUMN finance_invoice.amount IS '发票金额';
COMMENT ON COLUMN finance_invoice.invoice_type IS '发票类型（1-电子普通发票，2-电子专用发票）';
COMMENT ON COLUMN finance_invoice.status IS '发票状态（0-未开具，1-已开具，2-已作废）';
COMMENT ON COLUMN finance_invoice.title IS '开票抬头';
COMMENT ON COLUMN finance_invoice.tax_no IS '纳税人识别号';
COMMENT ON COLUMN finance_invoice.issue_time IS '开票日期';
COMMENT ON COLUMN finance_invoice.file_url IS '发票文件URL';
COMMENT ON COLUMN finance_invoice.void_reason IS '作废原因';
COMMENT ON COLUMN finance_invoice.void_time IS '作废时间';

CREATE INDEX IF NOT EXISTS idx_finance_invoice_student_id ON finance_invoice(student_id);
CREATE INDEX IF NOT EXISTS idx_finance_invoice_invoice_type ON finance_invoice(invoice_type);
CREATE INDEX IF NOT EXISTS idx_finance_invoice_status ON finance_invoice(status);

-- 对账记录实体类 (Reconciliation)
CREATE TABLE IF NOT EXISTS finance_reconciliation (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    batch_no VARCHAR(255),
    reconciliation_date DATE,
    reconciliation_type INT,
    system_amount NUMERIC(19,2),
    external_amount NUMERIC(19,2),
    difference_amount NUMERIC(19,2),
    status INT,
    record_count INT,
    difference_count INT,
    remark VARCHAR(255)
);

COMMENT ON TABLE finance_reconciliation IS '对账记录实体类';
COMMENT ON COLUMN finance_reconciliation.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN finance_reconciliation.create_time IS '创建时间';
COMMENT ON COLUMN finance_reconciliation.update_time IS '更新时间';
COMMENT ON COLUMN finance_reconciliation.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN finance_reconciliation.batch_no IS '对账批次号';
COMMENT ON COLUMN finance_reconciliation.reconciliation_date IS '对账日期';
COMMENT ON COLUMN finance_reconciliation.reconciliation_type IS '对账类型（1-银行流水，2-第三方支付）';
COMMENT ON COLUMN finance_reconciliation.system_amount IS '系统总金额';
COMMENT ON COLUMN finance_reconciliation.external_amount IS '银行/第三方总金额';
COMMENT ON COLUMN finance_reconciliation.difference_amount IS '差异金额';
COMMENT ON COLUMN finance_reconciliation.status IS '对账状态（0-未对账，1-对账中，2-已平账，3-有差异）';
COMMENT ON COLUMN finance_reconciliation.record_count IS '对账笔数';
COMMENT ON COLUMN finance_reconciliation.difference_count IS '差异笔数';
COMMENT ON COLUMN finance_reconciliation.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_finance_reconciliation_reconciliation_type ON finance_reconciliation(reconciliation_type);
CREATE INDEX IF NOT EXISTS idx_finance_reconciliation_status ON finance_reconciliation(status);

-- 退费记录实体类 (Refund)
CREATE TABLE IF NOT EXISTS finance_refund (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    refund_no VARCHAR(255),
    student_id BIGINT,
    student_name VARCHAR(255),
    student_no VARCHAR(255),
    fee_id BIGINT,
    bill_no VARCHAR(255),
    refund_reason INT,
    refund_amount NUMERIC(19,2),
    apply_remark VARCHAR(255),
    apply_user_id BIGINT,
    apply_user_name VARCHAR(255),
    apply_time TIMESTAMP,
    refund_status INT,
    approver_id BIGINT,
    approver_name VARCHAR(255),
    approval_time TIMESTAMP,
    approval_remark VARCHAR(255),
    executor_id BIGINT,
    executor_name VARCHAR(255),
    refund_time TIMESTAMP,
    expected_refund_date DATE,
    refund_method INT,
    bank_account VARCHAR(255),
    bank_name VARCHAR(255),
    account_name VARCHAR(255),
    contact_phone VARCHAR(255),
    voucher_url VARCHAR(255),
    remark VARCHAR(255)
);

COMMENT ON TABLE finance_refund IS '退费记录实体类';
COMMENT ON COLUMN finance_refund.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN finance_refund.create_time IS '创建时间';
COMMENT ON COLUMN finance_refund.update_time IS '更新时间';
COMMENT ON COLUMN finance_refund.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN finance_refund.refund_no IS '退费编号（唯一） 格式: REFUND + 年月日 + 6位序号，如: REFUND20250117000001';
COMMENT ON COLUMN finance_refund.student_id IS '学生ID';
COMMENT ON COLUMN finance_refund.student_name IS '学生姓名';
COMMENT ON COLUMN finance_refund.student_no IS '学号';
COMMENT ON COLUMN finance_refund.fee_id IS '关联账单ID（可选）';
COMMENT ON COLUMN finance_refund.bill_no IS '关联账单编号';
COMMENT ON COLUMN finance_refund.refund_reason IS '退费原因（1-退学, 2-休学, 3-转学, 4-多缴费用, 5-奖学金抵扣, 99-其他）';
COMMENT ON COLUMN finance_refund.refund_amount IS '退费金额（元）';
COMMENT ON COLUMN finance_refund.apply_remark IS '申请说明';
COMMENT ON COLUMN finance_refund.apply_user_id IS '申请人ID';
COMMENT ON COLUMN finance_refund.apply_user_name IS '申请人姓名';
COMMENT ON COLUMN finance_refund.apply_time IS '申请时间';
COMMENT ON COLUMN finance_refund.refund_status IS '退费状态（0-待审批, 1-审批通过, 2-审批拒绝, 3-已退费, 4-已取消）';
COMMENT ON COLUMN finance_refund.approver_id IS '审批人ID';
COMMENT ON COLUMN finance_refund.approver_name IS '审批人姓名';
COMMENT ON COLUMN finance_refund.approval_time IS '审批时间';
COMMENT ON COLUMN finance_refund.approval_remark IS '审批意见';
COMMENT ON COLUMN finance_refund.executor_id IS '退费执行人ID';
COMMENT ON COLUMN finance_refund.executor_name IS '退费执行人姓名';
COMMENT ON COLUMN finance_refund.refund_time IS '退费完成时间';
COMMENT ON COLUMN finance_refund.expected_refund_date IS '预计退费日期';
COMMENT ON COLUMN finance_refund.refund_method IS '退费方式（1-原路退回, 2-银行转账, 3-现金, 4-其他）';
COMMENT ON COLUMN finance_refund.bank_account IS '银行账号';
COMMENT ON COLUMN finance_refund.bank_name IS '开户行';
COMMENT ON COLUMN finance_refund.account_name IS '账户名';
COMMENT ON COLUMN finance_refund.contact_phone IS '联系电话';
COMMENT ON COLUMN finance_refund.voucher_url IS '退费凭证URL';
COMMENT ON COLUMN finance_refund.remark IS '备注说明';

CREATE INDEX IF NOT EXISTS idx_finance_refund_student_id ON finance_refund(student_id);
CREATE INDEX IF NOT EXISTS idx_finance_refund_apply_user_id ON finance_refund(apply_user_id);
CREATE INDEX IF NOT EXISTS idx_finance_refund_refund_status ON finance_refund(refund_status);

-- 员工档案实体 (Employee)
CREATE TABLE IF NOT EXISTS hr_employee (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    employee_code VARCHAR(255),
    name VARCHAR(255),
    id_card VARCHAR(255),
    phone VARCHAR(255),
    email VARCHAR(255),
    department_id BIGINT,
    position_id BIGINT,
    hire_date DATE,
    probation_end_date DATE,
    employee_status INT,
    employee_type INT,
    contract_start_date DATE,
    contract_end_date DATE,
    remark VARCHAR(255)
);

COMMENT ON TABLE hr_employee IS '员工档案实体';
COMMENT ON COLUMN hr_employee.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN hr_employee.create_time IS '创建时间';
COMMENT ON COLUMN hr_employee.update_time IS '更新时间';
COMMENT ON COLUMN hr_employee.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN hr_employee.employee_code IS '工号（唯一）';
COMMENT ON COLUMN hr_employee.name IS '姓名';
COMMENT ON COLUMN hr_employee.id_card IS '身份证号';
COMMENT ON COLUMN hr_employee.phone IS '手机号';
COMMENT ON COLUMN hr_employee.email IS '邮箱';
COMMENT ON COLUMN hr_employee.department_id IS '部门ID';
COMMENT ON COLUMN hr_employee.position_id IS '岗位ID';
COMMENT ON COLUMN hr_employee.hire_date IS '入职日期';
COMMENT ON COLUMN hr_employee.probation_end_date IS '试用期结束日期';
COMMENT ON COLUMN hr_employee.employee_status IS '员工状态（0-试用期，1-正式，2-离职）';
COMMENT ON COLUMN hr_employee.employee_type IS '员工类型（0-全职，1-兼职，2-实习）';
COMMENT ON COLUMN hr_employee.contract_start_date IS '合同开始日期';
COMMENT ON COLUMN hr_employee.contract_end_date IS '合同结束日期';
COMMENT ON COLUMN hr_employee.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_hr_employee_employee_status ON hr_employee(employee_status);
CREATE INDEX IF NOT EXISTS idx_hr_employee_employee_type ON hr_employee(employee_type);

-- 入职记录实体 (EmployeeOnboarding)
CREATE TABLE IF NOT EXISTS hr_employee_onboarding (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    employee_id BIGINT,
    onboarding_date DATE,
    department_id BIGINT,
    position_id BIGINT,
    probation_months INT,
    onboarding_status INT,
    approver VARCHAR(255),
    approve_time TIMESTAMP,
    approve_comments VARCHAR(255)
);

COMMENT ON TABLE hr_employee_onboarding IS '入职记录实体';
COMMENT ON COLUMN hr_employee_onboarding.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN hr_employee_onboarding.create_time IS '创建时间';
COMMENT ON COLUMN hr_employee_onboarding.update_time IS '更新时间';
COMMENT ON COLUMN hr_employee_onboarding.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN hr_employee_onboarding.employee_id IS '员工ID';
COMMENT ON COLUMN hr_employee_onboarding.onboarding_date IS '入职日期';
COMMENT ON COLUMN hr_employee_onboarding.department_id IS '部门ID';
COMMENT ON COLUMN hr_employee_onboarding.position_id IS '岗位ID';
COMMENT ON COLUMN hr_employee_onboarding.probation_months IS '试用期月数';
COMMENT ON COLUMN hr_employee_onboarding.onboarding_status IS '入职状态（0-待审核，1-已通过，2-已拒绝）';
COMMENT ON COLUMN hr_employee_onboarding.approver IS '审批人';
COMMENT ON COLUMN hr_employee_onboarding.approve_time IS '审批时间';
COMMENT ON COLUMN hr_employee_onboarding.approve_comments IS '审批意见';

CREATE INDEX IF NOT EXISTS idx_hr_employee_onboarding_onboarding_status ON hr_employee_onboarding(onboarding_status);

-- 离职记录实体 (EmployeeResignation)
CREATE TABLE IF NOT EXISTS hr_employee_resignation (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    employee_id BIGINT,
    resignation_type INT,
    resignation_date DATE,
    apply_date DATE,
    reason VARCHAR(255),
    handover_status INT,
    settlement_status INT,
    approval_status INT,
    approver VARCHAR(255),
    approve_comments VARCHAR(255)
);

COMMENT ON TABLE hr_employee_resignation IS '离职记录实体';
COMMENT ON COLUMN hr_employee_resignation.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN hr_employee_resignation.create_time IS '创建时间';
COMMENT ON COLUMN hr_employee_resignation.update_time IS '更新时间';
COMMENT ON COLUMN hr_employee_resignation.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN hr_employee_resignation.employee_id IS '员工ID';
COMMENT ON COLUMN hr_employee_resignation.resignation_type IS '离职类型（0-主动离职，1-劝退，2-开除）';
COMMENT ON COLUMN hr_employee_resignation.resignation_date IS '离职日期';
COMMENT ON COLUMN hr_employee_resignation.apply_date IS '申请日期';
COMMENT ON COLUMN hr_employee_resignation.reason IS '离职原因';
COMMENT ON COLUMN hr_employee_resignation.handover_status IS '交接状态（0-待交接，1-已交接）';
COMMENT ON COLUMN hr_employee_resignation.settlement_status IS '结算状态（0-待结算，1-已结算）';
COMMENT ON COLUMN hr_employee_resignation.approval_status IS '审批状态（0-待审批，1-已通过，2-已拒绝）';
COMMENT ON COLUMN hr_employee_resignation.approver IS '审批人';
COMMENT ON COLUMN hr_employee_resignation.approve_comments IS '审批意见';

CREATE INDEX IF NOT EXISTS idx_hr_employee_resignation_resignation_type ON hr_employee_resignation(resignation_type);
CREATE INDEX IF NOT EXISTS idx_hr_employee_resignation_handover_status ON hr_employee_resignation(handover_status);
CREATE INDEX IF NOT EXISTS idx_hr_employee_resignation_settlement_status ON hr_employee_resignation(settlement_status);
CREATE INDEX IF NOT EXISTS idx_hr_employee_resignation_approval_status ON hr_employee_resignation(approval_status);

-- 面试记录实体 (Interview)
CREATE TABLE IF NOT EXISTS hr_interview (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    application_id BIGINT,
    interview_round INT,
    interview_type INT,
    interview_date TIMESTAMP,
    interview_location VARCHAR(255),
    interviewer VARCHAR(255),
    interview_score NUMERIC(19,2),
    interview_comments VARCHAR(255),
    interview_status INT,
    interview_result INT
);

COMMENT ON TABLE hr_interview IS '面试记录实体';
COMMENT ON COLUMN hr_interview.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN hr_interview.create_time IS '创建时间';
COMMENT ON COLUMN hr_interview.update_time IS '更新时间';
COMMENT ON COLUMN hr_interview.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN hr_interview.application_id IS '申请ID';
COMMENT ON COLUMN hr_interview.interview_round IS '面试轮次';
COMMENT ON COLUMN hr_interview.interview_type IS '面试类型（0-初试，1-复试，2-终试）';
COMMENT ON COLUMN hr_interview.interview_date IS '面试时间';
COMMENT ON COLUMN hr_interview.interview_location IS '面试地点';
COMMENT ON COLUMN hr_interview.interviewer IS '面试官';
COMMENT ON COLUMN hr_interview.interview_score IS '面试得分';
COMMENT ON COLUMN hr_interview.interview_comments IS '面试评价';
COMMENT ON COLUMN hr_interview.interview_status IS '状态（0-待面试，1-已完成）';
COMMENT ON COLUMN hr_interview.interview_result IS '结果（0-待定，1-通过，2-不通过）';

CREATE INDEX IF NOT EXISTS idx_hr_interview_interview_type ON hr_interview(interview_type);
CREATE INDEX IF NOT EXISTS idx_hr_interview_interview_status ON hr_interview(interview_status);

-- 职位申请/简历实体 (JobApplication)
CREATE TABLE IF NOT EXISTS hr_job_application (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    job_posting_id BIGINT,
    applicant_name VARCHAR(255),
    phone VARCHAR(255),
    email VARCHAR(255),
    resume_url VARCHAR(255),
    application_date DATE,
    screening_status INT,
    screening_comments VARCHAR(255)
);

COMMENT ON TABLE hr_job_application IS '职位申请/简历实体';
COMMENT ON COLUMN hr_job_application.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN hr_job_application.create_time IS '创建时间';
COMMENT ON COLUMN hr_job_application.update_time IS '更新时间';
COMMENT ON COLUMN hr_job_application.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN hr_job_application.job_posting_id IS '职位ID';
COMMENT ON COLUMN hr_job_application.applicant_name IS '应聘者姓名';
COMMENT ON COLUMN hr_job_application.phone IS '手机号';
COMMENT ON COLUMN hr_job_application.email IS '邮箱';
COMMENT ON COLUMN hr_job_application.resume_url IS '简历附件URL';
COMMENT ON COLUMN hr_job_application.application_date IS '申请日期';
COMMENT ON COLUMN hr_job_application.screening_status IS '筛选状态（0-待筛选，1-已筛选，2-面试中，3-已录用，4-已拒绝）';
COMMENT ON COLUMN hr_job_application.screening_comments IS '筛选备注';

CREATE INDEX IF NOT EXISTS idx_hr_job_application_screening_status ON hr_job_application(screening_status);

-- 招聘职位实体 (JobPosting)
CREATE TABLE IF NOT EXISTS hr_job_posting (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    job_title VARCHAR(255),
    department_id BIGINT,
    position_id BIGINT,
    job_description VARCHAR(255),
    requirements VARCHAR(255),
    headcount INT,
    salary_range VARCHAR(255),
    posting_status INT,
    posting_date DATE,
    closing_date DATE
);

COMMENT ON TABLE hr_job_posting IS '招聘职位实体';
COMMENT ON COLUMN hr_job_posting.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN hr_job_posting.create_time IS '创建时间';
COMMENT ON COLUMN hr_job_posting.update_time IS '更新时间';
COMMENT ON COLUMN hr_job_posting.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN hr_job_posting.job_title IS '职位名称';
COMMENT ON COLUMN hr_job_posting.department_id IS '部门ID';
COMMENT ON COLUMN hr_job_posting.position_id IS '岗位ID';
COMMENT ON COLUMN hr_job_posting.job_description IS '职位描述';
COMMENT ON COLUMN hr_job_posting.requirements IS '任职要求';
COMMENT ON COLUMN hr_job_posting.headcount IS '招聘人数';
COMMENT ON COLUMN hr_job_posting.salary_range IS '薪资范围';
COMMENT ON COLUMN hr_job_posting.posting_status IS '发布状态（0-草稿，1-已发布，2-已关闭）';
COMMENT ON COLUMN hr_job_posting.posting_date IS '发布日期';
COMMENT ON COLUMN hr_job_posting.closing_date IS '截止日期';

CREATE INDEX IF NOT EXISTS idx_hr_job_posting_posting_status ON hr_job_posting(posting_status);

-- 绩效考核实体 (PerformanceEvaluation)
CREATE TABLE IF NOT EXISTS hr_performance_evaluation (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    employee_id BIGINT,
    evaluation_cycle INT,
    evaluation_year INT,
    evaluation_period INT,
    self_score NUMERIC(19,2),
    supervisor_score NUMERIC(19,2),
    final_score NUMERIC(19,2),
    evaluation_status INT,
    comments VARCHAR(255),
    supervisor_id BIGINT
);

COMMENT ON TABLE hr_performance_evaluation IS '绩效考核实体';
COMMENT ON COLUMN hr_performance_evaluation.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN hr_performance_evaluation.create_time IS '创建时间';
COMMENT ON COLUMN hr_performance_evaluation.update_time IS '更新时间';
COMMENT ON COLUMN hr_performance_evaluation.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN hr_performance_evaluation.employee_id IS '员工ID';
COMMENT ON COLUMN hr_performance_evaluation.evaluation_cycle IS '考核周期（0-月度，1-季度，2-年度）';
COMMENT ON COLUMN hr_performance_evaluation.evaluation_year IS '考核年份';
COMMENT ON COLUMN hr_performance_evaluation.evaluation_period IS '考核期数（1-12月或1-4季度）';
COMMENT ON COLUMN hr_performance_evaluation.self_score IS '自评分';
COMMENT ON COLUMN hr_performance_evaluation.supervisor_score IS '上级评分';
COMMENT ON COLUMN hr_performance_evaluation.final_score IS '最终得分';
COMMENT ON COLUMN hr_performance_evaluation.evaluation_status IS '考核状态（0-待自评，1-待上级评分，2-已完成）';
COMMENT ON COLUMN hr_performance_evaluation.comments IS '评语';
COMMENT ON COLUMN hr_performance_evaluation.supervisor_id IS '上级ID';

CREATE INDEX IF NOT EXISTS idx_hr_performance_evaluation_evaluation_status ON hr_performance_evaluation(evaluation_status);

-- 绩效KPI实体 (PerformanceKPI)
CREATE TABLE IF NOT EXISTS hr_performance_kpi (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    kpi_name VARCHAR(255),
    description VARCHAR(255),
    weight NUMERIC(19,2),
    target_value NUMERIC(19,2),
    unit_of_measure VARCHAR(255),
    evaluation_cycle INT,
    status INT
);

COMMENT ON TABLE hr_performance_kpi IS '绩效KPI实体';
COMMENT ON COLUMN hr_performance_kpi.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN hr_performance_kpi.create_time IS '创建时间';
COMMENT ON COLUMN hr_performance_kpi.update_time IS '更新时间';
COMMENT ON COLUMN hr_performance_kpi.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN hr_performance_kpi.kpi_name IS 'KPI名称';
COMMENT ON COLUMN hr_performance_kpi.description IS '描述';
COMMENT ON COLUMN hr_performance_kpi.weight IS '权重（0-100）';
COMMENT ON COLUMN hr_performance_kpi.target_value IS '目标值';
COMMENT ON COLUMN hr_performance_kpi.unit_of_measure IS '计量单位';
COMMENT ON COLUMN hr_performance_kpi.evaluation_cycle IS '考核周期（0-月度，1-季度，2-年度）';
COMMENT ON COLUMN hr_performance_kpi.status IS '状态（0-禁用，1-启用）';

CREATE INDEX IF NOT EXISTS idx_hr_performance_kpi_status ON hr_performance_kpi(status);

-- 薪资记录实体 (Salary)
CREATE TABLE IF NOT EXISTS hr_salary (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    employee_id BIGINT,
    salary_year INT,
    salary_month INT,
    basic_salary NUMERIC(19,2),
    performance_bonus NUMERIC(19,2),
    allowance NUMERIC(19,2),
    overtime_pay NUMERIC(19,2),
    social_insurance NUMERIC(19,2),
    housing_fund NUMERIC(19,2),
    tax_amount NUMERIC(19,2),
    actual_salary NUMERIC(19,2),
    payment_status INT,
    remark VARCHAR(255)
);

COMMENT ON TABLE hr_salary IS '薪资记录实体';
COMMENT ON COLUMN hr_salary.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN hr_salary.create_time IS '创建时间';
COMMENT ON COLUMN hr_salary.update_time IS '更新时间';
COMMENT ON COLUMN hr_salary.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN hr_salary.employee_id IS '员工ID';
COMMENT ON COLUMN hr_salary.salary_year IS '年份';
COMMENT ON COLUMN hr_salary.salary_month IS '月份';
COMMENT ON COLUMN hr_salary.basic_salary IS '基本工资';
COMMENT ON COLUMN hr_salary.performance_bonus IS '绩效奖金';
COMMENT ON COLUMN hr_salary.allowance IS '补贴';
COMMENT ON COLUMN hr_salary.overtime_pay IS '加班费';
COMMENT ON COLUMN hr_salary.social_insurance IS '社保';
COMMENT ON COLUMN hr_salary.housing_fund IS '公积金';
COMMENT ON COLUMN hr_salary.tax_amount IS '个税';
COMMENT ON COLUMN hr_salary.actual_salary IS '实发工资';
COMMENT ON COLUMN hr_salary.payment_status IS '发放状态（0-待发放，1-已发放）';
COMMENT ON COLUMN hr_salary.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_hr_salary_payment_status ON hr_salary(payment_status);

-- 薪资调整记录实体 (SalaryAdjustment)
CREATE TABLE IF NOT EXISTS hr_salary_adjustment (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    employee_id BIGINT,
    old_salary NUMERIC(19,2),
    new_salary NUMERIC(19,2),
    adjustment_reason VARCHAR(255),
    approval_status INT,
    approver VARCHAR(255),
    approve_comments VARCHAR(255),
    effective_date DATE
);

COMMENT ON TABLE hr_salary_adjustment IS '薪资调整记录实体';
COMMENT ON COLUMN hr_salary_adjustment.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN hr_salary_adjustment.create_time IS '创建时间';
COMMENT ON COLUMN hr_salary_adjustment.update_time IS '更新时间';
COMMENT ON COLUMN hr_salary_adjustment.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN hr_salary_adjustment.employee_id IS '员工ID';
COMMENT ON COLUMN hr_salary_adjustment.old_salary IS '原工资';
COMMENT ON COLUMN hr_salary_adjustment.new_salary IS '新工资';
COMMENT ON COLUMN hr_salary_adjustment.adjustment_reason IS '调整原因';
COMMENT ON COLUMN hr_salary_adjustment.approval_status IS '审批状态（0-待审批，1-已通过，2-已拒绝）';
COMMENT ON COLUMN hr_salary_adjustment.approver IS '审批人';
COMMENT ON COLUMN hr_salary_adjustment.approve_comments IS '审批意见';
COMMENT ON COLUMN hr_salary_adjustment.effective_date IS '生效日期';

CREATE INDEX IF NOT EXISTS idx_hr_salary_adjustment_approval_status ON hr_salary_adjustment(approval_status);

-- 培训计划实体 (TrainingPlan)
CREATE TABLE IF NOT EXISTS hr_training_plan (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    training_name VARCHAR(255),
    training_type INT,
    training_start_date DATE,
    training_end_date DATE,
    training_location VARCHAR(255),
    trainer VARCHAR(255),
    max_participants INT,
    training_status INT,
    remark VARCHAR(255)
);

COMMENT ON TABLE hr_training_plan IS '培训计划实体';
COMMENT ON COLUMN hr_training_plan.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN hr_training_plan.create_time IS '创建时间';
COMMENT ON COLUMN hr_training_plan.update_time IS '更新时间';
COMMENT ON COLUMN hr_training_plan.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN hr_training_plan.training_name IS '培训名称';
COMMENT ON COLUMN hr_training_plan.training_type IS '培训类型（0-新员工入职，1-岗位技能，2-管理能力，3-其他）';
COMMENT ON COLUMN hr_training_plan.training_start_date IS '开始日期';
COMMENT ON COLUMN hr_training_plan.training_end_date IS '结束日期';
COMMENT ON COLUMN hr_training_plan.training_location IS '培训地点';
COMMENT ON COLUMN hr_training_plan.trainer IS '讲师';
COMMENT ON COLUMN hr_training_plan.max_participants IS '最大人数';
COMMENT ON COLUMN hr_training_plan.training_status IS '状态（0-计划中，1-报名中，2-进行中，3-已结束）';
COMMENT ON COLUMN hr_training_plan.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_hr_training_plan_training_type ON hr_training_plan(training_type);
CREATE INDEX IF NOT EXISTS idx_hr_training_plan_training_status ON hr_training_plan(training_status);

-- 培训报名实体 (TrainingRegistration)
CREATE TABLE IF NOT EXISTS hr_training_registration (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    training_plan_id BIGINT,
    employee_id BIGINT,
    registration_date TIMESTAMP,
    approval_status INT,
    attendance_status INT,
    exam_score NUMERIC(19,2),
    satisfaction_score NUMERIC(19,2),
    comments VARCHAR(255)
);

COMMENT ON TABLE hr_training_registration IS '培训报名实体';
COMMENT ON COLUMN hr_training_registration.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN hr_training_registration.create_time IS '创建时间';
COMMENT ON COLUMN hr_training_registration.update_time IS '更新时间';
COMMENT ON COLUMN hr_training_registration.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN hr_training_registration.training_plan_id IS '培训计划ID';
COMMENT ON COLUMN hr_training_registration.employee_id IS '员工ID';
COMMENT ON COLUMN hr_training_registration.registration_date IS '报名时间';
COMMENT ON COLUMN hr_training_registration.approval_status IS '审批状态（0-待审批，1-已通过，2-已拒绝）';
COMMENT ON COLUMN hr_training_registration.attendance_status IS '签到状态（0-未签到，1-已签到，2-缺席）';
COMMENT ON COLUMN hr_training_registration.exam_score IS '考试成绩';
COMMENT ON COLUMN hr_training_registration.satisfaction_score IS '满意度评分';
COMMENT ON COLUMN hr_training_registration.comments IS '评价';

CREATE INDEX IF NOT EXISTS idx_hr_training_registration_approval_status ON hr_training_registration(approval_status);
CREATE INDEX IF NOT EXISTS idx_hr_training_registration_attendance_status ON hr_training_registration(attendance_status);

-- PaymentRecord (PaymentRecord)
CREATE TABLE IF NOT EXISTS payment_record (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    student_id BIGINT,
    student_name VARCHAR(255),
    student_no VARCHAR(255),
    fee_id BIGINT,
    bill_no VARCHAR(255),
    payment_amount NUMERIC(19,2),
    payment_method INT,
    payment_status INT,
    transaction_no VARCHAR(255),
    channel_transaction_no VARCHAR(255),
    initiate_time TIMESTAMP,
    complete_time TIMESTAMP,
    receipt_no VARCHAR(255),
    receipt_url VARCHAR(255),
    operator_id BIGINT,
    operator_name VARCHAR(255),
    remark VARCHAR(255),
    amount NUMERIC(19,2),
    payment_date TIMESTAMP,
    status VARCHAR(255)
);

COMMENT ON TABLE payment_record IS 'PaymentRecord';
COMMENT ON COLUMN payment_record.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN payment_record.create_time IS '创建时间';
COMMENT ON COLUMN payment_record.update_time IS '更新时间';
COMMENT ON COLUMN payment_record.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN payment_record.student_id IS 'studentId';
COMMENT ON COLUMN payment_record.student_name IS 'studentName';
COMMENT ON COLUMN payment_record.student_no IS 'studentNo';
COMMENT ON COLUMN payment_record.fee_id IS 'feeId';
COMMENT ON COLUMN payment_record.bill_no IS 'billNo';
COMMENT ON COLUMN payment_record.payment_amount IS 'paymentAmount';
COMMENT ON COLUMN payment_record.payment_method IS 'paymentMethod';
COMMENT ON COLUMN payment_record.payment_status IS 'paymentStatus';
COMMENT ON COLUMN payment_record.transaction_no IS 'transactionNo';
COMMENT ON COLUMN payment_record.channel_transaction_no IS 'channelTransactionNo';
COMMENT ON COLUMN payment_record.initiate_time IS 'initiateTime';
COMMENT ON COLUMN payment_record.complete_time IS 'completeTime';
COMMENT ON COLUMN payment_record.receipt_no IS 'receiptNo';
COMMENT ON COLUMN payment_record.receipt_url IS 'receiptUrl';
COMMENT ON COLUMN payment_record.operator_id IS 'operatorId';
COMMENT ON COLUMN payment_record.operator_name IS 'operatorName';
COMMENT ON COLUMN payment_record.remark IS 'remark';
COMMENT ON COLUMN payment_record.amount IS 'amount';
COMMENT ON COLUMN payment_record.payment_date IS 'paymentDate';
COMMENT ON COLUMN payment_record.status IS 'status';

CREATE INDEX IF NOT EXISTS idx_payment_record_student_id ON payment_record(student_id);
CREATE INDEX IF NOT EXISTS idx_payment_record_payment_status ON payment_record(payment_status);
CREATE INDEX IF NOT EXISTS idx_payment_record_status ON payment_record(status);
