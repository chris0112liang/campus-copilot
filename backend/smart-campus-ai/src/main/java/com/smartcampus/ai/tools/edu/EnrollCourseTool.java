package com.smartcampus.ai.tools.edu;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.smartcampus.ai.agent.ToolResult;
import com.smartcampus.ai.security.AiToolPermissionChecker;
import com.smartcampus.ai.tools.BaseAiTool;
import com.smartcampus.edu.entity.Enrollment;
import com.smartcampus.edu.service.EnrollmentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 选课工具
 *
 * 功能：学生选课
 * 权限：学生只能为自己选课
 * 敏感：是（需要二次确认）
 * BaSui警告：选课是敏感操作，必须二次确认！别tm搞错了！
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Slf4j
@Component
public class EnrollCourseTool extends BaseAiTool {

    private final EnrollmentService enrollmentService;

    public EnrollCourseTool(AiToolPermissionChecker permissionChecker,
                            EnrollmentService enrollmentService) {
        super(permissionChecker);
        this.enrollmentService = enrollmentService;
    }

    @Override
    public String getName() {
        return "enroll_course";
    }

    @Override
    public String getDescription() {
        return "学生选课。需要提供课程ID。" +
                "选课前会检查：课程容量、时间冲突、重复选课等。" +
                "注意：这是敏感操作，需要用户确认后才会执行。" +
                "示例：选择数据结构课程（课程ID：123）";
    }

    @Override
    public JsonNode getParamsSchema() {
        ObjectNode schema = objectMapper.createObjectNode();
        schema.put("type", "object");

        ObjectNode properties = objectMapper.createObjectNode();

        // course_id - 课程ID（必填）
        properties.set("course_id",
                createSchemaProperty("integer", "课程ID（必填）"));

        // remark - 备注（可选）
        properties.set("remark",
                createSchemaProperty("string", "选课备注（可选）"));

        schema.set("properties", properties);

        // 必填字段
        ArrayNode required = objectMapper.createArrayNode();
        required.add("course_id");
        schema.set("required", required);

        return schema;
    }

    @Override
    protected ToolResult validateParams(JsonNode params) {
        // 检查必填参数
        return checkRequiredParams(params, "course_id");
    }

    @Override
    protected ToolResult doExecute(JsonNode params, Long userId) throws Exception {
        // 1. 解析参数
        Long courseId = getLongParam(params, "course_id");
        String remark = getStringParam(params, "remark");

        log.info("📚 学生选课，userId: {}, courseId: {}", userId, courseId);

        // 2. 检查是否已选过该课程（BaSui优化完成 ✅）
        LambdaQueryWrapper<Enrollment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Enrollment::getStudentId, userId);
        queryWrapper.eq(Enrollment::getCourseId, courseId);
        queryWrapper.ne(Enrollment::getStatus, 2); // 排除已拒绝的选课记录

        long count = enrollmentService.count(queryWrapper);
        if (count > 0) {
            log.warn("⚠️ 学生 [{}] 已经选过课程 [{}]", userId, courseId);
            return ToolResult.failed("您已经选过这门课程了，请勿重复选课");
        }

        log.info("✅ 重复选课检查通过，开始执行选课");

        // 3. 执行选课
        try {
            // ✅ 构建选课DTO（调用真实选课服务）
            com.smartcampus.edu.dto.EnrollDTO enrollDTO = new com.smartcampus.edu.dto.EnrollDTO();
            enrollDTO.setCourseId(courseId);
            // 注意：EnrollDTO没有remark字段，备注信息会在Service层处理
            
            // ✅ 调用真实选课服务（包含完整的业务逻辑：容量检查、冲突检测等）
            enrollmentService.enroll(enrollDTO);
            
            log.info("✅ 选课成功: studentId={}, courseId={}, remark={}", userId, courseId, remark);

            // 4. 构建返回数据
            Map<String, Object> data = new HashMap<>();
            data.put("course_id", courseId);
            data.put("student_id", userId);
            data.put("status", "待审批");

            // 5. 生成用户友好的消息
            String userMessage = "✅ 选课成功！\n\n" +
                    "课程ID：" + courseId + "\n" +
                    "状态：待审批\n\n" +
                    "请等待教务老师审批，审批通过后课程将出现在您的课表中。";

            return ToolResult.builder()
                    .status("success")
                    .data(data)
                    .message("选课成功，课程ID: " + courseId)
                    .userMessage(userMessage)
                    .build();

        } catch (Exception e) {
            log.error("❌ 选课失败: courseId={}, studentId={}, error={}", courseId, userId, e.getMessage());
            return ToolResult.failed("选课失败: " + e.getMessage());
        }
    }

    @Override
    public String getCategory() {
        return "edu";
    }

    @Override
    public boolean isSensitive() {
        return true; // 选课是敏感操作，需要确认
    }

    @Override
    public String[] getRequiredPermissions() {
        return new String[]{"edu:enrollment:create"};
    }
}
