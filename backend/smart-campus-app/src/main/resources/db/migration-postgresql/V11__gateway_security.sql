-- ===========================================
-- V11: 网关安全内联改造（API Key/权限/限流策略）
-- 作者: BaSui
-- 日期: 2025-10-25
-- 说明:
--  1) 新增限流策略表 gateway_rate_limit_policy（按路由/角色/租户/API Key）
--  2) 新增权限表 gateway_api_permission（可替代 gateway_api_key.permissions JSON）
--  3) 迁移示例 API Key（demo-key），用于开发环境验证（生产请删除）
-- ===========================================

-- 1) 限流策略表（可扩展多算法；当前用于动态策略下发）
CREATE TABLE IF NOT EXISTS gateway_rate_limit_policy (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT DEFAULT 0,

    scope VARCHAR(32) NOT NULL,               -- GLOBAL/ROUTE/ROLE/TENANT/API_KEY
    scope_key VARCHAR(255),                   -- 具体标识：如 /api/user/**、ROLE_ADMIN、tenantId、apiKey
    algorithm VARCHAR(32) NOT NULL,           -- FIXED_WINDOW/TOKEN_BUCKET

    -- 固定窗口
    window_seconds INT DEFAULT 1,
    limit_per_window INT DEFAULT 50,

    -- 令牌桶
    bucket_capacity INT DEFAULT 0,
    bucket_refill_tokens INT DEFAULT 0,
    bucket_refill_seconds INT DEFAULT 0,

    enabled BOOLEAN DEFAULT TRUE,
    remark VARCHAR(255)
);

CREATE INDEX IF NOT EXISTS idx_rate_limit_scope ON gateway_rate_limit_policy(scope, scope_key);

COMMENT ON TABLE gateway_rate_limit_policy IS '网关限流策略表';

-- 2) API 权限表（可替代 key 表中的 JSON 权限）
CREATE TABLE IF NOT EXISTS gateway_api_permission (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT DEFAULT 0,

    app_id VARCHAR(255) NOT NULL,             -- 与 gateway_api_key.app_id 对齐
    permission VARCHAR(255) NOT NULL          -- 如 user:read、course:update
);

CREATE INDEX IF NOT EXISTS idx_api_perm_app ON gateway_api_permission(app_id);

COMMENT ON TABLE gateway_api_permission IS '开放平台应用权限明细表';

-- 3) 开发环境示例 API Key（若不存在则插入）
INSERT INTO gateway_api_key (
    id, create_time, update_time, deleted,
    app_id, api_key, api_secret, app_name, status, permissions, rate_limit, expired_at, created_by, created_at, updated_at
) SELECT 
    1000000000001, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0,
    'demo-app', 'demo-key', 'demo-secret', 'Demo App', 'ACTIVE', '["*:*"]', 300, NULL, 'system', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (
    SELECT 1 FROM gateway_api_key WHERE api_key = 'demo-key'
);
