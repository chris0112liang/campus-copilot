package com.smartcampus.ai.tools.notice;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.smartcampus.ai.agent.ToolResult;
import com.smartcampus.ai.security.AiToolPermissionChecker;
import com.smartcampus.ai.tools.BaseAiTool;
import com.smartcampus.notice.entity.Notice;
import com.smartcampus.notice.service.NoticeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 通知查询工具
 *
 * 功能：查询校园通知、公告
 * 权限：所有登录用户都可以查询
 * BaSui说：通知很重要，别tm错过了！
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Slf4j
@Component
public class QueryNoticeTool extends BaseAiTool {

    private final NoticeService noticeService;

    public QueryNoticeTool(AiToolPermissionChecker permissionChecker,
                          NoticeService noticeService) {
        super(permissionChecker);
        this.noticeService = noticeService;
    }

    @Override
    public String getName() {
        return "query_notice";
    }

    @Override
    public String getDescription() {
        return "查询校园通知、公告，可以按类型、关键词筛选。" +
                "返回通知的标题、内容、发布时间等信息。" +
                "示例：查询最近的教务通知";
    }

    @Override
    public JsonNode getParamsSchema() {
        ObjectNode schema = objectMapper.createObjectNode();
        schema.put("type", "object");

        ObjectNode properties = objectMapper.createObjectNode();

        // keyword - 关键词（可选）
        properties.set("keyword",
                createSchemaProperty("string", "搜索关键词，匹配标题或内容（可选）"));

        // notice_type - 通知类型（可选）
        properties.set("notice_type",
                createEnumProperty("string", "通知类型（可选）",
                        "教务通知", "活动通知", "紧急通知", "系统公告"));

        // limit - 返回数量（可选）
        properties.set("limit",
                createSchemaProperty("integer", "返回数量，默认10条（可选）"));

        schema.set("properties", properties);

        ArrayNode required = objectMapper.createArrayNode();
        schema.set("required", required);

        return schema;
    }

    @Override
    protected ToolResult doExecute(JsonNode params, Long userId) throws Exception {
        // 1. 解析参数
        String keyword = getStringParam(params, "keyword");
        String noticeType = getStringParam(params, "notice_type");
        Integer limit = getIntParam(params, "limit");

        // 默认值
        if (limit == null || limit < 1 || limit > 20) {
            limit = 10;
        }

        log.info("📢 查询通知，keyword: {}, type: {}, limit: {}",
                keyword, noticeType, limit);

        // 2. 构建查询条件
        LambdaQueryWrapper<Notice> queryWrapper = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            queryWrapper.and(wrapper ->
                    wrapper.like(Notice::getTitle, keyword)
                           .or()
                           .like(Notice::getContent, keyword));
        }

        if (noticeType != null && !noticeType.trim().isEmpty()) {
            queryWrapper.eq(Notice::getNoticeType, noticeType);
        }

        // 只查询已发布的通知
        queryWrapper.eq(Notice::getStatus, 1);
        queryWrapper.orderByDesc(Notice::getPublishTime);
        queryWrapper.last("LIMIT " + limit);

        // 3. 查询通知
        List<Notice> notices = noticeService.list(queryWrapper);

        // 4. 构建返回数据
        Map<String, Object> data = new HashMap<>();
        data.put("total", notices.size());
        data.put("notices", notices);

        // 5. 生成用户友好的消息
        String userMessage = buildUserMessage(notices, keyword);

        return ToolResult.builder()
                .status("success")
                .data(data)
                .message("通知查询成功，共找到 " + notices.size() + " 条")
                .userMessage(userMessage)
                .build();
    }

    /**
     * 构建用户友好的返回消息
     */
    private String buildUserMessage(List<Notice> notices, String keyword) {
        StringBuilder msg = new StringBuilder();

        if (notices.isEmpty()) {
            msg.append("📢 未找到通知");
            if (keyword != null) {
                msg.append("（关键词：").append(keyword).append("）");
            }
            return msg.toString();
        }

        msg.append("📢 校园通知：\n\n");

        // 显示通知列表
        for (int i = 0; i < notices.size(); i++) {
            Notice notice = notices.get(i);
            msg.append(String.format("%d. 【%s】%s\n",
                    i + 1,
                    notice.getNoticeType() != null ? notice.getNoticeType() : "通知",
                    notice.getTitle() != null ? notice.getTitle() : "无标题"));

            // 显示部分内容
            if (notice.getContent() != null && !notice.getContent().isEmpty()) {
                String content = notice.getContent();
                if (content.length() > 80) {
                    content = content.substring(0, 80) + "...";
                }
                msg.append("   ").append(content).append("\n");
            }

            if (notice.getPublishTime() != null) {
                msg.append("   📅 ").append(notice.getPublishTime()).append("\n");
            }

            msg.append("\n");
        }

        msg.append("💡 提示：显示最近 ").append(notices.size()).append(" 条通知");

        return msg.toString();
    }

    @Override
    public String getCategory() {
        return "notice";
    }

    @Override
    public boolean isSensitive() {
        return false; // 查询不敏感
    }

    @Override
    public String[] getRequiredPermissions() {
        return new String[]{"notice:notice:query"};
    }
}
