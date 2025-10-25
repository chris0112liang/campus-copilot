-- ==========================================
-- V02  System
-- 作者: BaSui (自动生成)
-- 日期: 2025-10-24
-- 说明: 共18张表
-- ==========================================

-- 岗位实体类 (Position)
CREATE TABLE IF NOT EXISTS position (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    name VARCHAR(255),
    code VARCHAR(255),
    description VARCHAR(255),
    department_id BIGINT,
    department TEXT,
    sort_order INT,
    status INT
);

COMMENT ON TABLE position IS '岗位实体类';
COMMENT ON COLUMN position.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN position.create_time IS '创建时间';
COMMENT ON COLUMN position.update_time IS '更新时间';
COMMENT ON COLUMN position.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN position.name IS '岗位名称';
COMMENT ON COLUMN position.code IS '岗位编码（唯一） 例如：COUNSELOR、HEAD_TEACHER';
COMMENT ON COLUMN position.description IS '岗位职责描述';
COMMENT ON COLUMN position.department_id IS '所属部门ID';
COMMENT ON COLUMN position.department IS '关联部门对象';
COMMENT ON COLUMN position.sort_order IS '排序';
COMMENT ON COLUMN position.status IS '状态（0-禁用，1-启用）';

CREATE INDEX IF NOT EXISTS idx_position_status ON position(status);

-- 系统配置实体 (SystemConfig)
CREATE TABLE IF NOT EXISTS sys_config (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    config_id BIGINT,
    config_key VARCHAR(255),
    config_value VARCHAR(255),
    config_desc VARCHAR(255),
    environment VARCHAR(255),
    is_encrypted BOOLEAN,
    is_hot_reload BOOLEAN,
    config_type VARCHAR(255),
    version INT,
    status TEXT,
    created_by BIGINT,
    updated_by BIGINT
);

COMMENT ON TABLE sys_config IS '系统配置实体';
COMMENT ON COLUMN sys_config.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN sys_config.create_time IS '创建时间';
COMMENT ON COLUMN sys_config.update_time IS '更新时间';
COMMENT ON COLUMN sys_config.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN sys_config.config_id IS '配置ID';
COMMENT ON COLUMN sys_config.config_key IS '配置键（如：db.connection.timeout）';
COMMENT ON COLUMN sys_config.config_value IS '配置值（可能加密）';
COMMENT ON COLUMN sys_config.config_desc IS '配置描述';
COMMENT ON COLUMN sys_config.environment IS '环境：dev-开发、test-测试、prod-生产';
COMMENT ON COLUMN sys_config.is_encrypted IS '是否加密存储（敏感信息）';
COMMENT ON COLUMN sys_config.is_hot_reload IS '是否支持热更新（false需重启）';
COMMENT ON COLUMN sys_config.config_type IS '配置类型：string/int/boolean/json';
COMMENT ON COLUMN sys_config.version IS '当前版本号';
COMMENT ON COLUMN sys_config.status IS '状态：1-启用、0-禁用';
COMMENT ON COLUMN sys_config.created_by IS '创建者ID';
COMMENT ON COLUMN sys_config.updated_by IS '更新者ID';

CREATE INDEX IF NOT EXISTS idx_sys_config_config_type ON sys_config(config_type);
CREATE INDEX IF NOT EXISTS idx_sys_config_status ON sys_config(status);

-- 配置审计实体 (SystemConfigAudit)
CREATE TABLE IF NOT EXISTS sys_config_audit (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    audit_id BIGINT,
    config_id BIGINT,
    operation_type VARCHAR(255),
    old_value VARCHAR(255),
    new_value VARCHAR(255),
    change_summary VARCHAR(255),
    operator_id BIGINT,
    operator_name VARCHAR(255),
    ip_address VARCHAR(255),
    user_agent VARCHAR(255),
    operate_time TIMESTAMP
);

COMMENT ON TABLE sys_config_audit IS '配置审计实体';
COMMENT ON COLUMN sys_config_audit.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN sys_config_audit.create_time IS '创建时间';
COMMENT ON COLUMN sys_config_audit.update_time IS '更新时间';
COMMENT ON COLUMN sys_config_audit.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN sys_config_audit.audit_id IS '审计ID';
COMMENT ON COLUMN sys_config_audit.config_id IS '关联配置ID';
COMMENT ON COLUMN sys_config_audit.operation_type IS '操作类型：CREATE/UPDATE/DELETE/ROLLBACK';
COMMENT ON COLUMN sys_config_audit.old_value IS '旧值';
COMMENT ON COLUMN sys_config_audit.new_value IS '新值';
COMMENT ON COLUMN sys_config_audit.change_summary IS '变更摘要';
COMMENT ON COLUMN sys_config_audit.operator_id IS '操作人ID';
COMMENT ON COLUMN sys_config_audit.operator_name IS '操作人姓名';
COMMENT ON COLUMN sys_config_audit.ip_address IS '操作IP地址';
COMMENT ON COLUMN sys_config_audit.user_agent IS '用户代理（浏览器信息）';
COMMENT ON COLUMN sys_config_audit.operate_time IS '操作时间';

CREATE INDEX IF NOT EXISTS idx_sys_config_audit_operation_type ON sys_config_audit(operation_type);

-- 配置版本实体 (SystemConfigVersion)
CREATE TABLE IF NOT EXISTS sys_config_version (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    version_id BIGINT,
    config_id BIGINT,
    version_number INT,
    config_value VARCHAR(255),
    change_reason VARCHAR(255),
    created_by BIGINT
);

COMMENT ON TABLE sys_config_version IS '配置版本实体';
COMMENT ON COLUMN sys_config_version.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN sys_config_version.create_time IS '创建时间';
COMMENT ON COLUMN sys_config_version.update_time IS '更新时间';
COMMENT ON COLUMN sys_config_version.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN sys_config_version.version_id IS '版本ID';
COMMENT ON COLUMN sys_config_version.config_id IS '关联配置ID';
COMMENT ON COLUMN sys_config_version.version_number IS '版本号';
COMMENT ON COLUMN sys_config_version.config_value IS '历史配置值';
COMMENT ON COLUMN sys_config_version.change_reason IS '变更原因';
COMMENT ON COLUMN sys_config_version.created_by IS '创建者ID';

-- 部门实体类 (Department)
CREATE TABLE IF NOT EXISTS sys_department (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    code VARCHAR(255),
    name VARCHAR(255),
    parent_id BIGINT,
    type VARCHAR(255),
    leader_id BIGINT,
    phone VARCHAR(255),
    email VARCHAR(255),
    address VARCHAR(255),
    sort_order INT,
    status INT
);

COMMENT ON TABLE sys_department IS '部门实体类';
COMMENT ON COLUMN sys_department.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN sys_department.create_time IS '创建时间';
COMMENT ON COLUMN sys_department.update_time IS '更新时间';
COMMENT ON COLUMN sys_department.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN sys_department.code IS '部门编码';
COMMENT ON COLUMN sys_department.name IS '部门名称';
COMMENT ON COLUMN sys_department.parent_id IS '父部门ID（0表示根节点）';
COMMENT ON COLUMN sys_department.type IS '部门类型（COLLEGE-学院，DEPARTMENT-系，MAJOR-专业，CLASS-班级，ADMIN_DEPT-行政科室）';
COMMENT ON COLUMN sys_department.leader_id IS '部门负责人ID';
COMMENT ON COLUMN sys_department.phone IS '联系电话';
COMMENT ON COLUMN sys_department.email IS '邮箱';
COMMENT ON COLUMN sys_department.address IS '部门地址';
COMMENT ON COLUMN sys_department.sort_order IS '排序字段';
COMMENT ON COLUMN sys_department.status IS '状态（0-禁用，1-启用）';

CREATE INDEX IF NOT EXISTS idx_sys_department_type ON sys_department(type);
CREATE INDEX IF NOT EXISTS idx_sys_department_status ON sys_department(status);

-- 数据字典分类实体 (Dict)
CREATE TABLE IF NOT EXISTS sys_dict (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    dict_id BIGINT,
    dict_code VARCHAR(255),
    dict_name VARCHAR(255),
    remark VARCHAR(255),
    sort INT,
    status TEXT,
    created_by BIGINT,
    updated_by BIGINT
);

COMMENT ON TABLE sys_dict IS '数据字典分类实体';
COMMENT ON COLUMN sys_dict.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN sys_dict.create_time IS '创建时间';
COMMENT ON COLUMN sys_dict.update_time IS '更新时间';
COMMENT ON COLUMN sys_dict.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN sys_dict.dict_id IS '字典ID';
COMMENT ON COLUMN sys_dict.dict_code IS '字典编码（唯一）';
COMMENT ON COLUMN sys_dict.dict_name IS '字典名称';
COMMENT ON COLUMN sys_dict.remark IS '备注说明';
COMMENT ON COLUMN sys_dict.sort IS '排序';
COMMENT ON COLUMN sys_dict.status IS '状态：1-启用、0-禁用';
COMMENT ON COLUMN sys_dict.created_by IS '创建者ID';
COMMENT ON COLUMN sys_dict.updated_by IS '更新者ID';

CREATE INDEX IF NOT EXISTS idx_sys_dict_status ON sys_dict(status);

-- 数据字典项实体 (DictItem)
CREATE TABLE IF NOT EXISTS sys_dict_item (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    item_id BIGINT,
    dict_id BIGINT,
    item_value VARCHAR(255),
    item_label VARCHAR(255),
    item_label_en VARCHAR(255),
    sort INT,
    status TEXT,
    css_class VARCHAR(255),
    remark VARCHAR(255),
    created_by BIGINT,
    updated_by BIGINT
);

COMMENT ON TABLE sys_dict_item IS '数据字典项实体';
COMMENT ON COLUMN sys_dict_item.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN sys_dict_item.create_time IS '创建时间';
COMMENT ON COLUMN sys_dict_item.update_time IS '更新时间';
COMMENT ON COLUMN sys_dict_item.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN sys_dict_item.item_id IS '字典项ID';
COMMENT ON COLUMN sys_dict_item.dict_id IS '所属字典ID';
COMMENT ON COLUMN sys_dict_item.item_value IS '字典项值';
COMMENT ON COLUMN sys_dict_item.item_label IS '字典项标签';
COMMENT ON COLUMN sys_dict_item.item_label_en IS '英文标签（可选）';
COMMENT ON COLUMN sys_dict_item.sort IS '排序';
COMMENT ON COLUMN sys_dict_item.status IS '状态：1-启用、0-禁用';
COMMENT ON COLUMN sys_dict_item.css_class IS 'CSS样式类（前端使用）';
COMMENT ON COLUMN sys_dict_item.remark IS '备注';
COMMENT ON COLUMN sys_dict_item.created_by IS '创建者ID';
COMMENT ON COLUMN sys_dict_item.updated_by IS '更新者ID';

CREATE INDEX IF NOT EXISTS idx_sys_dict_item_status ON sys_dict_item(status);

-- 菜单实体类 (Menu)
CREATE TABLE IF NOT EXISTS sys_menu (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    menu_name VARCHAR(255),
    parent_id BIGINT,
    path VARCHAR(255),
    component VARCHAR(255),
    icon VARCHAR(255),
    type INT,
    perms VARCHAR(255),
    order_num INT,
    status INT,
    remark VARCHAR(255)
);

COMMENT ON TABLE sys_menu IS '菜单实体类';
COMMENT ON COLUMN sys_menu.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN sys_menu.create_time IS '创建时间';
COMMENT ON COLUMN sys_menu.update_time IS '更新时间';
COMMENT ON COLUMN sys_menu.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN sys_menu.menu_name IS '菜单名称';
COMMENT ON COLUMN sys_menu.parent_id IS '父菜单ID（0表示顶级菜单）';
COMMENT ON COLUMN sys_menu.path IS '路由路径';
COMMENT ON COLUMN sys_menu.component IS '组件路径';
COMMENT ON COLUMN sys_menu.icon IS '菜单图标';
COMMENT ON COLUMN sys_menu.type IS '菜单类型（1-目录，2-菜单，3-按钮）';
COMMENT ON COLUMN sys_menu.perms IS '权限标识（如"system:user:query"）';
COMMENT ON COLUMN sys_menu.order_num IS '显示顺序';
COMMENT ON COLUMN sys_menu.status IS '菜单状态（0-禁用，1-启用）';
COMMENT ON COLUMN sys_menu.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_sys_menu_type ON sys_menu(type);
CREATE INDEX IF NOT EXISTS idx_sys_menu_status ON sys_menu(status);

-- 权限委派实体 (PermissionDelegation)
CREATE TABLE IF NOT EXISTS sys_permission_delegation (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    delegator_id BIGINT,
    delegatee_id BIGINT,
    delegation_type VARCHAR(255),
    role_ids VARCHAR(255),
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    status VARCHAR(255),
    reason VARCHAR(255),
    revoke_time TIMESTAMP,
    revoke_reason VARCHAR(255)
);

COMMENT ON TABLE sys_permission_delegation IS '权限委派实体';
COMMENT ON COLUMN sys_permission_delegation.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN sys_permission_delegation.create_time IS '创建时间';
COMMENT ON COLUMN sys_permission_delegation.update_time IS '更新时间';
COMMENT ON COLUMN sys_permission_delegation.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN sys_permission_delegation.delegator_id IS '委派人ID（将权限委派给别人的用户）';
COMMENT ON COLUMN sys_permission_delegation.delegatee_id IS '受委派人ID（接受权限委派的用户）';
COMMENT ON COLUMN sys_permission_delegation.delegation_type IS '委派类型：ALL-全权委派, PARTIAL-部分权限委派';
COMMENT ON COLUMN sys_permission_delegation.role_ids IS '委派的角色ID列表（JSON格式） 仅在delegationType=PARTIAL时有值';
COMMENT ON COLUMN sys_permission_delegation.start_time IS '委派开始时间';
COMMENT ON COLUMN sys_permission_delegation.end_time IS '委派结束时间';
COMMENT ON COLUMN sys_permission_delegation.status IS '委派状态：PENDING-待生效, ACTIVE-生效中, EXPIRED-已过期, REVOKED-已撤销';
COMMENT ON COLUMN sys_permission_delegation.reason IS '委派原因（如：请假、外出、休假等）';
COMMENT ON COLUMN sys_permission_delegation.revoke_time IS '撤销时间';
COMMENT ON COLUMN sys_permission_delegation.revoke_reason IS '撤销原因';

CREATE INDEX IF NOT EXISTS idx_sys_permission_delegation_delegation_type ON sys_permission_delegation(delegation_type);
CREATE INDEX IF NOT EXISTS idx_sys_permission_delegation_status ON sys_permission_delegation(status);

-- 岗位-角色关联实体类 (PositionRole)
CREATE TABLE IF NOT EXISTS sys_position_role (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    position_id BIGINT,
    role_id BIGINT
);

COMMENT ON TABLE sys_position_role IS '岗位-角色关联实体类';
COMMENT ON COLUMN sys_position_role.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN sys_position_role.create_time IS '创建时间';
COMMENT ON COLUMN sys_position_role.update_time IS '更新时间';
COMMENT ON COLUMN sys_position_role.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN sys_position_role.position_id IS '岗位ID';
COMMENT ON COLUMN sys_position_role.role_id IS '角色ID';

-- 岗位-用户关联实体类 (PositionUser)
CREATE TABLE IF NOT EXISTS sys_position_user (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    position_id BIGINT,
    user_id BIGINT
);

COMMENT ON TABLE sys_position_user IS '岗位-用户关联实体类';
COMMENT ON COLUMN sys_position_user.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN sys_position_user.create_time IS '创建时间';
COMMENT ON COLUMN sys_position_user.update_time IS '更新时间';
COMMENT ON COLUMN sys_position_user.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN sys_position_user.position_id IS '岗位ID';
COMMENT ON COLUMN sys_position_user.user_id IS '用户ID';

CREATE INDEX IF NOT EXISTS idx_sys_position_user_user_id ON sys_position_user(user_id);

-- 角色实体类 (Role)
CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    role_name VARCHAR(255),
    role_key VARCHAR(255),
    status INT,
    remark VARCHAR(255)
);

COMMENT ON TABLE sys_role IS '角色实体类';
COMMENT ON COLUMN sys_role.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN sys_role.create_time IS '创建时间';
COMMENT ON COLUMN sys_role.update_time IS '更新时间';
COMMENT ON COLUMN sys_role.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN sys_role.role_name IS '角色名称';
COMMENT ON COLUMN sys_role.role_key IS '角色标识（唯一） 例如：ADMIN、TEACHER、STUDENT';
COMMENT ON COLUMN sys_role.status IS '状态（0-禁用，1-启用）';
COMMENT ON COLUMN sys_role.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_sys_role_status ON sys_role(status);

-- 角色菜单关联实体类 (RoleMenu)
CREATE TABLE IF NOT EXISTS sys_role_menu (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    role_id BIGINT,
    menu_id BIGINT
);

COMMENT ON TABLE sys_role_menu IS '角色菜单关联实体类';
COMMENT ON COLUMN sys_role_menu.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN sys_role_menu.create_time IS '创建时间';
COMMENT ON COLUMN sys_role_menu.update_time IS '更新时间';
COMMENT ON COLUMN sys_role_menu.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN sys_role_menu.role_id IS '角色ID';
COMMENT ON COLUMN sys_role_menu.menu_id IS '菜单ID';

-- 用户实体类 (User)
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    username VARCHAR(255),
    password VARCHAR(255),
    real_name VARCHAR(255),
    email VARCHAR(255),
    phone VARCHAR(255),
    gender INT,
    avatar VARCHAR(255),
    class_name VARCHAR(255),
    student_no VARCHAR(255),
    department_id BIGINT,
    status INT,
    remark VARCHAR(255),
    login_fail_count INT,
    lock_time TIMESTAMP,
    last_login_time TIMESTAMP,
    last_login_ip VARCHAR(255)
);

COMMENT ON TABLE sys_user IS '用户实体类';
COMMENT ON COLUMN sys_user.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN sys_user.create_time IS '创建时间';
COMMENT ON COLUMN sys_user.update_time IS '更新时间';
COMMENT ON COLUMN sys_user.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN sys_user.username IS '用户名（唯一）';
COMMENT ON COLUMN sys_user.password IS '密码（BCrypt 加密）';
COMMENT ON COLUMN sys_user.real_name IS '真实姓名';
COMMENT ON COLUMN sys_user.email IS '邮箱';
COMMENT ON COLUMN sys_user.phone IS '手机号';
COMMENT ON COLUMN sys_user.gender IS '性别（0-未知，1-男，2-女）';
COMMENT ON COLUMN sys_user.avatar IS '头像URL';
COMMENT ON COLUMN sys_user.class_name IS '班级名称（学生用户）';
COMMENT ON COLUMN sys_user.student_no IS '学号';
COMMENT ON COLUMN sys_user.department_id IS '所属部门ID（关联sys_department表）';
COMMENT ON COLUMN sys_user.status IS '状态（0-禁用，1-启用）';
COMMENT ON COLUMN sys_user.remark IS '备注';
COMMENT ON COLUMN sys_user.login_fail_count IS '登录失败次数（连续失败）';
COMMENT ON COLUMN sys_user.lock_time IS '账户锁定时间';
COMMENT ON COLUMN sys_user.last_login_time IS '最后登录时间';
COMMENT ON COLUMN sys_user.last_login_ip IS '最后登录IP';

CREATE INDEX IF NOT EXISTS idx_sys_user_status ON sys_user(status);

-- 用户组实体类 (UserGroup)
CREATE TABLE IF NOT EXISTS sys_user_group (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    group_name VARCHAR(255),
    group_code VARCHAR(255),
    description VARCHAR(255),
    group_type VARCHAR(255),
    department_id BIGINT,
    sort_order INT,
    status INT,
    remark VARCHAR(255)
);

COMMENT ON TABLE sys_user_group IS '用户组实体类';
COMMENT ON COLUMN sys_user_group.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN sys_user_group.create_time IS '创建时间';
COMMENT ON COLUMN sys_user_group.update_time IS '更新时间';
COMMENT ON COLUMN sys_user_group.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN sys_user_group.group_name IS '用户组名称 例如：2024级新生、计算机学院教师、辅导员团队';
COMMENT ON COLUMN sys_user_group.group_code IS '用户组编码（唯一） 例如：FRESHMEN_2024、CS_TEACHER、COUNSELOR_TEAM';
COMMENT ON COLUMN sys_user_group.description IS '用户组描述';
COMMENT ON COLUMN sys_user_group.group_type IS '用户组类型（可选字段） STUDENT_GROUP - 学生组 TEACHER_GROUP - 教师组 STAFF_GROUP - 职工组 CUSTOM_GROUP - 自定义组';
COMMENT ON COLUMN sys_user_group.department_id IS '所属部门ID（可选，用于限定范围）';
COMMENT ON COLUMN sys_user_group.sort_order IS '排序字段';
COMMENT ON COLUMN sys_user_group.status IS '状态（0-禁用，1-启用）';
COMMENT ON COLUMN sys_user_group.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_sys_user_group_group_type ON sys_user_group(group_type);
CREATE INDEX IF NOT EXISTS idx_sys_user_group_status ON sys_user_group(status);

-- 用户组-角色关联实体类 (UserGroupRole)
CREATE TABLE IF NOT EXISTS sys_user_group_role (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    user_group_id BIGINT,
    role_id BIGINT,
    assign_time TIMESTAMP,
    create_by VARCHAR(255)
);

COMMENT ON TABLE sys_user_group_role IS '用户组-角色关联实体类';
COMMENT ON COLUMN sys_user_group_role.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN sys_user_group_role.create_time IS '创建时间';
COMMENT ON COLUMN sys_user_group_role.update_time IS '更新时间';
COMMENT ON COLUMN sys_user_group_role.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN sys_user_group_role.user_group_id IS '用户组ID';
COMMENT ON COLUMN sys_user_group_role.role_id IS '角色ID';
COMMENT ON COLUMN sys_user_group_role.assign_time IS '分配时间';
COMMENT ON COLUMN sys_user_group_role.create_by IS '创建者';

-- 用户组-用户关联实体类 (UserGroupUser)
CREATE TABLE IF NOT EXISTS sys_user_group_user (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    user_group_id BIGINT,
    user_id BIGINT,
    join_time TIMESTAMP,
    create_by VARCHAR(255)
);

COMMENT ON TABLE sys_user_group_user IS '用户组-用户关联实体类';
COMMENT ON COLUMN sys_user_group_user.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN sys_user_group_user.create_time IS '创建时间';
COMMENT ON COLUMN sys_user_group_user.update_time IS '更新时间';
COMMENT ON COLUMN sys_user_group_user.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN sys_user_group_user.user_group_id IS '用户组ID';
COMMENT ON COLUMN sys_user_group_user.user_id IS '用户ID';
COMMENT ON COLUMN sys_user_group_user.join_time IS '加入时间';
COMMENT ON COLUMN sys_user_group_user.create_by IS '创建者';

CREATE INDEX IF NOT EXISTS idx_sys_user_group_user_user_id ON sys_user_group_user(user_id);

-- 用户角色关联实体类 (UserRole)
CREATE TABLE IF NOT EXISTS sys_user_role (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    user_id BIGINT,
    role_id BIGINT
);

COMMENT ON TABLE sys_user_role IS '用户角色关联实体类';
COMMENT ON COLUMN sys_user_role.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN sys_user_role.create_time IS '创建时间';
COMMENT ON COLUMN sys_user_role.update_time IS '更新时间';
COMMENT ON COLUMN sys_user_role.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN sys_user_role.user_id IS '用户ID';
COMMENT ON COLUMN sys_user_role.role_id IS '角色ID';

CREATE INDEX IF NOT EXISTS idx_sys_user_role_user_id ON sys_user_role(user_id);
