-- ==========================================
-- AI配置表创建脚本
-- 用于存储各AI服务商的敏感配置信息
-- ==========================================

-- 创建AI配置表
CREATE TABLE ai_config (
    id BIGSERIAL PRIMARY KEY,
    provider_code VARCHAR(50) NOT NULL UNIQUE COMMENT '服务商编码，如openai、anthropic、google等',

    -- API密钥（加密存储）
    api_key_encrypted TEXT COMMENT '加密后的API密钥',

    -- 其他配置信息（JSON格式）
    config_json TEXT COMMENT '其他配置信息，JSON格式存储',

    -- 状态和权限
    status SMALLINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',

    -- 敏感信息标识
    is_sensitive BOOLEAN DEFAULT TRUE COMMENT '是否为敏感信息',

    -- 审计字段
    created_by BIGINT COMMENT '创建者ID',
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_by BIGINT COMMENT '更新者ID',
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',

    -- 软删除
    deleted BOOLEAN DEFAULT FALSE COMMENT '是否已删除'
);

-- 创建索引
CREATE INDEX idx_ai_config_provider_code ON ai_config(provider_code);
CREATE INDEX idx_ai_config_status ON ai_config(status);
CREATE INDEX idx_ai_config_deleted ON ai_config(deleted);
CREATE INDEX idx_ai_config_created_time ON ai_config(created_time);

-- 添加注释
COMMENT ON TABLE ai_config IS 'AI服务商配置表，存储API密钥等敏感信息';
COMMENT ON COLUMN ai_config.id IS '主键ID';
COMMENT ON COLUMN ai_config.provider_code IS '服务商编码，唯一标识一个AI服务商';
COMMENT ON COLUMN ai_config.api_key_encrypted IS '加密后的API密钥，使用AES加密';
COMMENT ON COLUMN ai_config.config_json IS '其他配置信息，JSON格式存储';
COMMENT ON COLUMN ai_config.status IS '配置状态：1-启用，0-禁用';
COMMENT ON COLUMN ai_config.is_sensitive IS '是否为敏感信息，默认为TRUE';
COMMENT ON COLUMN ai_config.created_by IS '创建者用户ID';
COMMENT ON COLUMN ai_config.created_time IS '创建时间';
COMMENT ON COLUMN ai_config.updated_by IS '更新者用户ID';
COMMENT ON COLUMN ai_config.updated_time IS '更新时间';
COMMENT ON COLUMN ai_config.deleted IS '软删除标记';

-- 插入默认配置记录（API密钥需要后续通过接口设置）
INSERT INTO ai_config (provider_code, config_json, status, is_sensitive) VALUES
('openai', '{"organization": "", "project": ""}', 1, TRUE),
('anthropic', '{"version": "2023-06-01"}', 1, TRUE),
('google', '{"project_id": ""}', 1, TRUE),
('zhipuai', '{"endpoint": "https://open.bigmodel.cn/api/paas/v4/"}', 1, TRUE),
('deepseek', '{"endpoint": "https://api.deepseek.com/v1/"}', 1, TRUE),
('zai', '{"endpoint": "https://api.z.ai/v1/"}', 1, TRUE);

-- 创建触发器，自动更新updated_time
CREATE OR REPLACE FUNCTION update_ai_config_updated_time()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_time = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_ai_config_updated_time
    BEFORE UPDATE ON ai_config
    FOR EACH ROW
    EXECUTE FUNCTION update_ai_config_updated_time();