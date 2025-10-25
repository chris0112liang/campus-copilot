-- 测试数据

-- 插入测试用户
INSERT INTO sys_user (id, username, password, real_name, user_type, status, deleted)
VALUES (1, 'student001', 'password', '张三', 'STUDENT', 1, 0),
       (2, 'student002', 'password', '李四', 'STUDENT', 1, 0),
       (3, 'student003', 'password', '王五', 'STUDENT', 1, 0),
       (999, 'student999', 'password', '测试学生', 'STUDENT', 1, 0);

-- 插入学生档案
INSERT INTO student_profile (id, student_id, student_no, major_id, major_name, grade, enrollment_year, status, deleted)
VALUES (1, 1, '2021001', 1, '计算机科学与技术', 2021, 2021, 1, 0),
       (2, 2, '2021002', 1, '计算机科学与技术', 2021, 2021, 1, 0),
       (3, 3, '2021003', 2, '软件工程', 2021, 2021, 1, 0),
       (999, 999, '2021999', 1, '计算机科学与技术', 2021, 2021, 1, 0);

-- 插入成绩数据 (学生1: 优秀)
INSERT INTO edu_score (id, course_id, student_id, semester, usual_score, exam_score, total_score, grade, gpa, status,
                       deleted)
VALUES (1, 101, 1, '2025-1', 90, 95, 93.5, 'A', 4.0, 1, 0),
       (2, 102, 1, '2025-1', 88, 92, 90.8, 'A', 4.0, 1, 0),
       (3, 103, 1, '2025-1', 85, 88, 87.1, 'B', 3.0, 1, 0);

-- 插入成绩数据 (学生999: 较差，多门挂科)
INSERT INTO edu_score (id, course_id, student_id, semester, usual_score, exam_score, total_score, grade, gpa, status,
                       deleted)
VALUES (10, 101, 999, '2025-1', 45, 50, 48.5, 'F', 0.0, 1, 0),
       (11, 102, 999, '2025-1', 50, 55, 53.5, 'F', 0.0, 1, 0),
       (12, 103, 999, '2025-1', 55, 60, 58.5, 'F', 0.0, 1, 0);

-- 插入学生学分数据
INSERT INTO student_credits (id, student_id, total_credits, required_credits, elective_credits, deleted)
VALUES (1, 1, 120, 140, 20, 0),
       (2, 2, 100, 140, 15, 0),
       (3, 3, 80, 140, 10, 0),
       (999, 999, 50, 140, 5, 0);

-- 插入缴费记录
INSERT INTO payment_record (id, student_id, fee_id, amount, payment_method, payment_time, deleted)
VALUES (1, 1, 1, 5000, 'WECHAT', '2025-10-10 10:00:00', 0),
       (2, 2, 1, 5000, 'ALIPAY', '2025-02-15 11:00:00', 0),
       (3, 3, 1, 5000, 'BANK', '2025-03-20 12:00:00', 0);

-- 插入预警规则
INSERT INTO data_warning_rule (id, rule_code, rule_name, warning_type, warning_level, description, threshold, weight,
                                enabled, priority, scope, deleted)
VALUES (1, 'FAIL_GPA_LOW', 'GPA过低预警', 'FAIL', 2, '当学生GPA低于2.0时触发', 2.0, 0.8, TRUE, 1, 'ALL', 0),
       (2, 'FAIL_COURSE_COUNT', '挂科门数预警', 'FAIL', 3, '当学生挂科门数超过3门时触发', 3.0, 0.9, TRUE, 1, 'ALL', 0);

-- 插入BI看板配置
INSERT INTO data_bi_dashboard (id, dashboard_code, dashboard_name, dashboard_type, description, refresh_interval,
                                cache_enabled, cache_duration, is_public, enabled, deleted)
VALUES (1, 'ENROLLMENT', '招生数据看板', 'ENROLLMENT', '展示招生进度、生源分析等数据', 60, TRUE, 30, TRUE, TRUE, 0),
       (2, 'TEACHING', '教学质量看板', 'TEACHING', '展示出勤率、挂科率、评教结果等数据', 30, TRUE, 15, TRUE, TRUE, 0);
