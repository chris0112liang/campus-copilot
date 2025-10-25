-- H2测试数据库表结构

-- ========================================
-- 用户管理表（核心RBAC）
-- ========================================

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    real_name VARCHAR(50),
    email VARCHAR(100),
    phone VARCHAR(20),
    gender SMALLINT DEFAULT 0,
    avatar VARCHAR(500),
    class_name VARCHAR(100),
    student_no VARCHAR(50),
    department_id BIGINT,
    status SMALLINT NOT NULL DEFAULT 1,
    remark VARCHAR(500),
    login_fail_count INT DEFAULT 0,
    lock_time TIMESTAMP,
    last_login_time TIMESTAMP,
    last_login_ip VARCHAR(50),
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_user_username ON sys_user(username);
CREATE INDEX IF NOT EXISTS idx_user_status ON sys_user(status);

-- 角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT PRIMARY KEY,
    role_name VARCHAR(50) NOT NULL,
    role_key VARCHAR(50) NOT NULL UNIQUE,
    status SMALLINT NOT NULL DEFAULT 1,
    remark VARCHAR(500),
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_role_key ON sys_role(role_key);
CREATE INDEX IF NOT EXISTS idx_role_status ON sys_role(status);

-- 用户-角色关联表
CREATE TABLE IF NOT EXISTS sys_user_role (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_user_role UNIQUE (user_id, role_id)
);

CREATE INDEX IF NOT EXISTS idx_ur_user ON sys_user_role(user_id);
CREATE INDEX IF NOT EXISTS idx_ur_role ON sys_user_role(role_id);

-- 菜单表
CREATE TABLE IF NOT EXISTS sys_menu (
    id BIGINT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    parent_id BIGINT NOT NULL DEFAULT 0,
    path VARCHAR(200),
    component VARCHAR(200),
    permission VARCHAR(100),
    icon VARCHAR(100),
    sort_order INT DEFAULT 0,
    menu_type VARCHAR(20),
    status SMALLINT NOT NULL DEFAULT 1,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_menu_parent ON sys_menu(parent_id);

-- 角色-菜单关联表
CREATE TABLE IF NOT EXISTS sys_role_menu (
    id BIGINT PRIMARY KEY,
    role_id BIGINT NOT NULL,
    menu_id BIGINT NOT NULL,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_role_menu UNIQUE (role_id, menu_id)
);

CREATE INDEX IF NOT EXISTS idx_rm_role ON sys_role_menu(role_id);
CREATE INDEX IF NOT EXISTS idx_rm_menu ON sys_role_menu(menu_id);

-- ========================================
-- 组织架构表
-- ========================================

-- 部门表
CREATE TABLE IF NOT EXISTS sys_department
(
    id          BIGINT PRIMARY KEY,
    dept_code   VARCHAR(50)  NOT NULL UNIQUE,
    dept_name   VARCHAR(100) NOT NULL,
    parent_id   BIGINT       NOT NULL DEFAULT 0,
    dept_type   VARCHAR(20),
    leader_id   BIGINT,
    phone       VARCHAR(20),
    email       VARCHAR(100),
    address     VARCHAR(200),
    sort        INT          NOT NULL DEFAULT 0,
    status      SMALLINT     NOT NULL DEFAULT 1,
    create_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted     SMALLINT     NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_dept_parent ON sys_department (parent_id);
CREATE INDEX IF NOT EXISTS idx_dept_code ON sys_department (dept_code);

-- ========================================
-- 岗位管理表（P1-2）
-- ========================================

-- 岗位表
CREATE TABLE IF NOT EXISTS sys_position (
    id BIGINT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(500),
    department_id BIGINT,
    sort_order INT DEFAULT 0,
    status SMALLINT DEFAULT 1,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT DEFAULT 0
);

-- 岗位-角色关联表（多对多）
CREATE TABLE IF NOT EXISTS sys_position_role (
    id BIGINT PRIMARY KEY,
    position_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_position_role UNIQUE (position_id, role_id)
);

-- 岗位-用户关联表（多对多）
CREATE TABLE IF NOT EXISTS sys_position_user (
    id BIGINT PRIMARY KEY,
    position_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_position_user UNIQUE (position_id, user_id)
);

-- 岗位表索引
CREATE INDEX IF NOT EXISTS idx_position_code ON sys_position(code);
CREATE INDEX IF NOT EXISTS idx_position_dept ON sys_position(department_id);
CREATE INDEX IF NOT EXISTS idx_position_status ON sys_position(status);

-- 岗位-角色关联表索引
CREATE INDEX IF NOT EXISTS idx_pr_position ON sys_position_role(position_id);
CREATE INDEX IF NOT EXISTS idx_pr_role ON sys_position_role(role_id);

-- 岗位-用户关联表索引
CREATE INDEX IF NOT EXISTS idx_pu_position ON sys_position_user(position_id);
CREATE INDEX IF NOT EXISTS idx_pu_user ON sys_position_user(user_id);

-- ========================================
-- 初始化测试数据
-- ========================================

-- 权限委派表（TDD开发）
CREATE TABLE IF NOT EXISTS sys_permission_delegation (
    id BIGINT PRIMARY KEY,
    delegator_id BIGINT NOT NULL,
    delegatee_id BIGINT NOT NULL,
    delegation_type VARCHAR(20) NOT NULL,
    role_ids TEXT,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    reason VARCHAR(500),
    revoke_time TIMESTAMP,
    revoke_reason VARCHAR(500),
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_delegation_delegator ON sys_permission_delegation(delegator_id);
CREATE INDEX IF NOT EXISTS idx_delegation_delegatee ON sys_permission_delegation(delegatee_id);
CREATE INDEX IF NOT EXISTS idx_delegation_status ON sys_permission_delegation(status);
CREATE INDEX IF NOT EXISTS idx_delegation_time_range ON sys_permission_delegation(start_time, end_time);

-- ========================================
-- 测试数据初始化
-- ========================================

-- 清理可能存在的测试数据
DELETE FROM sys_user_role WHERE id IN (3001, 3002);
DELETE FROM sys_user WHERE id IN (1001, 1002, 1003);
DELETE FROM sys_role WHERE id IN (2001, 2002);
DELETE FROM sys_department WHERE id = 1000;

-- 插入测试用户
INSERT INTO sys_user (id, username, password, real_name, email, phone, status, create_time, update_time, deleted) VALUES (1001, 'delegator', '$2a$10$abcdefghijklmnopqrstuv', '委派人', 'delegator@test.com', '13800001001', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);
INSERT INTO sys_user (id, username, password, real_name, email, phone, status, create_time, update_time, deleted) VALUES (1002, 'delegatee', '$2a$10$abcdefghijklmnopqrstuv', '受委派人', 'delegatee@test.com', '13800001002', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);
INSERT INTO sys_user (id, username, password, real_name, email, phone, status, create_time, update_time, deleted) VALUES (1003, 'user3', '$2a$10$abcdefghijklmnopqrstuv', '用户3', 'user3@test.com', '13800001003', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

-- 插入测试角色
INSERT INTO sys_role (id, role_name, role_key, status, remark, create_time, update_time, deleted) VALUES (2001, '辅导员', 'ROLE_COUNSELOR', 1, '负责学生思想政治教育', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);
INSERT INTO sys_role (id, role_name, role_key, status, remark, create_time, update_time, deleted) VALUES (2002, '班主任', 'ROLE_HEAD_TEACHER', 1, '负责班级日常管理', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

-- 插入用户-角色关联（委派人拥有辅导员和班主任角色）
INSERT INTO sys_user_role (id, user_id, role_id, create_time) VALUES (3001, 1001, 2001, CURRENT_TIMESTAMP);
INSERT INTO sys_user_role (id, user_id, role_id, create_time) VALUES (3002, 1001, 2002, CURRENT_TIMESTAMP);

-- 插入测试部门数据（用于岗位测试）
INSERT INTO sys_department (id, dept_code, dept_name, parent_id, dept_type, sort, status, create_time, update_time, deleted)
VALUES (1000, 'TEST_DEPT_001', '测试部门', 0, 'COLLEGE', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);
