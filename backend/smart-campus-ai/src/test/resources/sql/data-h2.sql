-- H2数据库测试数据文件
-- AI模块测试初始化数据
-- 作者: BaSui
-- 日期: 2025-10-12

-- 测试用户数据
INSERT INTO sys_user (id, username, password, real_name, email, phone, status) VALUES
(1, 'admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '管理员', 'admin@test.com', '13800138000', 1),
(2, 'teacher', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '教师', 'teacher@test.com', '13800138001', 1),
(3, 'student', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '学生', 'student@test.com', '13800138002', 1);

-- 测试角色数据
INSERT INTO sys_role (id, role_code, role_name, description, status) VALUES
(1, 'ADMIN', '系统管理员', '系统管理员角色', 1),
(2, 'TEACHER', '教师', '教师角色', 1),
(3, 'STUDENT', '学生', '学生角色', 1);

-- 测试菜单数据
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, permission, icon, sort_order, status) VALUES
(1, 0, 'AI管理', 'M', '/ai', NULL, NULL, 'robot', 1, 1),
(2, 1, 'AI对话', 'C', '/ai/chat', 'ai/chat/index', 'ai:chat:list', 'chat', 1, 1),
(3, 1, 'AI作业批改', 'C', '/ai/homework', 'ai/homework/index', 'ai:homework:list', 'edit', 2, 1),
(4, 1, 'AI配置', 'C', '/ai/config', 'ai/config/index', 'ai:config:list', 'setting', 3, 1);

-- AI提供商数据
INSERT INTO ai_provider (id, provider_code, provider_name, base_url, api_key, status, config_json, description) VALUES
(1, 'openai', 'OpenAI', 'https://api.openai.com/v1', 'sk-test-openai-key', 1, '{"timeout": 30000}', 'OpenAI GPT系列模型'),
(2, 'gemini', 'Google Gemini', 'https://generativelanguage.googleapis.com/v1', 'test-gemini-key', 1, '{"timeout": 30000}', 'Google Gemini Pro模型'),
(3, 'deepseek', 'DeepSeek', 'https://api.deepseek.com/v1', 'sk-test-deepseek-key', 1, '{"timeout": 30000}', 'DeepSeek模型'),
(4, 'z-ai', 'z.ai', 'https://api.z.ai/v1', 'sk-test-zai-key', 1, '{"timeout": 30000}', 'z.ai通用模型');

-- AI模型数据
INSERT INTO ai_model (id, provider_id, model_code, model_name, model_type, max_tokens, temperature, top_p, status, config_json, description) VALUES
(1, 1, 'gpt-4', 'GPT-4', 'CHAT', 4096, 0.7, 1.0, 1, '{}', 'OpenAI GPT-4模型'),
(2, 1, 'gpt-3.5-turbo', 'GPT-3.5 Turbo', 'CHAT', 4096, 0.7, 1.0, 1, '{}', 'OpenAI GPT-3.5 Turbo模型'),
(3, 2, 'gemini-pro', 'Gemini Pro', 'CHAT', 8192, 0.7, 1.0, 1, '{}', 'Google Gemini Pro模型'),
(4, 3, 'deepseek-chat', 'DeepSeek Chat', 'CHAT', 4096, 0.7, 1.0, 1, '{}', 'DeepSeek对话模型'),
(5, 4, 'z-ai-chat', 'z.ai Chat', 'CHAT', 4096, 0.7, 1.0, 1, '{}', 'z.ai通用对话模型');

-- AI配置数据
INSERT INTO ai_config (id, config_key, config_value, config_type, description, status) VALUES
(1, 'default_model', 'gpt-3.5-turbo', 'STRING', '默认使用的AI模型', 1),
(2, 'max_retry_times', '3', 'INTEGER', '最大重试次数', 1),
(3, 'fallback_enabled', 'true', 'BOOLEAN', '是否启用降级策略', 1),
(4, 'cache_enabled', 'true', 'BOOLEAN', '是否启用缓存', 1),
(5, 'cache_expire_time', '3600', 'INTEGER', '缓存过期时间（秒）', 1),
(6, 'stream_enabled', 'true', 'BOOLEAN', '是否启用流式输出', 1),
(7, 'homework_model', 'gpt-4', 'STRING', '作业批改专用模型', 1),
(8, 'max_context_length', '10', 'INTEGER', '最大上下文消息数', 1);

-- AI代理数据
INSERT INTO ai_agent (id, agent_code, agent_name, agent_type, prompt_template, model_id, status, config_json, description) VALUES
(1, 'homework_grader', '作业批改助手', 'GRADING', '请批改以下作业，并给出详细反馈和评分（0-100）：\n作业内容：{content}\n答案：{answer}', 1, 1, '{}', '专门用于批改作业的AI代理'),
(2, 'chat_assistant', '智能对话助手', 'CHAT', '你是一个友好的AI助手，请回答用户的问题。', 2, 1, '{}', '通用对话助手'),
(3, 'code_reviewer', '代码审查助手', 'REVIEW', '请审查以下代码，指出问题并提供改进建议：\n{code}', 1, 1, '{}', '代码审查AI代理');

-- 测试对话历史数据
INSERT INTO ai_chat_history (id, user_id, session_id, model_id, message_type, content, tokens_used, response_time, status) VALUES
(1, 1, 'session-001', 2, 'USER', '你好，请介绍一下你自己', 15, 0, 1),
(2, 1, 'session-001', 2, 'ASSISTANT', '你好！我是一个AI助手，可以帮助你解答问题、提供信息和建议。', 25, 1200, 1),
(3, 2, 'session-002', 1, 'USER', '解释一下什么是机器学习', 10, 0, 1),
(4, 2, 'session-002', 1, 'ASSISTANT', '机器学习是人工智能的一个分支，让计算机通过数据学习和改进性能...', 150, 2500, 1);

-- 测试使用日志数据
INSERT INTO ai_usage_log (id, user_id, model_id, usage_type, prompt_tokens, completion_tokens, total_tokens, cost, duration, status) VALUES
(1, 1, 2, 'CHAT', 15, 25, 40, 0.0020, 1200, 1),
(2, 2, 1, 'CHAT', 10, 150, 160, 0.0320, 2500, 1),
(3, 3, 1, 'HOMEWORK', 200, 500, 700, 0.1400, 5000, 1);

-- 测试作业数据
INSERT INTO ai_homework (id, student_id, course_id, homework_id, title, content, answer, ai_feedback, ai_score, grading_status, model_id, tokens_used) VALUES
(1, 3, 1, 1, '数学作业1', '求解方程：x^2 + 5x + 6 = 0', 'x = -2 或 x = -3', '解答正确！使用因式分解法：(x+2)(x+3)=0，得到x=-2或x=-3。', 100.00, 'COMPLETED', 1, 350),
(2, 3, 2, 2, '编程作业1', '编写一个冒泡排序算法', 'def bubble_sort(arr):\n    n = len(arr)\n    for i in range(n):\n        for j in range(0, n-i-1):\n            if arr[j] > arr[j+1]:\n                arr[j], arr[j+1] = arr[j+1], arr[j]\n    return arr', '代码实现正确，逻辑清晰。建议：可以添加优化，当某次遍历没有交换时提前结束。', 95.00, 'COMPLETED', 1, 500),
(3, 3, 1, 3, '数学作业2', '求导数：f(x) = 3x^2 + 2x - 5', NULL, NULL, NULL, 'PENDING', NULL, NULL);
