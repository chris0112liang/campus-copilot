-- ==========================================
-- V07  Library Asset
-- 作者: BaSui (自动生成)
-- 日期: 2025-10-24
-- 说明: 共15张表
-- ==========================================

-- 资产台账实体 (Asset)
CREATE TABLE IF NOT EXISTS asset (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    asset_name VARCHAR(255),
    asset_code VARCHAR(255),
    category TEXT,
    specification VARCHAR(255),
    unit VARCHAR(255),
    quantity INT,
    unit_price NUMERIC(19,2),
    total_price NUMERIC(19,2),
    purchase_date DATE,
    supplier VARCHAR(255),
    department_id BIGINT,
    location VARCHAR(255),
    status TEXT,
    service_life INT,
    residual_value NUMERIC(19,2),
    net_value NUMERIC(19,2),
    barcode VARCHAR(255),
    rfid_tag VARCHAR(255),
    remark VARCHAR(255)
);

COMMENT ON TABLE asset IS '资产台账实体';
COMMENT ON COLUMN asset.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN asset.create_time IS '创建时间';
COMMENT ON COLUMN asset.update_time IS '更新时间';
COMMENT ON COLUMN asset.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN asset.asset_name IS '资产名称';
COMMENT ON COLUMN asset.asset_code IS '资产编码（唯一）';
COMMENT ON COLUMN asset.category IS '资产分类';
COMMENT ON COLUMN asset.specification IS '规格型号';
COMMENT ON COLUMN asset.unit IS '计量单位';
COMMENT ON COLUMN asset.quantity IS '数量';
COMMENT ON COLUMN asset.unit_price IS '单价';
COMMENT ON COLUMN asset.total_price IS '总价';
COMMENT ON COLUMN asset.purchase_date IS '采购日期';
COMMENT ON COLUMN asset.supplier IS '供应商';
COMMENT ON COLUMN asset.department_id IS '使用部门ID';
COMMENT ON COLUMN asset.location IS '存放位置';
COMMENT ON COLUMN asset.status IS '资产状态';
COMMENT ON COLUMN asset.service_life IS '使用年限（年）';
COMMENT ON COLUMN asset.residual_value IS '残值';
COMMENT ON COLUMN asset.net_value IS '净值';
COMMENT ON COLUMN asset.barcode IS '条形码';
COMMENT ON COLUMN asset.rfid_tag IS 'RFID标签';
COMMENT ON COLUMN asset.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_asset_status ON asset(status);

-- 设备借用实体 (AssetBorrow)
CREATE TABLE IF NOT EXISTS asset_borrow (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    asset_id BIGINT,
    borrower_id BIGINT,
    borrow_date DATE,
    expected_return_date DATE,
    actual_return_date DATE,
    status TEXT,
    purpose VARCHAR(255),
    remark VARCHAR(255),
    approval_remark VARCHAR(255),
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

COMMENT ON TABLE asset_borrow IS '设备借用实体';
COMMENT ON COLUMN asset_borrow.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN asset_borrow.create_time IS '创建时间';
COMMENT ON COLUMN asset_borrow.update_time IS '更新时间';
COMMENT ON COLUMN asset_borrow.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN asset_borrow.asset_id IS '资产ID';
COMMENT ON COLUMN asset_borrow.borrower_id IS '借用人ID';
COMMENT ON COLUMN asset_borrow.borrow_date IS '借用日期';
COMMENT ON COLUMN asset_borrow.expected_return_date IS '预计归还日期';
COMMENT ON COLUMN asset_borrow.actual_return_date IS '实际归还日期';
COMMENT ON COLUMN asset_borrow.status IS '借用状态';
COMMENT ON COLUMN asset_borrow.purpose IS '借用用途';
COMMENT ON COLUMN asset_borrow.remark IS '备注';
COMMENT ON COLUMN asset_borrow.approval_remark IS '审批备注';
COMMENT ON COLUMN asset_borrow.created_at IS '创建时间';
COMMENT ON COLUMN asset_borrow.updated_at IS '更新时间';

CREATE INDEX IF NOT EXISTS idx_asset_borrow_status ON asset_borrow(status);

-- 资产折旧记录实体 (AssetDepreciation)
CREATE TABLE IF NOT EXISTS asset_depreciation (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    asset_id BIGINT,
    depreciation_method TEXT,
    depreciation_amount NUMERIC(19,2),
    accumulated_depreciation NUMERIC(19,2),
    net_value NUMERIC(19,2),
    depreciation_date DATE,
    created_at TIMESTAMP
);

COMMENT ON TABLE asset_depreciation IS '资产折旧记录实体';
COMMENT ON COLUMN asset_depreciation.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN asset_depreciation.create_time IS '创建时间';
COMMENT ON COLUMN asset_depreciation.update_time IS '更新时间';
COMMENT ON COLUMN asset_depreciation.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN asset_depreciation.asset_id IS '资产ID';
COMMENT ON COLUMN asset_depreciation.depreciation_method IS '折旧方法';
COMMENT ON COLUMN asset_depreciation.depreciation_amount IS '折旧金额';
COMMENT ON COLUMN asset_depreciation.accumulated_depreciation IS '累计折旧';
COMMENT ON COLUMN asset_depreciation.net_value IS '净值';
COMMENT ON COLUMN asset_depreciation.depreciation_date IS '折旧日期';
COMMENT ON COLUMN asset_depreciation.created_at IS '创建时间';

-- 资产盘点任务实体 (AssetInventory)
CREATE TABLE IF NOT EXISTS asset_inventory (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    inventory_no VARCHAR(255),
    inventory_name VARCHAR(255),
    inventory_date DATE,
    department_id BIGINT,
    status TEXT,
    remark VARCHAR(255),
    details TEXT
);

COMMENT ON TABLE asset_inventory IS '资产盘点任务实体';
COMMENT ON COLUMN asset_inventory.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN asset_inventory.create_time IS '创建时间';
COMMENT ON COLUMN asset_inventory.update_time IS '更新时间';
COMMENT ON COLUMN asset_inventory.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN asset_inventory.inventory_no IS '盘点编号';
COMMENT ON COLUMN asset_inventory.inventory_name IS '盘点名称';
COMMENT ON COLUMN asset_inventory.inventory_date IS '盘点日期';
COMMENT ON COLUMN asset_inventory.department_id IS '盘点部门ID';
COMMENT ON COLUMN asset_inventory.status IS '盘点状态';
COMMENT ON COLUMN asset_inventory.remark IS '备注';
COMMENT ON COLUMN asset_inventory.details IS '盘点明细列表（非数据库字段）';

CREATE INDEX IF NOT EXISTS idx_asset_inventory_status ON asset_inventory(status);

-- 资产盘点明细实体 (AssetInventoryDetail)
CREATE TABLE IF NOT EXISTS asset_inventory_detail (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    inventory_id BIGINT,
    asset_id BIGINT,
    expected_quantity INT,
    actual_quantity INT,
    difference INT,
    remark VARCHAR(255)
);

COMMENT ON TABLE asset_inventory_detail IS '资产盘点明细实体';
COMMENT ON COLUMN asset_inventory_detail.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN asset_inventory_detail.create_time IS '创建时间';
COMMENT ON COLUMN asset_inventory_detail.update_time IS '更新时间';
COMMENT ON COLUMN asset_inventory_detail.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN asset_inventory_detail.inventory_id IS '盘点任务ID';
COMMENT ON COLUMN asset_inventory_detail.asset_id IS '资产ID';
COMMENT ON COLUMN asset_inventory_detail.expected_quantity IS '账面数量';
COMMENT ON COLUMN asset_inventory_detail.actual_quantity IS '实际数量';
COMMENT ON COLUMN asset_inventory_detail.difference IS '差异数量（实际-账面）';
COMMENT ON COLUMN asset_inventory_detail.remark IS '备注';

-- 设备维修实体 (AssetMaintenance)
CREATE TABLE IF NOT EXISTS asset_maintenance (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    asset_id BIGINT,
    fault_description VARCHAR(255),
    applicant_id BIGINT,
    apply_date DATE,
    assigned_to BIGINT,
    start_date DATE,
    complete_date DATE,
    status TEXT,
    cost NUMERIC(19,2),
    remark VARCHAR(255),
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

COMMENT ON TABLE asset_maintenance IS '设备维修实体';
COMMENT ON COLUMN asset_maintenance.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN asset_maintenance.create_time IS '创建时间';
COMMENT ON COLUMN asset_maintenance.update_time IS '更新时间';
COMMENT ON COLUMN asset_maintenance.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN asset_maintenance.asset_id IS '资产ID';
COMMENT ON COLUMN asset_maintenance.fault_description IS '故障描述';
COMMENT ON COLUMN asset_maintenance.applicant_id IS '申请人ID';
COMMENT ON COLUMN asset_maintenance.apply_date IS '申请日期';
COMMENT ON COLUMN asset_maintenance.assigned_to IS '维修人ID';
COMMENT ON COLUMN asset_maintenance.start_date IS '开始维修日期';
COMMENT ON COLUMN asset_maintenance.complete_date IS '完成日期';
COMMENT ON COLUMN asset_maintenance.status IS '维修状态';
COMMENT ON COLUMN asset_maintenance.cost IS '维修费用';
COMMENT ON COLUMN asset_maintenance.remark IS '维修说明';
COMMENT ON COLUMN asset_maintenance.created_at IS '创建时间';
COMMENT ON COLUMN asset_maintenance.updated_at IS '更新时间';

CREATE INDEX IF NOT EXISTS idx_asset_maintenance_status ON asset_maintenance(status);

-- 采购申请实体 (AssetPurchase)
CREATE TABLE IF NOT EXISTS asset_purchase (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    purchase_no VARCHAR(255),
    purchase_name VARCHAR(255),
    department_id BIGINT,
    applicant_id BIGINT,
    total_amount NUMERIC(19,2),
    status TEXT,
    apply_date DATE,
    approve_date DATE,
    remark VARCHAR(255),
    workflow_instance_id VARCHAR(255)
);

COMMENT ON TABLE asset_purchase IS '采购申请实体';
COMMENT ON COLUMN asset_purchase.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN asset_purchase.create_time IS '创建时间';
COMMENT ON COLUMN asset_purchase.update_time IS '更新时间';
COMMENT ON COLUMN asset_purchase.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN asset_purchase.purchase_no IS '采购单号';
COMMENT ON COLUMN asset_purchase.purchase_name IS '采购名称';
COMMENT ON COLUMN asset_purchase.department_id IS '申请部门ID';
COMMENT ON COLUMN asset_purchase.applicant_id IS '申请人ID';
COMMENT ON COLUMN asset_purchase.total_amount IS '总金额';
COMMENT ON COLUMN asset_purchase.status IS '审批状态';
COMMENT ON COLUMN asset_purchase.apply_date IS '申请日期';
COMMENT ON COLUMN asset_purchase.approve_date IS '审批日期';
COMMENT ON COLUMN asset_purchase.remark IS '备注';
COMMENT ON COLUMN asset_purchase.workflow_instance_id IS '工作流实例ID';

CREATE INDEX IF NOT EXISTS idx_asset_purchase_status ON asset_purchase(status);

-- 资产报废实体 (AssetScrap)
CREATE TABLE IF NOT EXISTS asset_scrap (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    asset_id BIGINT,
    scrap_reason VARCHAR(255),
    applicant_id BIGINT,
    apply_date DATE,
    status TEXT,
    approve_date DATE,
    dispose_method VARCHAR(255),
    dispose_date DATE,
    residual_value NUMERIC(19,2),
    remark VARCHAR(255),
    approval_remark VARCHAR(255),
    workflow_instance_id VARCHAR(255),
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

COMMENT ON TABLE asset_scrap IS '资产报废实体';
COMMENT ON COLUMN asset_scrap.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN asset_scrap.create_time IS '创建时间';
COMMENT ON COLUMN asset_scrap.update_time IS '更新时间';
COMMENT ON COLUMN asset_scrap.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN asset_scrap.asset_id IS '资产ID';
COMMENT ON COLUMN asset_scrap.scrap_reason IS '报废原因';
COMMENT ON COLUMN asset_scrap.applicant_id IS '申请人ID';
COMMENT ON COLUMN asset_scrap.apply_date IS '申请日期';
COMMENT ON COLUMN asset_scrap.status IS '审批状态';
COMMENT ON COLUMN asset_scrap.approve_date IS '审批日期';
COMMENT ON COLUMN asset_scrap.dispose_method IS '处置方式';
COMMENT ON COLUMN asset_scrap.dispose_date IS '处置日期';
COMMENT ON COLUMN asset_scrap.residual_value IS '残值收入';
COMMENT ON COLUMN asset_scrap.remark IS '备注';
COMMENT ON COLUMN asset_scrap.approval_remark IS '审批备注';
COMMENT ON COLUMN asset_scrap.workflow_instance_id IS '工作流实例ID';
COMMENT ON COLUMN asset_scrap.created_at IS '创建时间';
COMMENT ON COLUMN asset_scrap.updated_at IS '更新时间';

CREATE INDEX IF NOT EXISTS idx_asset_scrap_status ON asset_scrap(status);

-- 信用积分实体类 (CreditScore)
CREATE TABLE IF NOT EXISTS lib_credit_score (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    user_id BIGINT,
    score INT,
    level VARCHAR(255),
    total_borrow_count INT,
    on_time_return_count INT,
    overdue_count INT,
    violation_count INT,
    is_blacklisted INT,
    blacklist_reason VARCHAR(255),
    blacklist_release_time TIMESTAMP
);

COMMENT ON TABLE lib_credit_score IS '信用积分实体类';
COMMENT ON COLUMN lib_credit_score.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN lib_credit_score.create_time IS '创建时间';
COMMENT ON COLUMN lib_credit_score.update_time IS '更新时间';
COMMENT ON COLUMN lib_credit_score.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN lib_credit_score.user_id IS '用户ID';
COMMENT ON COLUMN lib_credit_score.score IS '当前积分（0-100）';
COMMENT ON COLUMN lib_credit_score.level IS '信用等级：EXCELLENT-优秀(90-100)，GOOD-良好(70-89)，NORMAL-一般(50-69)，POOR-较差(30-49)，BAD-差(0-29)';
COMMENT ON COLUMN lib_credit_score.total_borrow_count IS '总借阅次数';
COMMENT ON COLUMN lib_credit_score.on_time_return_count IS '按时归还次数';
COMMENT ON COLUMN lib_credit_score.overdue_count IS '逾期次数';
COMMENT ON COLUMN lib_credit_score.violation_count IS '违约次数（逾期超过30天）';
COMMENT ON COLUMN lib_credit_score.is_blacklisted IS '是否黑名单（0-否 1-是）';
COMMENT ON COLUMN lib_credit_score.blacklist_reason IS '黑名单原因';
COMMENT ON COLUMN lib_credit_score.blacklist_release_time IS '黑名单解除时间';

CREATE INDEX IF NOT EXISTS idx_lib_credit_score_user_id ON lib_credit_score(user_id);

-- 罚款实体类 (Fine)
CREATE TABLE IF NOT EXISTS lib_fine (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    user_id BIGINT,
    borrow_id BIGINT,
    amount NUMERIC(19,2),
    original_amount NUMERIC(19,2),
    reduction_amount NUMERIC(19,2),
    reduction_reason VARCHAR(255),
    reason VARCHAR(255),
    status INT,
    pay_time TIMESTAMP,
    payment_method VARCHAR(255),
    transaction_id VARCHAR(255),
    due_date DATE,
    remark VARCHAR(255)
);

COMMENT ON TABLE lib_fine IS '罚款实体类';
COMMENT ON COLUMN lib_fine.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN lib_fine.create_time IS '创建时间';
COMMENT ON COLUMN lib_fine.update_time IS '更新时间';
COMMENT ON COLUMN lib_fine.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN lib_fine.user_id IS '用户ID';
COMMENT ON COLUMN lib_fine.borrow_id IS '借阅记录ID';
COMMENT ON COLUMN lib_fine.amount IS '罚款金额';
COMMENT ON COLUMN lib_fine.original_amount IS '原始罚款金额（减免前）';
COMMENT ON COLUMN lib_fine.reduction_amount IS '减免金额';
COMMENT ON COLUMN lib_fine.reduction_reason IS '减免原因';
COMMENT ON COLUMN lib_fine.reason IS '罚款原因';
COMMENT ON COLUMN lib_fine.status IS '状态：0-未缴纳 1-已缴纳 2-已减免';
COMMENT ON COLUMN lib_fine.pay_time IS '支付时间';
COMMENT ON COLUMN lib_fine.payment_method IS '支付方式';
COMMENT ON COLUMN lib_fine.transaction_id IS '交易ID';
COMMENT ON COLUMN lib_fine.due_date IS '应缴日期';
COMMENT ON COLUMN lib_fine.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_lib_fine_user_id ON lib_fine(user_id);
CREATE INDEX IF NOT EXISTS idx_lib_fine_status ON lib_fine(status);

-- 图书信息实体 (Book)
CREATE TABLE IF NOT EXISTS library_book (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    isbn VARCHAR(255),
    title VARCHAR(255),
    author VARCHAR(255),
    publisher VARCHAR(255),
    publish_date DATE,
    category_id BIGINT,
    category_name VARCHAR(255),
    category VARCHAR(255),
    location VARCHAR(255),
    total_count INT,
    available_count INT,
    borrowed_count INT,
    reserved_count INT,
    price NUMERIC(19,2),
    pages INT,
    language VARCHAR(255),
    cover_url VARCHAR(255),
    description VARCHAR(255),
    keywords VARCHAR(255),
    status VARCHAR(255),
    view_count INT,
    borrow_count INT,
    rating NUMERIC(19,2),
    version INT
);

COMMENT ON TABLE library_book IS '图书信息实体';
COMMENT ON COLUMN library_book.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN library_book.create_time IS '创建时间';
COMMENT ON COLUMN library_book.update_time IS '更新时间';
COMMENT ON COLUMN library_book.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN library_book.isbn IS 'ISBN编号';
COMMENT ON COLUMN library_book.title IS '书名';
COMMENT ON COLUMN library_book.author IS '作者';
COMMENT ON COLUMN library_book.publisher IS '出版社';
COMMENT ON COLUMN library_book.publish_date IS '出版日期';
COMMENT ON COLUMN library_book.category_id IS '分类ID';
COMMENT ON COLUMN library_book.category_name IS '分类名称';
COMMENT ON COLUMN library_book.category IS '分类';
COMMENT ON COLUMN library_book.location IS '书架位置';
COMMENT ON COLUMN library_book.total_count IS '总册数';
COMMENT ON COLUMN library_book.available_count IS '可借册数';
COMMENT ON COLUMN library_book.borrowed_count IS '已借出数';
COMMENT ON COLUMN library_book.reserved_count IS '预约数';
COMMENT ON COLUMN library_book.price IS '价格';
COMMENT ON COLUMN library_book.pages IS '页数';
COMMENT ON COLUMN library_book.language IS '语言';
COMMENT ON COLUMN library_book.cover_url IS '封面图片URL';
COMMENT ON COLUMN library_book.description IS '简介';
COMMENT ON COLUMN library_book.keywords IS '关键词';
COMMENT ON COLUMN library_book.status IS '状态（AVAILABLE-可用，UNAVAILABLE-不可用，DAMAGED-损坏，LOST-丢失）';
COMMENT ON COLUMN library_book.view_count IS '浏览次数';
COMMENT ON COLUMN library_book.borrow_count IS '借阅次数';
COMMENT ON COLUMN library_book.rating IS '评分（1-5分）';
COMMENT ON COLUMN library_book.version IS '乐观锁版本';

CREATE INDEX IF NOT EXISTS idx_library_book_status ON library_book(status);

-- 借阅记录实体 (BorrowRecord)
CREATE TABLE IF NOT EXISTS library_borrow_record (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    user_id BIGINT,
    user_name VARCHAR(255),
    book_id BIGINT,
    book_title VARCHAR(255),
    book_isbn VARCHAR(255),
    borrow_date DATE,
    due_date DATE,
    return_date DATE,
    renew_count INT,
    max_renew_count INT,
    status VARCHAR(255),
    fine_amount NUMERIC(19,2),
    fine_paid BOOLEAN,
    borrow_operator_id BIGINT,
    return_operator_id BIGINT,
    borrow_location VARCHAR(255),
    return_location VARCHAR(255),
    remark VARCHAR(255),
    rating INT,
    review VARCHAR(255),
    overdue_reminded BOOLEAN,
    due_reminded BOOLEAN,
    version INT
);

COMMENT ON TABLE library_borrow_record IS '借阅记录实体';
COMMENT ON COLUMN library_borrow_record.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN library_borrow_record.create_time IS '创建时间';
COMMENT ON COLUMN library_borrow_record.update_time IS '更新时间';
COMMENT ON COLUMN library_borrow_record.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN library_borrow_record.user_id IS '用户ID';
COMMENT ON COLUMN library_borrow_record.user_name IS '用户姓名';
COMMENT ON COLUMN library_borrow_record.book_id IS '图书ID';
COMMENT ON COLUMN library_borrow_record.book_title IS '书名';
COMMENT ON COLUMN library_borrow_record.book_isbn IS 'ISBN';
COMMENT ON COLUMN library_borrow_record.borrow_date IS '借阅日期';
COMMENT ON COLUMN library_borrow_record.due_date IS '应还日期';
COMMENT ON COLUMN library_borrow_record.return_date IS '实际归还日期';
COMMENT ON COLUMN library_borrow_record.renew_count IS '续借次数';
COMMENT ON COLUMN library_borrow_record.max_renew_count IS '最大续借次数';
COMMENT ON COLUMN library_borrow_record.status IS '状态（BORROWED-在借，RETURNED-已还，OVERDUE-逾期，LOST-丢失，DAMAGED-损坏）';
COMMENT ON COLUMN library_borrow_record.fine_amount IS '罚款金额';
COMMENT ON COLUMN library_borrow_record.fine_paid IS '罚款是否已缴纳';
COMMENT ON COLUMN library_borrow_record.borrow_operator_id IS '操作员ID（借书时）';
COMMENT ON COLUMN library_borrow_record.return_operator_id IS '操作员ID（还书时）';
COMMENT ON COLUMN library_borrow_record.borrow_location IS '借书地点';
COMMENT ON COLUMN library_borrow_record.return_location IS '还书地点';
COMMENT ON COLUMN library_borrow_record.remark IS '备注';
COMMENT ON COLUMN library_borrow_record.rating IS '评分（1-5分，还书后可评）';
COMMENT ON COLUMN library_borrow_record.review IS '评价内容';
COMMENT ON COLUMN library_borrow_record.overdue_reminded IS '是否已发送逾期提醒';
COMMENT ON COLUMN library_borrow_record.due_reminded IS '是否已发送到期提醒';
COMMENT ON COLUMN library_borrow_record.version IS '乐观锁版本';

CREATE INDEX IF NOT EXISTS idx_library_borrow_record_user_id ON library_borrow_record(user_id);
CREATE INDEX IF NOT EXISTS idx_library_borrow_record_status ON library_borrow_record(status);

-- 阅览室实体 (ReadingRoom)
CREATE TABLE IF NOT EXISTS library_reading_room (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    room_name VARCHAR(255),
    room_no VARCHAR(255),
    floor VARCHAR(255),
    building VARCHAR(255),
    room_type VARCHAR(255),
    total_seats INT,
    available_seats INT,
    open_time TIME,
    close_time TIME,
    status VARCHAR(255),
    area DOUBLE PRECISION,
    capacity INT,
    bookable BOOLEAN,
    requires_permission BOOLEAN,
    allowed_user_types VARCHAR(255),
    facilities VARCHAR(255),
    image_url VARCHAR(255),
    description VARCHAR(255),
    manager_id BIGINT,
    manager_name VARCHAR(255),
    contact_phone VARCHAR(255),
    today_reservations INT,
    total_reservations INT,
    popularity INT,
    sort_order INT,
    remark VARCHAR(255),
    version INT
);

COMMENT ON TABLE library_reading_room IS '阅览室实体';
COMMENT ON COLUMN library_reading_room.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN library_reading_room.create_time IS '创建时间';
COMMENT ON COLUMN library_reading_room.update_time IS '更新时间';
COMMENT ON COLUMN library_reading_room.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN library_reading_room.room_name IS '阅览室名称';
COMMENT ON COLUMN library_reading_room.room_no IS '阅览室编号';
COMMENT ON COLUMN library_reading_room.floor IS '楼层';
COMMENT ON COLUMN library_reading_room.building IS '建筑物';
COMMENT ON COLUMN library_reading_room.room_type IS '阅览室类型（GENERAL-普通阅览室，VIP-贵宾阅览室，SILENT-静音阅览室，GROUP-讨论室）';
COMMENT ON COLUMN library_reading_room.total_seats IS '总座位数';
COMMENT ON COLUMN library_reading_room.available_seats IS '可用座位数';
COMMENT ON COLUMN library_reading_room.open_time IS '开放时间（开始）';
COMMENT ON COLUMN library_reading_room.close_time IS '开放时间（结束）';
COMMENT ON COLUMN library_reading_room.status IS '状态（OPEN-开放中，CLOSED-关闭，MAINTENANCE-维护中，FULL-已满）';
COMMENT ON COLUMN library_reading_room.area IS '面积（平方米）';
COMMENT ON COLUMN library_reading_room.capacity IS '容纳人数';
COMMENT ON COLUMN library_reading_room.bookable IS '是否支持在线预约';
COMMENT ON COLUMN library_reading_room.requires_permission IS '是否需要权限（VIP等）';
COMMENT ON COLUMN library_reading_room.allowed_user_types IS '允许的用户类型（多个用逗号分隔）';
COMMENT ON COLUMN library_reading_room.facilities IS '设施描述（WiFi、空调、打印机等）';
COMMENT ON COLUMN library_reading_room.image_url IS '阅览室图片';
COMMENT ON COLUMN library_reading_room.description IS '阅览室简介';
COMMENT ON COLUMN library_reading_room.manager_id IS '管理员ID';
COMMENT ON COLUMN library_reading_room.manager_name IS '管理员姓名';
COMMENT ON COLUMN library_reading_room.contact_phone IS '联系电话';
COMMENT ON COLUMN library_reading_room.today_reservations IS '今日预约数';
COMMENT ON COLUMN library_reading_room.total_reservations IS '总预约数';
COMMENT ON COLUMN library_reading_room.popularity IS '热度值';
COMMENT ON COLUMN library_reading_room.sort_order IS '排序号';
COMMENT ON COLUMN library_reading_room.remark IS '备注';
COMMENT ON COLUMN library_reading_room.version IS '乐观锁版本';

CREATE INDEX IF NOT EXISTS idx_library_reading_room_room_type ON library_reading_room(room_type);
CREATE INDEX IF NOT EXISTS idx_library_reading_room_status ON library_reading_room(status);
CREATE INDEX IF NOT EXISTS idx_library_reading_room_allowed_user_types ON library_reading_room(allowed_user_types);

-- 座位实体 (Seat)
CREATE TABLE IF NOT EXISTS library_seat (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    room_id BIGINT,
    room_name VARCHAR(255),
    seat_no VARCHAR(255),
    floor VARCHAR(255),
    area VARCHAR(255),
    seat_type VARCHAR(255),
    position_x INT,
    position_y INT,
    is_window BOOLEAN,
    has_power BOOLEAN,
    has_lamp BOOLEAN,
    has_locker BOOLEAN,
    status VARCHAR(255),
    qr_code VARCHAR(255),
    current_reservation_id BIGINT,
    today_usage_count INT,
    total_usage_count INT,
    popularity INT,
    bookable BOOLEAN,
    remark VARCHAR(255),
    sort_order INT,
    version INT
);

COMMENT ON TABLE library_seat IS '座位实体';
COMMENT ON COLUMN library_seat.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN library_seat.create_time IS '创建时间';
COMMENT ON COLUMN library_seat.update_time IS '更新时间';
COMMENT ON COLUMN library_seat.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN library_seat.room_id IS '阅览室ID';
COMMENT ON COLUMN library_seat.room_name IS '阅览室名称';
COMMENT ON COLUMN library_seat.seat_no IS '座位号';
COMMENT ON COLUMN library_seat.floor IS '楼层';
COMMENT ON COLUMN library_seat.area IS '区域（A区、B区等）';
COMMENT ON COLUMN library_seat.seat_type IS '座位类型（SINGLE-单人，DOUBLE-双人，GROUP-多人）';
COMMENT ON COLUMN library_seat.position_x IS '位置X坐标';
COMMENT ON COLUMN library_seat.position_y IS '位置Y坐标';
COMMENT ON COLUMN library_seat.is_window IS '是否靠窗';
COMMENT ON COLUMN library_seat.has_power IS '是否有电源';
COMMENT ON COLUMN library_seat.has_lamp IS '是否有台灯';
COMMENT ON COLUMN library_seat.has_locker IS '是否有储物柜';
COMMENT ON COLUMN library_seat.status IS '状态（AVAILABLE-可用，OCCUPIED-使用中，RESERVED-已预约，MAINTENANCE-维护中，DISABLED-禁用）';
COMMENT ON COLUMN library_seat.qr_code IS '二维码';
COMMENT ON COLUMN library_seat.current_reservation_id IS '当前预约ID';
COMMENT ON COLUMN library_seat.today_usage_count IS '今日使用次数';
COMMENT ON COLUMN library_seat.total_usage_count IS '总使用次数';
COMMENT ON COLUMN library_seat.popularity IS '热度值（基于使用频率）';
COMMENT ON COLUMN library_seat.bookable IS '是否支持在线预约';
COMMENT ON COLUMN library_seat.remark IS '备注';
COMMENT ON COLUMN library_seat.sort_order IS '排序号';
COMMENT ON COLUMN library_seat.version IS '乐观锁版本';

CREATE INDEX IF NOT EXISTS idx_library_seat_seat_type ON library_seat(seat_type);
CREATE INDEX IF NOT EXISTS idx_library_seat_status ON library_seat(status);

-- 座位预约实体 (SeatReservation)
CREATE TABLE IF NOT EXISTS library_seat_reservation (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    user_id BIGINT,
    user_name VARCHAR(255),
    room_id BIGINT,
    room_name VARCHAR(255),
    seat_id BIGINT,
    seat_no VARCHAR(255),
    reserve_date DATE,
    start_time TIME,
    end_time TIME,
    checkin_time TIMESTAMP,
    checkout_time TIMESTAMP,
    leave_time TIMESTAMP,
    return_time TIMESTAMP,
    status VARCHAR(255),
    violation_type VARCHAR(255),
    violation_count INT,
    source VARCHAR(255),
    qr_code VARCHAR(255),
    cancel_reason VARCHAR(255),
    remark VARCHAR(255),
    reminded BOOLEAN,
    credit_deducted INT,
    version INT
);

COMMENT ON TABLE library_seat_reservation IS '座位预约实体';
COMMENT ON COLUMN library_seat_reservation.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN library_seat_reservation.create_time IS '创建时间';
COMMENT ON COLUMN library_seat_reservation.update_time IS '更新时间';
COMMENT ON COLUMN library_seat_reservation.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN library_seat_reservation.user_id IS '用户ID';
COMMENT ON COLUMN library_seat_reservation.user_name IS '用户姓名';
COMMENT ON COLUMN library_seat_reservation.room_id IS '阅览室ID';
COMMENT ON COLUMN library_seat_reservation.room_name IS '阅览室名称';
COMMENT ON COLUMN library_seat_reservation.seat_id IS '座位ID';
COMMENT ON COLUMN library_seat_reservation.seat_no IS '座位号';
COMMENT ON COLUMN library_seat_reservation.reserve_date IS '预约日期';
COMMENT ON COLUMN library_seat_reservation.start_time IS '开始时间';
COMMENT ON COLUMN library_seat_reservation.end_time IS '结束时间';
COMMENT ON COLUMN library_seat_reservation.checkin_time IS '签到时间';
COMMENT ON COLUMN library_seat_reservation.checkout_time IS '签退时间';
COMMENT ON COLUMN library_seat_reservation.leave_time IS '暂离时间';
COMMENT ON COLUMN library_seat_reservation.return_time IS '暂离返回时间';
COMMENT ON COLUMN library_seat_reservation.status IS '状态（RESERVED-已预约，CHECKED_IN-已签到，TEMPORARY_LEAVE-暂离，COMPLETED-已完成， CANCELLED-已取消，VIOLATED-违约，EXPIRED-已过期）';
COMMENT ON COLUMN library_seat_reservation.violation_type IS '违约类型（NO_SHOW-未签到，LATE_CHECKIN-迟到签到，EARLY_LEAVE-早退， LONG_LEAVE-长时间离开，NO_CHECKOUT-未签退）';
COMMENT ON COLUMN library_seat_reservation.violation_count IS '违约次数（累计）';
COMMENT ON COLUMN library_seat_reservation.source IS '预约来源（WEB-网页，APP-手机应用，WECHAT-微信，ONSITE-现场）';
COMMENT ON COLUMN library_seat_reservation.qr_code IS '座位二维码';
COMMENT ON COLUMN library_seat_reservation.cancel_reason IS '取消原因';
COMMENT ON COLUMN library_seat_reservation.remark IS '备注';
COMMENT ON COLUMN library_seat_reservation.reminded IS '是否已发送提醒';
COMMENT ON COLUMN library_seat_reservation.credit_deducted IS '信用分扣除';
COMMENT ON COLUMN library_seat_reservation.version IS '乐观锁版本';

CREATE INDEX IF NOT EXISTS idx_library_seat_reservation_user_id ON library_seat_reservation(user_id);
CREATE INDEX IF NOT EXISTS idx_library_seat_reservation_status ON library_seat_reservation(status);
CREATE INDEX IF NOT EXISTS idx_library_seat_reservation_violation_type ON library_seat_reservation(violation_type);
