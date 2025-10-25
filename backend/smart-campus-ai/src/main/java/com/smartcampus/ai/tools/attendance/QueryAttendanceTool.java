package com.smartcampus.ai.tools.attendance;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.smartcampus.ai.agent.ToolResult;
import com.smartcampus.ai.security.AiToolPermissionChecker;
import com.smartcampus.ai.tools.BaseAiTool;
import com.smartcampus.attendance.entity.Attendance;
import com.smartcampus.attendance.service.AttendanceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 考勤查询工具
 *
 * 功能：查询学生考勤记录
 * 权限：学生只能查自己的考勤
 * BaSui说：考勤这事儿很重要，迟到早退都得记录！
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Slf4j
@Component
public class QueryAttendanceTool extends BaseAiTool {

    private final AttendanceService attendanceService;

    public QueryAttendanceTool(AiToolPermissionChecker permissionChecker,
                               AttendanceService attendanceService) {
        super(permissionChecker);
        this.attendanceService = attendanceService;
    }

    @Override
    public String getName() {
        return "query_attendance";
    }

    @Override
    public String getDescription() {
        return "查询学生考勤记录，可以按日期范围、课程、考勤状态筛选。" +
                "学生只能查询自己的考勤记录。" +
                "示例：查询本月的考勤情况";
    }

    @Override
    public JsonNode getParamsSchema() {
        ObjectNode schema = objectMapper.createObjectNode();
        schema.put("type", "object");

        ObjectNode properties = objectMapper.createObjectNode();

        // student_id - 学生ID（可选，不填则查当前用户）
        properties.set("student_id",
                createSchemaProperty("integer", "学生ID（可选，不填则查询自己的考勤）"));

        // start_date - 开始日期（可选）
        properties.set("start_date",
                createSchemaProperty("string", "开始日期，格式：YYYY-MM-DD（可选）"));

        // end_date - 结束日期（可选）
        properties.set("end_date",
                createSchemaProperty("string", "结束日期，格式：YYYY-MM-DD（可选）"));

        // status - 考勤状态（可选）
        properties.set("status",
                createEnumProperty("string", "考勤状态（可选）",
                        "正常", "迟到", "早退", "旷课", "请假"));

        schema.set("properties", properties);

        ArrayNode required = objectMapper.createArrayNode();
        schema.set("required", required);

        return schema;
    }

    @Override
    protected ToolResult doExecute(JsonNode params, Long userId) throws Exception {
        // 1. 解析参数
        Long studentId = getLongParam(params, "student_id");
        String startDate = getStringParam(params, "start_date");
        String endDate = getStringParam(params, "end_date");
        String status = getStringParam(params, "status");

        // 默认查询当前用户
        if (studentId == null) {
            studentId = userId;
        }

        log.info("📋 查询考勤，studentId: {}, startDate: {}, endDate: {}, status: {}",
                studentId, startDate, endDate, status);

        // 2. 数据范围权限校验（学生只能查自己）
        if (!studentId.equals(userId)) {
            // 检查是否为教师或管理员（拥有查询所有学生考勤的权限）
            boolean hasAllQueryPermission = permissionChecker.hasPermission(userId, "attendance:query:all");

            if (!hasAllQueryPermission) {
                log.warn("⚠️ 用户 [{}] 尝试查询其他学生 [{}] 的考勤，拒绝（缺少attendance:query:all权限）", userId, studentId);
                return ToolResult.denied("您只能查询自己的考勤记录。教师和管理员如需查询学生考勤，请联系管理员申请权限。");
            }

            log.info("✅ 用户 [{}] 拥有attendance:query:all权限，允许查询学生 [{}] 的考勤", userId, studentId);
        }

        // 3. 构建查询条件
        LambdaQueryWrapper<Attendance> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Attendance::getStudentId, studentId);

        if (startDate != null && !startDate.trim().isEmpty()) {
            queryWrapper.ge(Attendance::getAttendanceDate, LocalDate.parse(startDate));
        }

        if (endDate != null && !endDate.trim().isEmpty()) {
            queryWrapper.le(Attendance::getAttendanceDate, LocalDate.parse(endDate));
        }

        if (status != null && !status.trim().isEmpty()) {
            queryWrapper.eq(Attendance::getAttendanceStatus, status);
        }

        queryWrapper.orderByDesc(Attendance::getAttendanceDate);
        queryWrapper.last("LIMIT 50"); // 限制返回数量

        // 4. 查询考勤记录
        List<Attendance> records = attendanceService.list(queryWrapper);

        // 5. 构建返回数据
        Map<String, Object> data = new HashMap<>();
        data.put("total", records.size());
        data.put("records", records);

        // 6. 统计考勤情况
        Map<String, Long> statistics = records.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        Attendance::getAttendanceStatus,
                        java.util.stream.Collectors.counting()));

        data.put("statistics", statistics);

        // 7. 生成用户友好的消息
        String userMessage = buildUserMessage(records, statistics, startDate, endDate);

        return ToolResult.builder()
                .status("success")
                .data(data)
                .message("考勤查询成功，共找到 " + records.size() + " 条记录")
                .userMessage(userMessage)
                .build();
    }

    /**
     * 构建用户友好的返回消息
     */
    private String buildUserMessage(List<Attendance> records,
                                    Map<String, Long> statistics,
                                    String startDate, String endDate) {
        StringBuilder msg = new StringBuilder();

        if (records.isEmpty()) {
            msg.append("📋 未找到考勤记录");
            if (startDate != null || endDate != null) {
                msg.append("（日期范围：")
                   .append(startDate != null ? startDate : "不限")
                   .append(" ~ ")
                   .append(endDate != null ? endDate : "不限")
                   .append("）");
            }
            return msg.toString();
        }

        msg.append("📋 考勤查询结果：\n\n");

        // 统计信息
        msg.append("📊 统计信息：\n");
        msg.append("- 总记录数：").append(records.size()).append(" 条\n");
        statistics.forEach((status, count) ->
                msg.append("- ").append(status).append("：").append(count).append(" 次\n"));

        // 计算出勤率
        long normalCount = statistics.getOrDefault("正常", 0L);
        double attendanceRate = records.isEmpty() ? 0.0 :
                (normalCount * 100.0 / records.size());
        msg.append("- 出勤率：").append(String.format("%.1f%%", attendanceRate)).append("\n");

        msg.append("\n📝 近期考勤记录：\n");

        // 显示前10条记录
        int displayCount = Math.min(10, records.size());
        for (int i = 0; i < displayCount; i++) {
            Attendance record = records.get(i);
            msg.append(String.format("%d. %s - %s",
                    i + 1,
                    record.getAttendanceDate() != null ? record.getAttendanceDate().toString() : "未知日期",
                    record.getAttendanceStatus() != null ? record.getAttendanceStatus() : "未知状态"));

            if (record.getRemark() != null && !record.getRemark().isEmpty()) {
                msg.append(" (").append(record.getRemark()).append(")");
            }

            msg.append("\n");
        }

        if (records.size() > displayCount) {
            msg.append("... 还有 ").append(records.size() - displayCount).append(" 条记录\n");
        }

        // 温馨提示
        if (statistics.getOrDefault("旷课", 0L) > 0) {
            msg.append("\n⚠️ 提示：您有旷课记录，请注意按时上课！");
        }

        return msg.toString();
    }

    @Override
    public String getCategory() {
        return "attendance";
    }

    @Override
    public boolean isSensitive() {
        return false; // 查询操作不敏感
    }

    @Override
    public String[] getRequiredPermissions() {
        return new String[]{"attendance:record:query"};
    }
}
