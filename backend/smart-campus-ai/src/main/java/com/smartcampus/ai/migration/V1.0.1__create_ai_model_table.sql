-- ==========================================
-- AI模型表创建脚本
-- 用于存储各AI服务商的模型信息和缓存
-- ==========================================

-- 创建AI模型表
CREATE TABLE ai_model (
    id BIGSERIAL PRIMARY KEY,
    provider_code VARCHAR(50) NOT NULL COMMENT '服务商编码',

    -- 模型基本信息
    model_id VARCHAR(100) NOT NULL COMMENT '模型ID，如gpt-4, claude-3-sonnet等',
    model_name VARCHAR(200) NOT NULL COMMENT '模型显示名称',
    model_description TEXT COMMENT '模型描述',
    model_type VARCHAR(50) DEFAULT 'text' COMMENT '模型类型：text, vision, multimodal, embedding等',

    -- 能力信息
    capabilities TEXT COMMENT '支持的功能列表，JSON数组格式',
    context_length INTEGER DEFAULT 4096 COMMENT '上下文长度（token数）',
    max_output_tokens INTEGER DEFAULT 2048 COMMENT '最大输出token数',

    -- 价格信息
    input_price DECIMAL(10,4) COMMENT '输入价格（每1M tokens的美元价格）',
    output_price DECIMAL(10,4) COMMENT '输出价格（每1M tokens的美元价格）',

    -- 状态和元数据
    status VARCHAR(20) DEFAULT 'active' COMMENT '模型状态：active, deprecated, preview等',
    version VARCHAR(50) COMMENT '模型版本',
    size VARCHAR(50) COMMENT '模型大小（参数量）',
    training_data_cutoff VARCHAR(50) COMMENT '训练数据截止日期',

    -- 标签和分类
    tags TEXT COMMENT '模型标签，JSON数组格式',
    category VARCHAR(100) COMMENT '模型分类',
    is_recommended BOOLEAN DEFAULT FALSE COMMENT '是否推荐模型',
    sort_order INTEGER DEFAULT 999 COMMENT '排序权重',

    -- 统计信息
    total_requests BIGINT DEFAULT 0 COMMENT '总请求数',
    success_requests BIGINT DEFAULT 0 COMMENT '成功请求数',
    failed_requests BIGINT DEFAULT 0 COMMENT '失败请求数',
    total_tokens BIGINT DEFAULT 0 COMMENT '总token消耗',
    avg_response_time DECIMAL(10,2) DEFAULT 0.0 COMMENT '平均响应时间（毫秒）',

    -- 缓存信息
    last_sync_time TIMESTAMP COMMENT '最后同步时间',
    cache_expires_at TIMESTAMP COMMENT '缓存过期时间',
    is_cached BOOLEAN DEFAULT FALSE COMMENT '是否为缓存数据',

    -- 审计字段
    created_by BIGINT COMMENT '创建者ID',
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_by BIGINT COMMENT '更新者ID',
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',

    -- 软删除
    deleted BOOLEAN DEFAULT FALSE COMMENT '是否已删除',

    -- 唯一约束
    UNIQUE(provider_code, model_id)
);

-- 创建索引
CREATE INDEX idx_ai_model_provider_code ON ai_model(provider_code);
CREATE INDEX idx_ai_model_model_id ON ai_model(model_id);
CREATE INDEX idx_ai_model_status ON ai_model(status);
CREATE INDEX idx_ai_model_type ON ai_model(model_type);
CREATE INDEX idx_ai_model_recommended ON ai_model(is_recommended);
CREATE INDEX idx_ai_model_sort_order ON ai_model(sort_order);
CREATE INDEX idx_ai_model_last_sync_time ON ai_model(last_sync_time);
CREATE INDEX idx_ai_model_cache_expires_at ON ai_model(cache_expires_at);
CREATE INDEX idx_ai_model_deleted ON ai_model(deleted);
CREATE INDEX idx_ai_model_created_time ON ai_model(created_time);

-- 添加注释
COMMENT ON TABLE ai_model IS 'AI模型表，存储各AI服务商的模型信息和缓存';
COMMENT ON COLUMN ai_model.id IS '主键ID';
COMMENT ON COLUMN ai_model.provider_code IS '服务商编码';
COMMENT ON COLUMN ai_model.model_id IS '模型ID，如gpt-4, claude-3-sonnet等';
COMMENT ON COLUMN ai_model.model_name IS '模型显示名称';
COMMENT ON COLUMN ai_model.model_description IS '模型描述';
COMMENT ON COLUMN ai_model.model_type IS '模型类型：text, vision, multimodal, embedding等';
COMMENT ON COLUMN ai_model.capabilities IS '支持的功能列表，JSON数组格式，如["streaming","function_call","vision"]';
COMMENT ON COLUMN ai_model.context_length IS '上下文长度（token数）';
COMMENT ON COLUMN ai_model.max_output_tokens IS '最大输出token数';
COMMENT ON COLUMN ai_model.input_price IS '输入价格（每1M tokens的美元价格）';
COMMENT ON COLUMN ai_model.output_price IS '输出价格（每1M tokens的美元价格）';
COMMENT ON COLUMN ai_model.status IS '模型状态：active, deprecated, preview等';
COMMENT ON COLUMN ai_model.version IS '模型版本';
COMMENT ON COLUMN ai_model.size IS '模型大小（参数量），如175B, 70B等';
COMMENT ON COLUMN ai_model.training_data_cutoff IS '训练数据截止日期';
COMMENT ON COLUMN ai_model.tags IS '模型标签，JSON数组格式，如["latest","recommended"]';
COMMENT ON COLUMN ai_model.category IS '模型分类，如language_model, code_model等';
COMMENT ON COLUMN ai_model.is_recommended IS '是否推荐模型';
COMMENT ON COLUMN ai_model.sort_order IS '排序权重，数值越小越靠前';
COMMENT ON COLUMN ai_model.total_requests IS '总请求数';
COMMENT ON COLUMN ai_model.success_requests IS '成功请求数';
COMMENT ON COLUMN ai_model.failed_requests IS '失败请求数';
COMMENT ON COLUMN ai_model.total_tokens IS '总token消耗';
COMMENT ON COLUMN ai_model.avg_response_time IS '平均响应时间（毫秒）';
COMMENT ON COLUMN ai_model.last_sync_time IS '最后同步时间';
COMMENT ON COLUMN ai_model.cache_expires_at IS '缓存过期时间';
COMMENT ON COLUMN ai_model.is_cached IS '是否为缓存数据';
COMMENT ON COLUMN ai_model.created_by IS '创建者用户ID';
COMMENT ON COLUMN ai_model.created_time IS '创建时间';
COMMENT ON COLUMN ai_model.updated_by IS '更新者用户ID';
COMMENT ON COLUMN ai_model.updated_time IS '更新时间';
COMMENT ON COLUMN ai_model.deleted IS '软删除标记';

-- 创建触发器，自动更新updated_time
CREATE OR REPLACE FUNCTION update_ai_model_updated_time()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_time = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_ai_model_updated_time
    BEFORE UPDATE ON ai_model
    FOR EACH ROW
    EXECUTE FUNCTION update_ai_model_updated_time();

-- 插入一些示例模型数据（可选）
INSERT INTO ai_model (provider_code, model_id, model_name, model_description, model_type, capabilities, context_length, max_output_tokens, input_price, output_price, status, version, tags, is_recommended, sort_order, is_cached, last_sync_time) VALUES
-- OpenAI 2025年最新模型
('openai', 'gpt-5', 'GPT-5', 'OpenAI最新第五代模型，超长上下文1M tokens，性能全面超越GPT-4', 'multimodal', '["text","streaming","function_call","vision","multilingual","reasoning","agentic"]', 1000000, 8192, 15.0, 60.0, 'active', '5', '["latest","multimodal","recommended","ultra_performance"]', true, 1, true, CURRENT_TIMESTAMP),
('openai', 'gpt-5-turbo', 'GPT-5 Turbo', 'GPT-5的高速版本，响应速度提升3倍', 'multimodal', '["text","streaming","function_call","vision","multilingual","reasoning"]', 1000000, 8192, 7.5, 30.0, 'active', '5', '["latest","multimodal","fast","recommended"]', true, 2, true, CURRENT_TIMESTAMP),
('openai', 'gpt-4o-ultra', 'GPT-4o Ultra', 'GPT-4o的超强版本，性能和稳定性大幅提升', 'multimodal', '["text","streaming","function_call","vision","multilingual"]', 128000, 16384, 2.5, 10.0, 'active', '4o-ultra', '["stable","multimodal","cost_effective"]', false, 3, true, CURRENT_TIMESTAMP),
('openai', 'gpt-4o', 'GPT-4o', 'OpenAI经典多模态模型，速度更快，成本更低', 'multimodal', '["text","streaming","function_call","vision","multilingual"]', 128000, 4096, 5.0, 15.0, 'active', '4o', '["stable","multimodal"]', false, 4, true, CURRENT_TIMESTAMP),
('openai', 'gpt-4o-mini', 'GPT-4o Mini', 'GPT-4o的迷你版本，超低成本高性能', 'multimodal', '["text","streaming","function_call","vision","multilingual"]', 128000, 16384, 0.15, 0.6, 'active', '4o-mini', '["cost_effective","fast"]', false, 5, true, CURRENT_TIMESTAMP),
('openai', 'gpt-4-turbo', 'GPT-4 Turbo', 'GPT-4的改进版本，性价比更高', 'text', '["text","streaming","function_call","vision"]', 128000, 4096, 10.0, 30.0, 'active', '4-turbo', '["latest","recommended"]', false, 3, true, CURRENT_TIMESTAMP),
('openai', 'gpt-4', 'GPT-4', 'OpenAI最强大的语言模型，适用于复杂任务', 'text', '["text","streaming","function_call","vision"]', 8192, 4096, 30.0, 60.0, 'active', '4', '["high_performance"]', false, 4, true, CURRENT_TIMESTAMP),
('openai', 'gpt-3.5-turbo', 'GPT-3.5 Turbo', '快速的通用语言模型', 'text', '["text","streaming","function_call"]', 4096, 4096, 1.0, 2.0, 'active', '3.5-turbo', '["fast","cost_effective"]', false, 5, true, CURRENT_TIMESTAMP),

-- Anthropic 2025年最新模型
('anthropic', 'claude-4.0', 'Claude 4.0', 'Anthropic第四代模型，超长上下文2M tokens，性能全面超越Claude 3', 'multimodal', '["text","streaming","tool_use","vision","reasoning","long_context"]', 2000000, 8192, 15.0, 75.0, 'active', '4.0', '["latest","multimodal","recommended","ultra_performance"]', true, 1, true, CURRENT_TIMESTAMP),
('anthropic', 'claude-3-5-sonnet-v2-20250215', 'Claude 3.5 Sonnet v2', 'Claude 3.5 Sonnet第二代优化版本，性能和稳定性全面提升', 'text', '["text","streaming","tool_use","vision"]', 200000, 8192, 2.5, 12.5, 'active', '3.5-v2', '["stable","recommended","high_performance"]', true, 2, true, CURRENT_TIMESTAMP),
('anthropic', 'claude-3-5-sonnet-20240620', 'Claude 3.5 Sonnet', '平衡性能和成本的优秀模型', 'text', '["text","streaming","tool_use","vision"]', 200000, 8192, 3.0, 15.0, 'active', '3.5', '["stable"]', false, 3, true, CURRENT_TIMESTAMP),
('anthropic', 'claude-3-5-haiku-20250215', 'Claude 3.5 Haiku v2', 'Claude 3.5 Haiku最新版本，快速响应', 'text', '["text","streaming","tool_use","vision"]', 200000, 8192, 0.8, 4.0, 'active', '3.5-v2', '["latest","fast","recommended"]', true, 4, true, CURRENT_TIMESTAMP),
('anthropic', 'claude-3-opus-20240229', 'Claude 3 Opus', 'Anthropic最强大的模型，适用于复杂任务', 'text', '["text","streaming","tool_use","vision"]', 200000, 4096, 15.0, 75.0, 'active', '3', '["high_performance"]', false, 4, true, CURRENT_TIMESTAMP),
('anthropic', 'claude-3-sonnet-20240229', 'Claude 3 Sonnet', 'Claude 3 Sonnet稳定版本', 'text', '["text","streaming","tool_use","vision"]', 200000, 4096, 3.0, 15.0, 'active', '3', '["stable"]', false, 5, true, CURRENT_TIMESTAMP),
('anthropic', 'claude-3-haiku-20240307', 'Claude 3 Haiku', '快速响应的模型', 'text', '["text","streaming","tool_use","vision"]', 200000, 4096, 0.25, 1.25, 'active', '3', '["fast"]', false, 6, true, CURRENT_TIMESTAMP),

-- Google AI 2025年最新模型
('google', 'gemini-2.5-flash', 'Gemini 2.5 Flash', 'Gemini 2.5 Flash，极致优化的轻量级模型，响应速度快、成本低，在多模态理解和长上下文处理上达到新高度，适合高并发聊天场景', 'multimodal', '["text","streaming","function_call","vision","long_context","multilingual","reasoning"]', 4000000, 8192, 0.0375, 0.15, 'active', '2.5', '["latest","multimodal","fast","cost_effective","recommended"]', true, 1, true, CURRENT_TIMESTAMP),
('google', 'gemini-2.5-pro', 'Gemini 2.5 Pro', 'Gemini 2.5 Pro，第二代旗舰模型，强大的多模态理解能力，支持4M tokens超长上下文', 'multimodal', '["text","streaming","function_call","vision","long_context","multilingual","reasoning"]', 4000000, 8192, 1.25, 3.75, 'active', '2.5', '["latest","multimodal","high_performance","recommended"]', true, 2, true, CURRENT_TIMESTAMP),
('google', 'gemini-2.5-ultra', 'Gemini 2.5 Ultra', 'Gemini 2.5 Ultra，第二代超强模型，性能超越所有前代产品，适合最复杂的推理任务', 'multimodal', '["text","streaming","function_call","vision","long_context","multilingual","reasoning"]', 4000000, 16384, 5.0, 15.0, 'active', '2.5', '["latest","multimodal","ultra_performance"]', false, 3, true, CURRENT_TIMESTAMP),
('google', 'gemini-2.0-pro', 'Gemini 2.0 Pro', 'Google第二代正式版模型，超长上下文2M tokens，性能全面升级', 'multimodal', '["text","streaming","function_call","vision","long_context","multilingual"]', 2000000, 8192, 2.5, 7.5, 'active', '2.0', '["stable","multimodal","high_performance"]', false, 4, true, CURRENT_TIMESTAMP),
('google', 'gemini-2.0-flash', 'Gemini 2.0 Flash', 'Google第二代快速模型，速度提升5倍，成本大幅降低', 'multimodal', '["text","streaming","function_call","vision","long_context","multilingual"]', 2000000, 8192, 0.075, 0.3, 'active', '2.0', '["stable","multimodal","fast","cost_effective"]', false, 5, true, CURRENT_TIMESTAMP),
('google', 'gemini-1.5-pro-latest', 'Gemini 1.5 Pro', 'Google强大的多模态模型，支持超长上下文', 'multimodal', '["text","streaming","function_call","vision","long_context"]', 1000000, 8192, 3.5, 10.5, 'active', '1.5', '["stable","long_context","multimodal"]', false, 4, true, CURRENT_TIMESTAMP),
('google', 'gemini-1.5-flash-latest', 'Gemini 1.5 Flash', '快速的多模态模型', 'multimodal', '["text","streaming","function_call","vision","long_context"]', 1000000, 8192, 0.35, 1.05, 'active', '1.5', '["stable","fast","multimodal"]', false, 5, true, CURRENT_TIMESTAMP),
('google', 'gemini-pro', 'Gemini Pro', 'Google强大的语言模型', 'text', '["text","streaming","function_call"]', 32768, 2048, 0.5, 1.5, 'active', '1', '["stable"]', false, 5, true, CURRENT_TIMESTAMP),

-- 智谱AI 2025年最新模型
('zhipuai', 'glm-5.0', 'GLM-5.0', '智谱AI第五代模型，多模态推理能力全面升级，支持文本、图像、视频理解', 'multimodal', '["text","streaming","function_call","vision","code_generation","reasoning","multimodal"]', 2000000, 8192, 15.0, 15.0, 'active', '5.0', '["latest","multimodal","recommended","ultra_performance","chinese_optimized"]', true, 1, true, CURRENT_TIMESTAMP),
('zhipuai', 'glm-4.9', 'GLM-4.9', 'GLM-4.9，智谱AI当前最新稳定版本，性能和中文理解能力全面提升', 'text', '["text","streaming","function_call","vision","code_generation","reasoning"]', 2000000, 8192, 10.0, 10.0, 'active', '4.9', '["latest","stable","high_performance","chinese_optimized","recommended"]', true, 2, true, CURRENT_TIMESTAMP),
('zhipuai', 'glm-4.8', 'GLM-4.8', 'GLM-4.8，智谱AI高性能模型，在复杂推理任务上表现卓越', 'text', '["text","streaming","function_call","vision","code_generation","reasoning"]', 128000, 8192, 8.0, 8.0, 'active', '4.8', '["stable","high_performance","chinese_optimized"]', false, 3, true, CURRENT_TIMESTAMP),
('zhipuai', 'glm-4.6', 'GLM-4.6', 'GLM-4.6，智谱AI稳定版本，支持强大的中文理解和推理能力', 'text', '["text","streaming","function_call","vision","code_generation","reasoning"]', 128000, 4096, 6.0, 6.0, 'active', '4.6', '["stable","cost_effective"]', false, 4, true, CURRENT_TIMESTAMP),
('zhipuai', 'glm-4.05', 'GLM-4.05', 'GLM-4.05，GLM-4系列的增强版本，性能和稳定性进一步提升', 'text', '["text","streaming","function_call","vision","code_generation","reasoning"]', 128000, 4096, 10.5, 10.5, 'active', '4.05', '["latest","high_performance","chinese_optimized"]', false, 3, true, CURRENT_TIMESTAMP),
('zhipuai', 'glm-4', 'GLM-4', 'GLM-4，智谱AI新一代大模型，支持强大的中文理解和推理能力', 'text', '["text","streaming","function_call","vision","code_generation","reasoning"]', 128000, 4096, 10.0, 10.0, 'active', '4', '["latest","high_performance","chinese_optimized"]', false, 4, true, CURRENT_TIMESTAMP),
('zhipuai', 'glm-4v', 'GLM-4V', 'GLM-4V，智谱AI多模态大模型，支持文本和图像理解', 'multimodal', '["text","streaming","function_call","vision","code_generation","reasoning"]', 128000, 4096, 10.0, 10.0, 'active', '4', '["latest","multimodal","chinese_optimized"]', false, 5, true, CURRENT_TIMESTAMP),
('zhipuai', 'glm-4-air', 'GLM-4 Air', 'GLM-4 Air，轻量级GLM-4模型，成本更低，响应更快', 'text', '["text","streaming","function_call","vision","code_generation","reasoning"]', 128000, 4096, 5.0, 5.0, 'active', '4-air', '["lightweight","cost_effective","chinese_optimized"]', false, 6, true, CURRENT_TIMESTAMP),
('zhipuai', 'glm-4-airx', 'GLM-4 AirX', 'GLM-4 AirX，增强版轻量模型，平衡性能和成本', 'text', '["text","streaming","function_call","vision","code_generation","reasoning"]', 128000, 4096, 7.0, 7.0, 'active', '4-airx', '["lightweight","cost_effective","chinese_optimized"]', false, 7, true, CURRENT_TIMESTAMP),
('zhipuai', 'glm-3-turbo', 'GLM-3 Turbo', 'GLM-3 Turbo，平衡性能和成本的优秀模型', 'text', '["text","streaming","function_call","code_generation","reasoning"]', 128000, 4096, 5.0, 5.0, 'active', '3', '["stable","cost_effective","chinese_optimized","recommended"]', true, 8, true, CURRENT_TIMESTAMP),

-- DeepSeek模型
('deepseek', 'deepseek-chat', 'DeepSeek Chat', 'DeepSeek通用对话模型，性价比极高', 'text', '["text","streaming","reasoning"]', 4096, 4096, 1.0, 2.0, 'active', '1', '["cost_effective","chinese_optimized"]', false, 1, true, CURRENT_TIMESTAMP),
('deepseek', 'deepseek-coder', 'DeepSeek Coder', 'DeepSeek代码生成模型', 'text', '["text","streaming","code_generation","reasoning"]', 4096, 4096, 1.0, 2.0, 'active', '1', '["code","programming","cost_effective"]', true, 2, true, CURRENT_TIMESTAMP),

-- z.ai模型
('zai', 'z-ai-default', 'z.ai Default', 'z.ai默认模型，适合基础对话任务', 'text', '["text","streaming"]', 4096, 1024, 0.5, 1.0, 'active', '1', '["cost_effective","chinese_optimized"]', false, 1, true, CURRENT_TIMESTAMP),
('zai', 'z-ai-chat', 'z.ai Chat', 'z.ai对话模型，专为中文对话优化', 'text', '["text","streaming","reasoning"]', 4096, 1024, 1.0, 2.0, 'active', '1', '["chinese_optimized","recommended"]', true, 2, true, CURRENT_TIMESTAMP),
('zai', 'z-ai-pro', 'z.ai Pro', 'z.ai专业版模型，支持更复杂的推理任务', 'text', '["text","streaming","reasoning"]', 8192, 2048, 2.0, 4.0, 'active', '1', '["high_performance","chinese_optimized"]', false, 3, true, CURRENT_TIMESTAMP);