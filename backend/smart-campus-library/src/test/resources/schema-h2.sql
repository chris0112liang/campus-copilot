-- 图书馆模块H2数据库测试表结构

-- 1. 图书表
CREATE TABLE IF NOT EXISTS lib_book (
    id BIGINT PRIMARY KEY,
    isbn VARCHAR(20),
    title VARCHAR(200) NOT NULL,
    author VARCHAR(100),
    publisher VARCHAR(100),
    publish_date DATE,
    category VARCHAR(50),
    location VARCHAR(100),
    total_count INT DEFAULT 1,
    available_count INT DEFAULT 1,
    status INT DEFAULT 1,
    cover_url VARCHAR(500),
    description TEXT,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 2. 借阅记录表
CREATE TABLE IF NOT EXISTS lib_borrow_record (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    book_id BIGINT NOT NULL,
    borrow_date DATE NOT NULL,
    due_date DATE NOT NULL,
    return_date DATE,
    renew_count INT DEFAULT 0,
    status INT DEFAULT 0,
    remark VARCHAR(500),
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 3. 罚款表
CREATE TABLE IF NOT EXISTS lib_fine (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    borrow_id BIGINT,
    amount DECIMAL(10,2) NOT NULL,
    original_amount DECIMAL(10,2),
    reduction_amount DECIMAL(10,2),
    reduction_reason VARCHAR(500),
    reason VARCHAR(500),
    status INT DEFAULT 0,
    pay_time TIMESTAMP,
    payment_method VARCHAR(50),
    transaction_id VARCHAR(100),
    due_date DATE,
    remark VARCHAR(500),
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 4. 阅览室表
CREATE TABLE IF NOT EXISTS lib_reading_room (
    id BIGINT PRIMARY KEY,
    room_code VARCHAR(50) NOT NULL,
    room_name VARCHAR(100) NOT NULL,
    building VARCHAR(50),
    floor INT,
    total_seats INT DEFAULT 0,
    available_seats INT DEFAULT 0,
    status INT DEFAULT 1,
    open_time VARCHAR(10),
    close_time VARCHAR(10),
    description VARCHAR(500),
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 5. 座位表
CREATE TABLE IF NOT EXISTS lib_seat (
    id BIGINT PRIMARY KEY,
    room_id BIGINT NOT NULL,
    seat_code VARCHAR(50) NOT NULL,
    row_num INT,
    column_num INT,
    status INT DEFAULT 1,
    has_power BOOLEAN DEFAULT FALSE,
    has_network BOOLEAN DEFAULT FALSE,
    near_window BOOLEAN DEFAULT FALSE,
    equipment VARCHAR(500),
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 6. 座位预约表
CREATE TABLE IF NOT EXISTS lib_seat_reservation (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    seat_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    reserve_date DATE NOT NULL,
    start_time VARCHAR(10),
    end_time VARCHAR(10),
    status INT DEFAULT 0,
    check_in_time TIMESTAMP,
    check_out_time TIMESTAMP,
    violation_type VARCHAR(50),
    remark VARCHAR(500),
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 创建索引
CREATE INDEX idx_borrow_user ON lib_borrow_record(user_id);
CREATE INDEX idx_borrow_book ON lib_borrow_record(book_id);
CREATE INDEX idx_fine_user ON lib_fine(user_id);
CREATE INDEX idx_fine_borrow ON lib_fine(borrow_id);
CREATE INDEX idx_reservation_user ON lib_seat_reservation(user_id);
CREATE INDEX idx_reservation_date ON lib_seat_reservation(reserve_date);
