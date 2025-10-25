-- H2测试数据库初始化脚本

-- 系统用户表
CREATE TABLE IF NOT EXISTS sys_user
(
    id          BIGINT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(100) NOT NULL,
    real_name   VARCHAR(50),
    email       VARCHAR(100),
    phone       VARCHAR(20),
    user_type   VARCHAR(20)  NOT NULL DEFAULT 'STUDENT',
    status      SMALLINT     NOT NULL DEFAULT 1,
    create_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted     SMALLINT     NOT NULL DEFAULT 0
);

-- 学生档案表
CREATE TABLE IF NOT EXISTS student_profile
(
    id              BIGINT PRIMARY KEY,
    student_id      BIGINT       NOT NULL,
    student_no      VARCHAR(50)  NOT NULL,
    major_id        BIGINT,
    major_name      VARCHAR(100),
    grade           INTEGER,
    class_id        BIGINT,
    class_name      VARCHAR(100),
    enrollment_year INTEGER,
    status          INTEGER      NOT NULL DEFAULT 1,
    create_time     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted         SMALLINT     NOT NULL DEFAULT 0
);

-- 成绩表
CREATE TABLE IF NOT EXISTS edu_score
(
    id          BIGINT PRIMARY KEY,
    course_id   BIGINT         NOT NULL,
    student_id  BIGINT         NOT NULL,
    semester    VARCHAR(20)    NOT NULL,
    usual_score DECIMAL(5, 2),
    exam_score  DECIMAL(5, 2),
    total_score DECIMAL(5, 2),
    grade       VARCHAR(5),
    gpa         DECIMAL(3, 2),
    status      INTEGER        NOT NULL DEFAULT 0,
    create_time TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted     SMALLINT       NOT NULL DEFAULT 0
);

-- 学生学分表
CREATE TABLE IF NOT EXISTS student_credits
(
    id               BIGINT PRIMARY KEY,
    student_id       BIGINT         NOT NULL,
    total_credits    DECIMAL(5, 2)  NOT NULL DEFAULT 0,
    required_credits DECIMAL(5, 2)  NOT NULL DEFAULT 0,
    elective_credits DECIMAL(5, 2)  NOT NULL DEFAULT 0,
    create_time      TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time      TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted          SMALLINT       NOT NULL DEFAULT 0
);

-- 缴费记录表
CREATE TABLE IF NOT EXISTS payment_record
(
    id             BIGINT PRIMARY KEY,
    student_id     BIGINT         NOT NULL,
    fee_id         BIGINT         NOT NULL,
    amount         DECIMAL(10, 2) NOT NULL,
    payment_method VARCHAR(20),
    payment_time   TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    create_time    TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time    TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted        SMALLINT       NOT NULL DEFAULT 0
);

-- 预警规则表
CREATE TABLE IF NOT EXISTS data_warning_rule
(
    id            BIGINT PRIMARY KEY,
    rule_code     VARCHAR(50)    NOT NULL UNIQUE,
    rule_name     VARCHAR(100)   NOT NULL,
    warning_type  VARCHAR(20)    NOT NULL,
    warning_level INTEGER        NOT NULL DEFAULT 1,
    description   VARCHAR(500),
    threshold     DECIMAL(10, 4) NOT NULL DEFAULT 0,
    conditions    TEXT,
    weight        DECIMAL(5, 4)  NOT NULL DEFAULT 1.0,
    enabled       BOOLEAN        NOT NULL DEFAULT TRUE,
    priority      INTEGER        NOT NULL DEFAULT 0,
    scope         VARCHAR(20)    NOT NULL DEFAULT 'ALL',
    scope_id      BIGINT,
    create_time   TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted       SMALLINT       NOT NULL DEFAULT 0
);

-- 学生风险画像表
CREATE TABLE IF NOT EXISTS data_student_risk_profile
(
    id                      BIGINT PRIMARY KEY,
    student_id              BIGINT         NOT NULL,
    semester                VARCHAR(20)    NOT NULL,
    fail_risk_score         DECIMAL(5, 2)  NOT NULL DEFAULT 0,
    dropout_risk_score      DECIMAL(5, 2)  NOT NULL DEFAULT 0,
    employment_risk_score   DECIMAL(5, 2)  NOT NULL DEFAULT 0,
    risk_level              VARCHAR(20)    NOT NULL,
    current_gpa             DECIMAL(3, 2),
    total_failed_courses    INTEGER        NOT NULL DEFAULT 0,
    semester_failed_courses INTEGER        NOT NULL DEFAULT 0,
    average_attendance_rate DECIMAL(5, 2),
    average_completion_rate DECIMAL(5, 2),
    risk_factors            TEXT,
    recommendations         TEXT,
    assessment_time         TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    next_assessment_time    TIMESTAMP,
    create_time             TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time             TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted                 SMALLINT       NOT NULL DEFAULT 0
);

-- BI看板配置表
CREATE TABLE IF NOT EXISTS data_bi_dashboard
(
    id               BIGINT PRIMARY KEY,
    dashboard_code   VARCHAR(50)  NOT NULL UNIQUE,
    dashboard_name   VARCHAR(100) NOT NULL,
    dashboard_type   VARCHAR(20)  NOT NULL,
    description      VARCHAR(500),
    data_source      TEXT,
    chart_config     TEXT,
    refresh_interval INTEGER      NOT NULL DEFAULT 60,
    cache_enabled    BOOLEAN      NOT NULL DEFAULT TRUE,
    cache_duration   INTEGER      NOT NULL DEFAULT 30,
    is_public        BOOLEAN      NOT NULL DEFAULT FALSE,
    creator_id       BIGINT,
    sort_order       INTEGER      NOT NULL DEFAULT 0,
    enabled          BOOLEAN      NOT NULL DEFAULT TRUE,
    create_time      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted          SMALLINT     NOT NULL DEFAULT 0
);

-- 用户画像表
CREATE TABLE IF NOT EXISTS data_user_profile
(
    id                   BIGINT PRIMARY KEY,
    user_id              BIGINT        NOT NULL UNIQUE,
    user_type            VARCHAR(20)   NOT NULL,
    learning_ability     DECIMAL(5, 2) NOT NULL DEFAULT 0,
    self_discipline      DECIMAL(5, 2) NOT NULL DEFAULT 0,
    activity_score       DECIMAL(5, 2) NOT NULL DEFAULT 0,
    social_score         DECIMAL(5, 2) NOT NULL DEFAULT 0,
    interest_tags        TEXT,
    behavior_features    TEXT,
    learning_style       VARCHAR(20),
    consumption_habits   TEXT,
    recommended_courses  TEXT,
    similar_users        TEXT,
    profile_update_time  TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_source          VARCHAR(20)   NOT NULL DEFAULT 'CALCULATED',
    create_time          TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time          TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted              SMALLINT      NOT NULL DEFAULT 0
);
