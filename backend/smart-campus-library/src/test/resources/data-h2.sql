-- 图书馆模块H2数据库测试数据

-- 清空数据
DELETE FROM lib_fine;
DELETE FROM lib_seat_reservation;
DELETE FROM lib_seat;
DELETE FROM lib_reading_room;
DELETE FROM lib_borrow_record;
DELETE FROM lib_book;

-- 1. 插入测试图书数据
INSERT INTO lib_book (id, isbn, title, author, publisher, publish_date, category, location, total_count, available_count, status, create_time, deleted) VALUES
(1, '978-7-302-12345-1', 'Java编程思想', 'Bruce Eckel', '机械工业出版社', '2020-01-01', '计算机', 'A区-1楼-01架', 5, 3, 1, NOW(), 0),
(2, '978-7-115-54321-2', '深入理解Java虚拟机', '周志明', '电子工业出版社', '2019-06-01', '计算机', 'A区-1楼-02架', 3, 1, 1, NOW(), 0),
(3, '978-7-508-67890-3', '算法导论', 'Thomas H. Cormen', '高等教育出版社', '2018-03-01', '计算机', 'A区-1楼-03架', 4, 2, 1, NOW(), 0);

-- 2. 插入测试借阅记录
INSERT INTO lib_borrow_record (id, user_id, book_id, borrow_date, due_date, return_date, renew_count, status, create_time, deleted) VALUES
(1, 100, 1, '2025-01-01', '2025-10-15', '2025-10-10', 0, 1, NOW(), 0),
(2, 100, 2, '2025-01-05', '2025-10-19', NULL, 0, 0, NOW(), 0),
(3, 101, 3, '2024-12-20', '2025-01-03', '2025-01-08', 1, 1, NOW(), 0);

-- 3. 插入测试罚款数据
INSERT INTO lib_fine (id, user_id, borrow_id, amount, reason, status, due_date, create_time, deleted) VALUES
(1, 100, 1, 5.00, '图书逾期归还5天', 1, '2025-10-17', NOW(), 0),
(2, 101, 3, 8.00, '图书逾期归还8天', 0, '2025-10-15', NOW(), 0);

-- 4. 插入测试阅览室数据
INSERT INTO lib_reading_room (id, room_code, room_name, building, floor, total_seats, available_seats, status, open_time, close_time, create_time, deleted) VALUES
(1, 'LIB-A-301', '第一阅览室', '图书馆A座', 3, 100, 85, 1, '08:00', '22:00', NOW(), 0),
(2, 'LIB-A-401', '第二阅览室', '图书馆A座', 4, 80, 60, 1, '08:00', '22:00', NOW(), 0);

-- 5. 插入测试座位数据
INSERT INTO lib_seat (id, room_id, seat_code, row_num, column_num, status, has_power, has_network, near_window, create_time, deleted) VALUES
(1, 1, 'A-001', 1, 1, 1, TRUE, TRUE, FALSE, NOW(), 0),
(2, 1, 'A-002', 1, 2, 1, TRUE, TRUE, FALSE, NOW(), 0),
(3, 1, 'A-003', 1, 3, 0, TRUE, TRUE, TRUE, NOW(), 0),
(4, 2, 'B-001', 1, 1, 1, FALSE, FALSE, TRUE, NOW(), 0);

-- 6. 插入测试座位预约数据
INSERT INTO lib_seat_reservation (id, user_id, seat_id, room_id, reserve_date, start_time, end_time, status, create_time, deleted) VALUES
(1, 100, 1, 1, '2025-01-03', '09:00', '12:00', 1, NOW(), 0),
(2, 101, 3, 1, '2025-01-03', '14:00', '18:00', 0, NOW(), 0);
