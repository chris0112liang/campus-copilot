package com.smartcampus.ai.tools.notice;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.smartcampus.ai.agent.ToolResult;
import com.smartcampus.ai.security.AiToolPermissionChecker;
import com.smartcampus.ai.tools.BaseAiTool;
import com.smartcampus.notice.entity.Message;
import com.smartcampus.notice.service.MessageService;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 发送消息工具
 *
 * 功能：发送站内消息
 * 权限：需要消息发送权限
 * BaSui说：发消息要谨慎，别tm乱发骚扰信息！
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Slf4j
@Component
public class SendMessageTool extends BaseAiTool {

    private final MessageService messageService;
    private final UserService userService;

    public SendMessageTool(AiToolPermissionChecker permissionChecker,
                          MessageService messageService,
                          UserService userService) {
        super(permissionChecker);
        this.messageService = messageService;
        this.userService = userService;
    }

    @Override
    public String getName() {
        return "send_message";
    }

    @Override
    public String getDescription() {
        return "发送站内消息给指定用户。需要提供接收人ID和消息内容。" +
                "注意：需要有消息发送权限才能使用此功能。" +
                "示例：给用户123发送消息";
    }

    @Override
    public JsonNode getParamsSchema() {
        ObjectNode schema = objectMapper.createObjectNode();
        schema.put("type", "object");

        ObjectNode properties = objectMapper.createObjectNode();

        // to_user_id - 接收人ID（必填）
        properties.set("to_user_id",
                createSchemaProperty("integer", "接收人用户ID（必填）"));

        // title - 消息标题（必填）
        properties.set("title",
                createSchemaProperty("string", "消息标题（必填）"));

        // content - 消息内容（必填）
        properties.set("content",
                createSchemaProperty("string", "消息内容（必填）"));

        // message_type - 消息类型（可选）
        properties.set("message_type",
                createEnumProperty("string", "消息类型（可选）",
                        "普通消息", "系统消息", "通知消息"));

        schema.set("properties", properties);

        // 必填字段
        ArrayNode required = objectMapper.createArrayNode();
        required.add("to_user_id");
        required.add("title");
        required.add("content");
        schema.set("required", required);

        return schema;
    }

    @Override
    protected ToolResult validateParams(JsonNode params) {
        return checkRequiredParams(params, "to_user_id", "title", "content");
    }

    @Override
    protected ToolResult doExecute(JsonNode params, Long userId) throws Exception {
        // 1. 解析参数
        Long toUserId = getLongParam(params, "to_user_id");
        String title = getStringParam(params, "title");
        String content = getStringParam(params, "content");
        String messageType = getStringParam(params, "message_type");

        // 默认消息类型
        if (messageType == null || messageType.trim().isEmpty()) {
            messageType = "普通消息";
        }

        log.info("💬 发送消息，fromUser: {}, toUser: {}, title: {}, type: {}",
                userId, toUserId, title, messageType);

        // 2. 检查是否给自己发消息
        if (userId.equals(toUserId)) {
            return ToolResult.failed("不能给自己发送消息");
        }

        // 3. 检查接收人是否存在（BaSui优化完成 ✅）
        User toUser = userService.getUserById(toUserId);
        if (toUser == null) {
            log.warn("⚠️ 接收人不存在，toUserId: {}", toUserId);
            return ToolResult.failed("接收人不存在（用户ID: " + toUserId + "）");
        }

        log.info("✅ 接收人存在，toUser: {}", toUser.getUsername());

        // 4. 创建消息
        Message message = new Message();
        message.setReceiverId(toUserId);
        message.setTitle(title);
        message.setContent(content);
        message.setMessageType(messageType);
        message.setReadStatus("UNREAD");

        // 保存消息
        boolean success = messageService.save(message);

        if (!success) {
            return ToolResult.failed("消息发送失败，请稍后重试");
        }

        // 5. 构建返回数据
        Map<String, Object> data = new HashMap<>();
        data.put("message_id", message.getId());
        data.put("from_user_id", userId);
        data.put("to_user_id", toUserId);
        data.put("title", title);
        data.put("message_type", messageType);

        // 6. 生成用户友好的消息
        String userMessage = buildUserMessage(message, toUser);

        data.put("to_username", toUser.getUsername());

        return ToolResult.builder()
                .status("success")
                .data(data)
                .message("消息发送成功，消息ID: " + message.getId())
                .userMessage(userMessage)
                .build();
    }

    /**
     * 构建用户友好的返回消息
     */
    private String buildUserMessage(Message message, User toUser) {
        StringBuilder msg = new StringBuilder();

        msg.append("✅ 消息发送成功！\n\n");
        msg.append("💬 消息信息：\n");
        msg.append("- 接收人：").append(toUser.getRealName() != null ? toUser.getRealName() : toUser.getUsername()).append("\n");
        msg.append("- 接收人ID：").append(message.getReceiverId()).append("\n");
        msg.append("- 消息标题：").append(message.getTitle()).append("\n");
        msg.append("- 消息类型：").append(message.getMessageType()).append("\n");

        msg.append("\n💡 提示：消息已发送，对方将收到站内消息通知。");

        return msg.toString();
    }

    @Override
    public String getCategory() {
        return "notice";
    }

    @Override
    public boolean isSensitive() {
        return false; // 发送消息不是特别敏感
    }

    @Override
    public String[] getRequiredPermissions() {
        return new String[]{"notice:message:send"};
    }
}
