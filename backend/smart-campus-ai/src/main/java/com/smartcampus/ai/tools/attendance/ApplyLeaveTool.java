package com.smartcampus.ai.tools.attendance;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.smartcampus.ai.agent.ToolResult;
import com.smartcampus.ai.security.AiToolPermissionChecker;
import com.smartcampus.ai.tools.BaseAiTool;
import com.smartcampus.attendance.entity.LeaveRequest;
import com.smartcampus.attendance.service.LeaveRequestService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * 请假申请工具
 *
 * 功能：学生提交请假申请
 * 权限：学生只能为自己申请请假
 * BaSui说：有事请假，别tm旷课！
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Slf4j
@Component
public class ApplyLeaveTool extends BaseAiTool {

    private final LeaveRequestService leaveRequestService;

    public ApplyLeaveTool(AiToolPermissionChecker permissionChecker,
                          LeaveRequestService leaveRequestService) {
        super(permissionChecker);
        this.leaveRequestService = leaveRequestService;
    }

    @Override
    public String getName() {
        return "apply_leave";
    }

    @Override
    public String getDescription() {
        return "学生提交请假申请。需要提供请假原因、开始日期、结束日期。" +
                "请假申请提交后需要等待辅导员或教师审批。" +
                "示例：帮我申请明天的病假";
    }

    @Override
    public JsonNode getParamsSchema() {
        ObjectNode schema = objectMapper.createObjectNode();
        schema.put("type", "object");

        ObjectNode properties = objectMapper.createObjectNode();

        // start_date - 开始日期（必填）
        properties.set("start_date",
                createSchemaProperty("string", "请假开始日期，格式：YYYY-MM-DD（必填）"));

        // end_date - 结束日期（必填）
        properties.set("end_date",
                createSchemaProperty("string", "请假结束日期，格式：YYYY-MM-DD（必填）"));

        // reason - 请假原因（必填）
        properties.set("reason",
                createSchemaProperty("string", "请假原因（必填）"));

        // leave_type - 请假类型（可选）
        properties.set("leave_type",
                createEnumProperty("string", "请假类型（可选）",
                        "病假", "事假", "其他"));

        schema.set("properties", properties);

        // 必填字段
        ArrayNode required = objectMapper.createArrayNode();
        required.add("start_date");
        required.add("end_date");
        required.add("reason");
        schema.set("required", required);

        return schema;
    }

    @Override
    protected ToolResult validateParams(JsonNode params) {
        return checkRequiredParams(params, "start_date", "end_date", "reason");
    }

    @Override
    protected ToolResult doExecute(JsonNode params, Long userId) throws Exception {
        // 1. 解析参数
        String startDateStr = getStringParam(params, "start_date");
        String endDateStr = getStringParam(params, "end_date");
        String reason = getStringParam(params, "reason");
        String leaveType = getStringParam(params, "leave_type");

        // 默认请假类型
        if (leaveType == null || leaveType.trim().isEmpty()) {
            leaveType = "事假";
        }

        log.info("📝 申请请假，userId: {}, startDate: {}, endDate: {}, type: {}, reason: {}",
                userId, startDateStr, endDateStr, leaveType, reason);

        // 2. 解析日期
        LocalDate startDate = LocalDate.parse(startDateStr);
        LocalDate endDate = LocalDate.parse(endDateStr);

        // 3. 校验日期
        if (endDate.isBefore(startDate)) {
            return ToolResult.failed("结束日期不能早于开始日期");
        }

        // 4. 计算请假天数
        long days = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;

        if (days > 30) {
            return ToolResult.failed("请假天数不能超过30天");
        }

        // 5. 创建请假申请
        LeaveRequest leaveRequest = new LeaveRequest();
        leaveRequest.setStudentId(userId);
        leaveRequest.setStartTime(startDate.atStartOfDay());
        leaveRequest.setEndTime(endDate.atTime(23, 59, 59));
        leaveRequest.setReason(reason);
        leaveRequest.setLeaveType(leaveType);
        leaveRequest.setStatus("PENDING"); // 待审批

        // 保存申请
        boolean success = leaveRequestService.save(leaveRequest);

        if (!success) {
            return ToolResult.failed("请假申请提交失败，请稍后重试");
        }

        // 6. 构建返回数据
        Map<String, Object> data = new HashMap<>();
        data.put("request_id", leaveRequest.getId());
        data.put("student_id", userId);
        data.put("start_date", startDate.toString());
        data.put("end_date", endDate.toString());
        data.put("days", days);
        data.put("leave_type", leaveType);
        data.put("status", "待审批");

        // 7. 生成用户友好的消息
        String userMessage = buildUserMessage(leaveRequest, days);

        return ToolResult.builder()
                .status("success")
                .data(data)
                .message("请假申请提交成功，申请ID: " + leaveRequest.getId())
                .userMessage(userMessage)
                .build();
    }

    /**
     * 构建用户友好的返回消息
     */
    private String buildUserMessage(LeaveRequest request, long days) {
        StringBuilder msg = new StringBuilder();

        msg.append("✅ 请假申请提交成功！\n\n");
        msg.append("📋 申请信息：\n");
        msg.append("- 请假类型：").append(request.getLeaveType()).append("\n");
        msg.append("- 开始日期：").append(request.getStartTime().toLocalDate()).append("\n");
        msg.append("- 结束日期：").append(request.getEndTime().toLocalDate()).append("\n");
        msg.append("- 请假天数：").append(days).append(" 天\n");
        msg.append("- 请假原因：").append(request.getReason()).append("\n");
        msg.append("- 审批状态：待审批\n");

        msg.append("\n💡 提示：请假申请已提交，请等待辅导员或教师审批。");

        return msg.toString();
    }

    @Override
    public String getCategory() {
        return "attendance";
    }

    @Override
    public boolean isSensitive() {
        return false; // 请假申请不是特别敏感
    }

    @Override
    public String[] getRequiredPermissions() {
        return new String[]{"attendance:leave:create"};
    }
}
