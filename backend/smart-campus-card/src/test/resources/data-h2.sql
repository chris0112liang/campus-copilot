-- ===================================
-- 智慧校园一卡通模块 H2 测试数据
-- ===================================

DELETE FROM card_access_record;
DELETE FROM card_recharge;
DELETE FROM card_transaction;
DELETE FROM card_merchant;
DELETE FROM campus_card;

INSERT INTO campus_card (id, user_id, card_number, status, balance, deposit, password,
                         daily_limit, single_limit, issue_date, valid_from, valid_until,
                         create_time, update_time, deleted, version)
VALUES
    (1000, 1000, 'INT2025001000', 'NORMAL', 120.00, 20.00, '123456',
     200.00, 100.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, DATEADD('YEAR', 4, CURRENT_TIMESTAMP),
     CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 0),
    (1001, 1001, 'INT2025001002', 'NORMAL', 80.00, 20.00, '123456',
     200.00, 100.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, DATEADD('YEAR', 4, CURRENT_TIMESTAMP),
     CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 0),
    (1002, 1002, 'INT2025001003', 'FROZEN', 150.00, 20.00, '123456',
     200.00, 100.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, DATEADD('YEAR', 4, CURRENT_TIMESTAMP),
     CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 0),
    (1003, 1003, 'INT2025001004', 'LOST', 50.00, 20.00, '123456',
     200.00, 100.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, DATEADD('YEAR', 4, CURRENT_TIMESTAMP),
     CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 0);

INSERT INTO card_merchant (id, merchant_code, merchant_name, merchant_type, status,
                           contact_person, contact_phone, address, commission_rate,
                           create_time, update_time, deleted)
VALUES
    (2000, 'CANTEEN001', '第一食堂', 'CANTEEN', 'ACTIVE',
     '张经理', '13800001111', '北区第一食堂', 0.0200,
     CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
    (2001, 'STORE001', '校园超市', 'STORE', 'ACTIVE',
     '李经理', '13800002222', '生活区超市', 0.0300,
     CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
    (2002, 'PRINT001', '文印室', 'PRINT', 'INACTIVE',
     '王老师', '13800003333', '教学楼一楼', 0.0100,
     CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

INSERT INTO card_transaction (id, transaction_no, card_id, card_number, transaction_type,
                              amount, balance_before, balance_after, business_type,
                              merchant_id, merchant_name, terminal_no, channel,
                              status, transaction_time, create_time, update_time, deleted)
VALUES
    (3000, 'TXN202510120001', 1000, 'INT2025001000', 'CONSUME',
     15.00, 135.00, 120.00, 'CANTEEN', 2000, '第一食堂', 'POS001', 'POS',
     'SUCCESS', TIMESTAMP '2025-10-12 12:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
    (3001, 'TXN202510120002', 1000, 'INT2025001000', 'RECHARGE',
     50.00, 85.00, 135.00, 'ONLINE', NULL, NULL, 'APP001', 'ONLINE',
     'SUCCESS', TIMESTAMP '2025-10-12 10:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
    (3002, 'TXN202510120003', 1001, 'INT2025001002', 'CONSUME',
     30.00, 110.00, 80.00, 'STORE', 2001, '校园超市', 'POS003', 'POS',
     'SUCCESS', TIMESTAMP '2025-10-12 14:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

INSERT INTO card_recharge (id, recharge_no, card_id, card_number, amount, bonus_amount,
                           actual_amount, recharge_method, status, channel,
                           operator_id, operator_name, recharge_time,
                           create_time, update_time, deleted)
VALUES
    (4000, 'RCG202510120001', 1000, 'INT2025001000', 50.00, 0.00,
     50.00, 'ONLINE', 'SUCCESS', 'WECHAT',
     9000, '系统管理员', TIMESTAMP '2025-10-12 10:00:00',
     CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
    (4001, 'RCG202510120002', 1001, 'INT2025001002', 100.00, 0.00,
     100.00, 'CASH', 'SUCCESS', 'COUNTER',
     9001, '收费员A', TIMESTAMP '2025-10-11 09:00:00',
     CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

INSERT INTO card_access_record (id, card_id, card_no, access_point_id, access_point_name,
                                access_type, direction, access_result, device_no,
                                access_time, create_time, update_time, deleted)
VALUES
    (5000, 1000, 'INT2025001000', 1, '北门',
     'GATE', 'IN', 'SUCCESS', 'GATE001',
     TIMESTAMP '2025-10-12 08:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
    (5001, 1001, 'INT2025001002', 2, '图书馆入口',
     'LIBRARY', 'IN', 'SUCCESS', 'DOOR001',
     TIMESTAMP '2025-10-12 09:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

ALTER TABLE campus_card ALTER COLUMN id RESTART WITH 1100;
ALTER TABLE card_merchant ALTER COLUMN id RESTART WITH 2100;
ALTER TABLE card_transaction ALTER COLUMN id RESTART WITH 3100;
ALTER TABLE card_recharge ALTER COLUMN id RESTART WITH 4100;
ALTER TABLE card_access_record ALTER COLUMN id RESTART WITH 5100;
