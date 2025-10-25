package com.smartcampus.ai.tools.attendance;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.smartcampus.ai.agent.ToolResult;
import com.smartcampus.ai.security.AiToolPermissionChecker;
import com.smartcampus.ai.tools.BaseAiTool;
import com.smartcampus.attendance.entity.Attendance;
import com.smartcampus.attendance.entity.SignCode;
import com.smartcampus.attendance.service.AttendanceService;
import com.smartcampus.attendance.service.SignCodeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 签到工具
 *
 * 功能：学生签到考勤
 * 权限：学生只能为自己签到
 * BaSui说：签到得及时，别tm迟到了！
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Slf4j
@Component
public class CheckInTool extends BaseAiTool {

    private final AttendanceService attendanceService;
    private final SignCodeService signCodeService;

    public CheckInTool(AiToolPermissionChecker permissionChecker,
                       AttendanceService attendanceService,
                       SignCodeService signCodeService) {
        super(permissionChecker);
        this.attendanceService = attendanceService;
        this.signCodeService = signCodeService;
    }

    @Override
    public String getName() {
        return "check_in";
    }

    @Override
    public String getDescription() {
        return "学生签到考勤。需要提供签到码。" +
                "系统会自动判断是否迟到，记录签到时间。" +
                "示例：帮我签到，签到码是123456";
    }

    @Override
    public JsonNode getParamsSchema() {
        ObjectNode schema = objectMapper.createObjectNode();
        schema.put("type", "object");

        ObjectNode properties = objectMapper.createObjectNode();

        // check_code - 签到码（必填）
        properties.set("check_code",
                createSchemaProperty("string", "签到码（必填）"));

        // location - 签到位置（可选）
        properties.set("location",
                createSchemaProperty("string", "签到位置（可选）"));

        schema.set("properties", properties);

        // 必填字段
        ArrayNode required = objectMapper.createArrayNode();
        required.add("check_code");
        schema.set("required", required);

        return schema;
    }

    @Override
    protected ToolResult validateParams(JsonNode params) {
        return checkRequiredParams(params, "check_code");
    }

    @Override
    protected ToolResult doExecute(JsonNode params, Long userId) throws Exception {
        // 1. 解析参数
        String checkCode = getStringParam(params, "check_code");
        String location = getStringParam(params, "location");

        log.info("✅ 学生签到，userId: {}, checkCode: {}, location: {}",
                userId, checkCode, location);

        // 2. 验证签到码（BaSui优化完成 ✅）
        SignCode signCode = signCodeService.validateSignCode(null, checkCode);
        if (signCode == null || !signCode.getIsActive()) {
            log.warn("⚠️ 签到码无效或已过期，checkCode: {}", checkCode);
            return ToolResult.failed("签到码无效或已过期，请联系老师重新发起签到");
        }

        log.info("✅ 签到码验证通过，courseId: {}, courseName: {}", signCode.getCourseId(), signCode.getCourseName());

        // 3. 检查是否已签到（BaSui优化完成 ✅）
        LambdaQueryWrapper<Attendance> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Attendance::getStudentId, userId);
        queryWrapper.eq(Attendance::getAttendanceDate, LocalDate.now());
        queryWrapper.eq(Attendance::getCourseId, signCode.getCourseId());

        long count = attendanceService.count(queryWrapper);
        if (count > 0) {
            log.warn("⚠️ 学生 [{}] 今天已签到过，courseId: {}", userId, signCode.getCourseId());
            return ToolResult.failed("您今天已经签到过这门课程了，请勿重复签到");
        }

        log.info("✅ 重复签到检查通过，开始创建考勤记录");

        // 4. 判断是否迟到（BaSui优化完成 ✅）
        LocalDateTime now = LocalDateTime.now();
        String status = "正常";

        // 根据签到码的有效开始时间判断是否迟到（超过5分钟算迟到）
        if (signCode.getValidStartTime() != null && now.isAfter(signCode.getValidStartTime().plusMinutes(5))) {
            status = "迟到";
            log.info("⚠️ 学生 [{}] 迟到了，当前时间: {}, 开始时间: {}", userId, now, signCode.getValidStartTime());
        } else {
            log.info("✅ 学生 [{}] 按时签到", userId);
        }

        // 5. 创建考勤记录
        Attendance record = new Attendance();
        record.setStudentId(userId);
        record.setCourseId(signCode.getCourseId());
        record.setAttendanceDate(LocalDate.now());
        record.setCheckInTime(now);
        record.setAttendanceStatus(status);
        record.setCheckInLocation(location);
        record.setRemark("通过AI助手签到");

        // 保存记录
        boolean success = attendanceService.save(record);

        if (!success) {
            return ToolResult.failed("签到失败，请稍后重试");
        }

        // 6. 构建返回数据
        Map<String, Object> data = new HashMap<>();
        data.put("record_id", record.getId());
        data.put("student_id", userId);
        data.put("check_in_time", now.toString());
        data.put("status", status);

        // 7. 生成用户友好的消息
        String userMessage = buildUserMessage(status, now);

        return ToolResult.builder()
                .status("success")
                .data(data)
                .message("签到成功，状态: " + status)
                .userMessage(userMessage)
                .build();
    }

    /**
     * 构建用户友好的返回消息
     */
    private String buildUserMessage(String status, LocalDateTime checkInTime) {
        StringBuilder msg = new StringBuilder();

        msg.append("✅ 签到成功！\n\n");
        msg.append("📋 签到信息：\n");
        msg.append("- 签到时间：").append(checkInTime.toString()).append("\n");
        msg.append("- 签到状态：").append(status).append("\n");

        if ("迟到".equals(status)) {
            msg.append("\n⚠️ 提示：您迟到了，请下次准时签到！");
        } else {
            msg.append("\n💯 棒棒哒！您按时签到了！");
        }

        return msg.toString();
    }

    @Override
    public String getCategory() {
        return "attendance";
    }

    @Override
    public boolean isSensitive() {
        return false; // 签到不是敏感操作
    }

    @Override
    public String[] getRequiredPermissions() {
        return new String[]{"attendance:record:create"};
    }
}
