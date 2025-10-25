-- ==========================================
-- V08  Ai
-- 作者: BaSui (自动生成)
-- 日期: 2025-10-24
-- 说明: 共12张表
-- ==========================================

-- AI聊天消息实体类 (AiChatMessage)
CREATE TABLE IF NOT EXISTS ai_chat_message (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    session_id BIGINT,
    role VARCHAR(255),
    content VARCHAR(255),
    tokens INT
);

COMMENT ON TABLE ai_chat_message IS 'AI聊天消息实体类';
COMMENT ON COLUMN ai_chat_message.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN ai_chat_message.create_time IS '创建时间';
COMMENT ON COLUMN ai_chat_message.update_time IS '更新时间';
COMMENT ON COLUMN ai_chat_message.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN ai_chat_message.session_id IS '会话ID';
COMMENT ON COLUMN ai_chat_message.role IS '角色（system/user/assistant）';
COMMENT ON COLUMN ai_chat_message.content IS '消息内容';
COMMENT ON COLUMN ai_chat_message.tokens IS 'Token消耗';

-- AI聊天会话实体类 (AiChatSession)
CREATE TABLE IF NOT EXISTS ai_chat_session (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    user_id BIGINT,
    title VARCHAR(255),
    model VARCHAR(255),
    total_tokens INT,
    status VARCHAR(255)
);

COMMENT ON TABLE ai_chat_session IS 'AI聊天会话实体类';
COMMENT ON COLUMN ai_chat_session.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN ai_chat_session.create_time IS '创建时间';
COMMENT ON COLUMN ai_chat_session.update_time IS '更新时间';
COMMENT ON COLUMN ai_chat_session.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN ai_chat_session.user_id IS '用户ID';
COMMENT ON COLUMN ai_chat_session.title IS '会话标题';
COMMENT ON COLUMN ai_chat_session.model IS 'AI模型（gpt-4/deepseek/z.ai等）';
COMMENT ON COLUMN ai_chat_session.total_tokens IS '总Token消耗';
COMMENT ON COLUMN ai_chat_session.status IS '状态（active-活跃，archived-已归档）';

CREATE INDEX IF NOT EXISTS idx_ai_chat_session_user_id ON ai_chat_session(user_id);
CREATE INDEX IF NOT EXISTS idx_ai_chat_session_status ON ai_chat_session(status);

-- AI配置实体类 (AiConfig)
CREATE TABLE IF NOT EXISTS ai_config (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    config_key VARCHAR(255),
    config_value VARCHAR(255),
    config_group VARCHAR(255),
    description VARCHAR(255),
    default_value VARCHAR(255),
    validation_rules VARCHAR(255),
    created_by BIGINT,
    created_time TIMESTAMP,
    updated_by BIGINT,
    updated_ip VARCHAR(255),
    change_reason VARCHAR(255)
);

COMMENT ON TABLE ai_config IS 'AI配置实体类';
COMMENT ON COLUMN ai_config.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN ai_config.create_time IS '创建时间';
COMMENT ON COLUMN ai_config.update_time IS '更新时间';
COMMENT ON COLUMN ai_config.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN ai_config.config_key IS '配置键（唯一标识） 例如: openai_api_key, deepseek_base_url, ai_request_timeout';
COMMENT ON COLUMN ai_config.config_value IS '配置值 敏感配置会加密存储';
COMMENT ON COLUMN ai_config.config_group IS '配置分组 例如: provider, model, security, performance';
COMMENT ON COLUMN ai_config.description IS '配置描述';
COMMENT ON COLUMN ai_config.default_value IS '默认值';
COMMENT ON COLUMN ai_config.validation_rules IS '验证规则（JSON格式） 例如: {"min":1,"max":100,"pattern":"^[a-zA-Z0-9]+$"}';
COMMENT ON COLUMN ai_config.created_by IS '创建者ID';
COMMENT ON COLUMN ai_config.created_time IS '创建时间';
COMMENT ON COLUMN ai_config.updated_by IS '更新者ID';
COMMENT ON COLUMN ai_config.updated_ip IS '最后一次修改的IP地址';
COMMENT ON COLUMN ai_config.change_reason IS '配置变更原因';

-- AiConfigAudit (AiConfigAudit)
CREATE TABLE IF NOT EXISTS ai_config_audit (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    config_key VARCHAR(255),
    old_value VARCHAR(255),
    new_value VARCHAR(255),
    change_reason VARCHAR(255),
    user_id BIGINT,
    ip_address VARCHAR(255)
);

COMMENT ON TABLE ai_config_audit IS 'AiConfigAudit';
COMMENT ON COLUMN ai_config_audit.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN ai_config_audit.create_time IS '创建时间';
COMMENT ON COLUMN ai_config_audit.update_time IS '更新时间';
COMMENT ON COLUMN ai_config_audit.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN ai_config_audit.config_key IS 'configKey';
COMMENT ON COLUMN ai_config_audit.old_value IS 'oldValue';
COMMENT ON COLUMN ai_config_audit.new_value IS 'newValue';
COMMENT ON COLUMN ai_config_audit.change_reason IS 'changeReason';
COMMENT ON COLUMN ai_config_audit.user_id IS 'userId';
COMMENT ON COLUMN ai_config_audit.ip_address IS 'ipAddress';

CREATE INDEX IF NOT EXISTS idx_ai_config_audit_user_id ON ai_config_audit(user_id);

-- AI配置变更历史实体 (AiConfigChangeHistory)
CREATE TABLE IF NOT EXISTS ai_config_change_history (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    config_id BIGINT,
    config_key VARCHAR(255),
    old_value VARCHAR(255),
    new_value VARCHAR(255),
    change_reason VARCHAR(255),
    change_type VARCHAR(255),
    user_id BIGINT,
    username VARCHAR(255),
    ip_address VARCHAR(255),
    user_agent VARCHAR(255),
    config_version INT,
    change_time TIMESTAMP,
    remark VARCHAR(255),
    is_sensitive TEXT
);

COMMENT ON TABLE ai_config_change_history IS 'AI配置变更历史实体';
COMMENT ON COLUMN ai_config_change_history.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN ai_config_change_history.create_time IS '创建时间';
COMMENT ON COLUMN ai_config_change_history.update_time IS '更新时间';
COMMENT ON COLUMN ai_config_change_history.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN ai_config_change_history.config_id IS '配置ID';
COMMENT ON COLUMN ai_config_change_history.config_key IS '配置键';
COMMENT ON COLUMN ai_config_change_history.old_value IS '旧值（已脱敏）';
COMMENT ON COLUMN ai_config_change_history.new_value IS '新值（已脱敏）';
COMMENT ON COLUMN ai_config_change_history.change_reason IS '变更原因';
COMMENT ON COLUMN ai_config_change_history.change_type IS '变更类型：CREATE-创建、UPDATE-更新、DELETE-删除、ENCRYPT-加密、DECRYPT-解密';
COMMENT ON COLUMN ai_config_change_history.user_id IS '操作用户ID';
COMMENT ON COLUMN ai_config_change_history.username IS '操作用户名';
COMMENT ON COLUMN ai_config_change_history.ip_address IS '操作IP地址';
COMMENT ON COLUMN ai_config_change_history.user_agent IS '用户代理（User-Agent）';
COMMENT ON COLUMN ai_config_change_history.config_version IS '配置版本号（变更后的版本）';
COMMENT ON COLUMN ai_config_change_history.change_time IS '变更时间';
COMMENT ON COLUMN ai_config_change_history.remark IS '备注';
COMMENT ON COLUMN ai_config_change_history.is_sensitive IS '是否敏感配置：0-否 1-是';

CREATE INDEX IF NOT EXISTS idx_ai_config_change_history_change_type ON ai_config_change_history(change_type);
CREATE INDEX IF NOT EXISTS idx_ai_config_change_history_user_id ON ai_config_change_history(user_id);

-- AI降级事件实体 (AiFallbackEvent)
CREATE TABLE IF NOT EXISTS ai_fallback_event (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    event_id VARCHAR(255),
    original_model VARCHAR(255),
    fallback_model VARCHAR(255),
    reason VARCHAR(255),
    error_type VARCHAR(255),
    error_message VARCHAR(255),
    request_type VARCHAR(255),
    user_id BIGINT,
    attempt_count INT,
    success TEXT,
    response_time BIGINT,
    fallback_duration BIGINT,
    timestamp BIGINT,
    ip_address VARCHAR(255),
    user_agent VARCHAR(255),
    extra VARCHAR(255),
    remark VARCHAR(255)
);

COMMENT ON TABLE ai_fallback_event IS 'AI降级事件实体';
COMMENT ON COLUMN ai_fallback_event.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN ai_fallback_event.create_time IS '创建时间';
COMMENT ON COLUMN ai_fallback_event.update_time IS '更新时间';
COMMENT ON COLUMN ai_fallback_event.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN ai_fallback_event.event_id IS '事件唯一标识（UUID）';
COMMENT ON COLUMN ai_fallback_event.original_model IS '原始模型ID';
COMMENT ON COLUMN ai_fallback_event.fallback_model IS '降级后的模型ID';
COMMENT ON COLUMN ai_fallback_event.reason IS '降级原因';
COMMENT ON COLUMN ai_fallback_event.error_type IS '错误类型：TIMEOUT-超时、RATE_LIMIT-限流、AUTH_ERROR-认证失败、MODEL_ERROR-模型错误';
COMMENT ON COLUMN ai_fallback_event.error_message IS '错误消息';
COMMENT ON COLUMN ai_fallback_event.request_type IS '请求类型：chat-对话、homework-作业批改、agent-智能代理';
COMMENT ON COLUMN ai_fallback_event.user_id IS '用户ID';
COMMENT ON COLUMN ai_fallback_event.attempt_count IS '尝试次数';
COMMENT ON COLUMN ai_fallback_event.success IS '是否成功：0-失败 1-成功';
COMMENT ON COLUMN ai_fallback_event.response_time IS '响应时间（毫秒）';
COMMENT ON COLUMN ai_fallback_event.fallback_duration IS '降级耗时（毫秒）';
COMMENT ON COLUMN ai_fallback_event.timestamp IS '事件时间戳';
COMMENT ON COLUMN ai_fallback_event.ip_address IS 'IP地址';
COMMENT ON COLUMN ai_fallback_event.user_agent IS '用户代理';
COMMENT ON COLUMN ai_fallback_event.extra IS '附加信息（JSON格式）';
COMMENT ON COLUMN ai_fallback_event.remark IS '备注';

CREATE INDEX IF NOT EXISTS idx_ai_fallback_event_error_type ON ai_fallback_event(error_type);
CREATE INDEX IF NOT EXISTS idx_ai_fallback_event_request_type ON ai_fallback_event(request_type);
CREATE INDEX IF NOT EXISTS idx_ai_fallback_event_user_id ON ai_fallback_event(user_id);

-- AI作业批改任务实体类 (AiHomeworkTask)
CREATE TABLE IF NOT EXISTS ai_homework_task (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    user_id BIGINT,
    homework_content VARCHAR(255),
    model VARCHAR(255),
    status VARCHAR(255),
    result VARCHAR(255),
    error_message VARCHAR(255),
    retry_count INT
);

COMMENT ON TABLE ai_homework_task IS 'AI作业批改任务实体类';
COMMENT ON COLUMN ai_homework_task.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN ai_homework_task.create_time IS '创建时间';
COMMENT ON COLUMN ai_homework_task.update_time IS '更新时间';
COMMENT ON COLUMN ai_homework_task.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN ai_homework_task.user_id IS '用户ID';
COMMENT ON COLUMN ai_homework_task.homework_content IS '作业内容';
COMMENT ON COLUMN ai_homework_task.model IS 'AI模型（默认gpt-4）';
COMMENT ON COLUMN ai_homework_task.status IS '状态（pending-待处理，processing-处理中，completed-已完成，failed-失败）';
COMMENT ON COLUMN ai_homework_task.result IS '批改结果';
COMMENT ON COLUMN ai_homework_task.error_message IS '错误信息';
COMMENT ON COLUMN ai_homework_task.retry_count IS '重试次数';

CREATE INDEX IF NOT EXISTS idx_ai_homework_task_user_id ON ai_homework_task(user_id);
CREATE INDEX IF NOT EXISTS idx_ai_homework_task_status ON ai_homework_task(status);

-- AI模型实体类 (AiModel)
CREATE TABLE IF NOT EXISTS ai_model (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    provider_id BIGINT,
    model_id VARCHAR(255),
    model_name VARCHAR(255),
    description VARCHAR(255),
    input_price NUMERIC(19,2),
    output_price NUMERIC(19,2),
    capabilities VARCHAR(255),
    use_cases VARCHAR(255),
    created_by BIGINT,
    created_time TIMESTAMP,
    updated_by BIGINT
);

COMMENT ON TABLE ai_model IS 'AI模型实体类';
COMMENT ON COLUMN ai_model.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN ai_model.create_time IS '创建时间';
COMMENT ON COLUMN ai_model.update_time IS '更新时间';
COMMENT ON COLUMN ai_model.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN ai_model.provider_id IS '服务商ID';
COMMENT ON COLUMN ai_model.model_id IS '模型标识符 例如: gpt-4, gpt-3.5-turbo, deepseek-chat, gemini-pro';
COMMENT ON COLUMN ai_model.model_name IS '模型显示名称 例如: GPT-4, GPT-3.5 Turbo, DeepSeek Chat, Gemini Pro';
COMMENT ON COLUMN ai_model.description IS '模型描述';
COMMENT ON COLUMN ai_model.input_price IS '输入价格（每1000 tokens） 单位: USD';
COMMENT ON COLUMN ai_model.output_price IS '输出价格（每1000 tokens） 单位: USD';
COMMENT ON COLUMN ai_model.capabilities IS '模型能力（JSON数组格式） 例如: ["text", "vision", "function_call", "streaming", "json"]';
COMMENT ON COLUMN ai_model.use_cases IS '适用场景（JSON数组格式） 例如: ["chat", "completion", "embedding", "translation", "summarization"]';
COMMENT ON COLUMN ai_model.created_by IS '创建者ID';
COMMENT ON COLUMN ai_model.created_time IS '创建时间';
COMMENT ON COLUMN ai_model.updated_by IS '更新者ID';

-- AiModelUsage (AiModelUsage)
CREATE TABLE IF NOT EXISTS ai_model_usage (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    user_id BIGINT,
    provider_id BIGINT,
    provider_code VARCHAR(255),
    model_id VARCHAR(255),
    request_type VARCHAR(255),
    input_tokens INT,
    output_tokens INT,
    total_tokens INT,
    response_time BIGINT,
    status VARCHAR(255),
    error_message VARCHAR(255),
    cost_amount NUMERIC(19,2),
    ip_address VARCHAR(255),
    user_agent VARCHAR(255)
);

COMMENT ON TABLE ai_model_usage IS 'AiModelUsage';
COMMENT ON COLUMN ai_model_usage.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN ai_model_usage.create_time IS '创建时间';
COMMENT ON COLUMN ai_model_usage.update_time IS '更新时间';
COMMENT ON COLUMN ai_model_usage.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN ai_model_usage.user_id IS 'userId';
COMMENT ON COLUMN ai_model_usage.provider_id IS 'providerId';
COMMENT ON COLUMN ai_model_usage.provider_code IS 'providerCode';
COMMENT ON COLUMN ai_model_usage.model_id IS 'modelId';
COMMENT ON COLUMN ai_model_usage.request_type IS 'requestType';
COMMENT ON COLUMN ai_model_usage.input_tokens IS 'inputTokens';
COMMENT ON COLUMN ai_model_usage.output_tokens IS 'outputTokens';
COMMENT ON COLUMN ai_model_usage.total_tokens IS 'totalTokens';
COMMENT ON COLUMN ai_model_usage.response_time IS 'responseTime';
COMMENT ON COLUMN ai_model_usage.status IS 'status';
COMMENT ON COLUMN ai_model_usage.error_message IS 'errorMessage';
COMMENT ON COLUMN ai_model_usage.cost_amount IS 'costAmount';
COMMENT ON COLUMN ai_model_usage.ip_address IS 'ipAddress';
COMMENT ON COLUMN ai_model_usage.user_agent IS 'userAgent';

CREATE INDEX IF NOT EXISTS idx_ai_model_usage_user_id ON ai_model_usage(user_id);
CREATE INDEX IF NOT EXISTS idx_ai_model_usage_request_type ON ai_model_usage(request_type);
CREATE INDEX IF NOT EXISTS idx_ai_model_usage_status ON ai_model_usage(status);

-- AI操作确认记录实体 (AiOperationConfirmation)
CREATE TABLE IF NOT EXISTS ai_operation_confirmation (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    user_id BIGINT,
    session_id BIGINT,
    tool_name VARCHAR(255),
    operation VARCHAR(255),
    confirm_token VARCHAR(255),
    status VARCHAR(255),
    description VARCHAR(255),
    risk_level VARCHAR(255),
    expire_time TIMESTAMP,
    confirm_time TIMESTAMP,
    cancel_time TIMESTAMP,
    cancel_reason VARCHAR(255),
    ip_address VARCHAR(255)
);

COMMENT ON TABLE ai_operation_confirmation IS 'AI操作确认记录实体';
COMMENT ON COLUMN ai_operation_confirmation.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN ai_operation_confirmation.create_time IS '创建时间';
COMMENT ON COLUMN ai_operation_confirmation.update_time IS '更新时间';
COMMENT ON COLUMN ai_operation_confirmation.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN ai_operation_confirmation.user_id IS '用户ID';
COMMENT ON COLUMN ai_operation_confirmation.session_id IS '对话会话ID';
COMMENT ON COLUMN ai_operation_confirmation.tool_name IS '工具名称';
COMMENT ON COLUMN ai_operation_confirmation.operation IS '操作类型';
COMMENT ON COLUMN ai_operation_confirmation.confirm_token IS '确认Token（唯一）';
COMMENT ON COLUMN ai_operation_confirmation.status IS '状态（pending/confirmed/expired/cancelled）';
COMMENT ON COLUMN ai_operation_confirmation.description IS '操作描述';
COMMENT ON COLUMN ai_operation_confirmation.risk_level IS '风险等级（low/medium/high）';
COMMENT ON COLUMN ai_operation_confirmation.expire_time IS '过期时间';
COMMENT ON COLUMN ai_operation_confirmation.confirm_time IS '确认时间';
COMMENT ON COLUMN ai_operation_confirmation.cancel_time IS '取消时间';
COMMENT ON COLUMN ai_operation_confirmation.cancel_reason IS '取消原因';
COMMENT ON COLUMN ai_operation_confirmation.ip_address IS '请求IP';

CREATE INDEX IF NOT EXISTS idx_ai_operation_confirmation_user_id ON ai_operation_confirmation(user_id);
CREATE INDEX IF NOT EXISTS idx_ai_operation_confirmation_status ON ai_operation_confirmation(status);

-- AI服务商实体类 (AiProvider)
CREATE TABLE IF NOT EXISTS ai_provider (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    provider_code VARCHAR(255),
    provider_name VARCHAR(255),
    base_url VARCHAR(255),
    api_endpoint VARCHAR(255),
    models_endpoint VARCHAR(255),
    auth_type VARCHAR(255),
    headers_json VARCHAR(255),
    description VARCHAR(255),
    capabilities VARCHAR(255),
    created_by BIGINT,
    created_time TIMESTAMP,
    updated_by BIGINT
);

COMMENT ON TABLE ai_provider IS 'AI服务商实体类';
COMMENT ON COLUMN ai_provider.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN ai_provider.create_time IS '创建时间';
COMMENT ON COLUMN ai_provider.update_time IS '更新时间';
COMMENT ON COLUMN ai_provider.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN ai_provider.provider_code IS '服务商编码（唯一标识） 例如: openai, deepseek, gemini, zai';
COMMENT ON COLUMN ai_provider.provider_name IS '服务商名称 例如: OpenAI, DeepSeek, Gemini Pro, z.ai';
COMMENT ON COLUMN ai_provider.base_url IS '基础URL 例如: https://api.openai.com, https://api.deepseek.com';
COMMENT ON COLUMN ai_provider.api_endpoint IS 'API端点路径 例如: v1/chat/completions';
COMMENT ON COLUMN ai_provider.models_endpoint IS '模型列表API端点 例如: v1/models';
COMMENT ON COLUMN ai_provider.auth_type IS '认证类型 bearer - Bearer Token认证 api_key - API Key认证 custom - 自定义认证';
COMMENT ON COLUMN ai_provider.headers_json IS '自定义请求头（JSON格式） 存储额外的HTTP头部信息，如Content-Type, User-Agent等';
COMMENT ON COLUMN ai_provider.description IS '服务商描述';
COMMENT ON COLUMN ai_provider.capabilities IS '支持的功能（JSON数组格式） 例如: ["text", "vision", "function_call", "streaming"]';
COMMENT ON COLUMN ai_provider.created_by IS '创建者ID';
COMMENT ON COLUMN ai_provider.created_time IS '创建时间';
COMMENT ON COLUMN ai_provider.updated_by IS '更新者ID';

CREATE INDEX IF NOT EXISTS idx_ai_provider_auth_type ON ai_provider(auth_type);

-- AI工具执行日志实体 (AiToolExecutionLog)
CREATE TABLE IF NOT EXISTS ai_tool_execution_log (
    id BIGINT PRIMARY KEY,
    create_time TIMESTAMP,
    update_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    user_id BIGINT,
    session_id BIGINT,
    tool_name VARCHAR(255),
    tool_category VARCHAR(255),
    operation VARCHAR(255),
    result VARCHAR(255),
    status VARCHAR(255),
    need_confirm BOOLEAN,
    confirmed BOOLEAN,
    confirm_token VARCHAR(255),
    error_message VARCHAR(255),
    execution_time INT,
    ip_address VARCHAR(255),
    user_agent VARCHAR(255)
);

COMMENT ON TABLE ai_tool_execution_log IS 'AI工具执行日志实体';
COMMENT ON COLUMN ai_tool_execution_log.id IS '主键ID（雪花算法）';
COMMENT ON COLUMN ai_tool_execution_log.create_time IS '创建时间';
COMMENT ON COLUMN ai_tool_execution_log.update_time IS '更新时间';
COMMENT ON COLUMN ai_tool_execution_log.deleted IS '逻辑删除标记(0-未删除/1-已删除)';
COMMENT ON COLUMN ai_tool_execution_log.user_id IS '执行用户ID';
COMMENT ON COLUMN ai_tool_execution_log.session_id IS '对话会话ID';
COMMENT ON COLUMN ai_tool_execution_log.tool_name IS '工具名称';
COMMENT ON COLUMN ai_tool_execution_log.tool_category IS '工具分类（edu/dorm/finance/attendance/notice）';
COMMENT ON COLUMN ai_tool_execution_log.operation IS '操作类型（query/create/update/delete）';
COMMENT ON COLUMN ai_tool_execution_log.result IS '执行结果';
COMMENT ON COLUMN ai_tool_execution_log.status IS '执行状态（success/failed/denied/pending）';
COMMENT ON COLUMN ai_tool_execution_log.need_confirm IS '是否需要确认';
COMMENT ON COLUMN ai_tool_execution_log.confirmed IS '是否已确认';
COMMENT ON COLUMN ai_tool_execution_log.confirm_token IS '确认Token';
COMMENT ON COLUMN ai_tool_execution_log.error_message IS '错误信息';
COMMENT ON COLUMN ai_tool_execution_log.execution_time IS '执行耗时（毫秒）';
COMMENT ON COLUMN ai_tool_execution_log.ip_address IS '请求IP地址';
COMMENT ON COLUMN ai_tool_execution_log.user_agent IS '用户Agent';

CREATE INDEX IF NOT EXISTS idx_ai_tool_execution_log_user_id ON ai_tool_execution_log(user_id);
CREATE INDEX IF NOT EXISTS idx_ai_tool_execution_log_status ON ai_tool_execution_log(status);
