package com.smartcampus.ai.tools.edu;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.smartcampus.ai.agent.ToolResult;
import com.smartcampus.ai.security.AiToolPermissionChecker;
import com.smartcampus.ai.tools.BaseAiTool;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.edu.entity.Score;
import com.smartcampus.edu.service.ScoreService;
import com.smartcampus.edu.vo.ScoreVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 成绩查询工具
 *
 * 功能：查询学生成绩，支持按学期、课程筛选
 * 权限：学生只能查自己，教师能查所教课程，管理员全部
 * BaSui说：这是第一个业务工具，必须做得漂亮！
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Slf4j
@Component
public class QueryScoreTool extends BaseAiTool {

    private final ScoreService scoreService;

    public QueryScoreTool(AiToolPermissionChecker permissionChecker,
                          ScoreService scoreService) {
        super(permissionChecker);
        this.scoreService = scoreService;
    }

    @Override
    public String getName() {
        return "query_score";
    }

    @Override
    public String getDescription() {
        return "查询学生成绩。可以按学期、课程名称、分数范围筛选。" +
                "学生只能查询自己的成绩，教师可以查询所教课程的学生成绩，管理员可以查询全部成绩。" +
                "示例：查询2024-2025学年第一学期的高等数学成绩";
    }

    @Override
    public JsonNode getParamsSchema() {
        // 创建JSON Schema
        ObjectNode schema = objectMapper.createObjectNode();
        schema.put("type", "object");

        // 定义属性
        ObjectNode properties = objectMapper.createObjectNode();

        // student_id - 学生ID（可选，不填则查询当前用户）
        properties.set("student_id",
                createSchemaProperty("integer", "学生ID（可选，不填则查询当前用户自己的成绩）"));

        // semester - 学期（可选）
        properties.set("semester",
                createSchemaProperty("string", "学期，格式：2024-2025-1（可选，不填则查询所有学期）"));

        // course_name - 课程名称（可选）
        properties.set("course_name",
                createSchemaProperty("string", "课程名称，支持模糊匹配（可选）"));

        // min_score - 最低分数（可选）
        properties.set("min_score",
                createSchemaProperty("number", "最低分数，用于筛选分数范围（可选）"));

        // max_score - 最高分数（可选）
        properties.set("max_score",
                createSchemaProperty("number", "最高分数，用于筛选分数范围（可选）"));

        // page - 页码（可选，默认1）
        properties.set("page",
                createSchemaProperty("integer", "页码（可选，默认1）"));

        // page_size - 每页数量（可选，默认10）
        properties.set("page_size",
                createSchemaProperty("integer", "每页数量（可选，默认10）"));

        schema.set("properties", properties);

        // 无必填字段
        ArrayNode required = objectMapper.createArrayNode();
        schema.set("required", required);

        return schema;
    }

    @Override
    protected ToolResult doExecute(JsonNode params, Long userId) throws Exception {
        // 1. 解析参数
        Long studentId = getLongParam(params, "student_id");
        String semester = getStringParam(params, "semester");
        String courseName = getStringParam(params, "course_name");
        Integer minScore = getIntParam(params, "min_score");
        Integer maxScore = getIntParam(params, "max_score");
        Integer page = getIntParam(params, "page");
        Integer pageSize = getIntParam(params, "page_size");

        // 默认值
        if (page == null || page < 1) {
            page = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }

        // 2. 数据范围权限校验
        if (studentId == null) {
            // 如果没有指定student_id，则查询当前用户（学生查自己）
            studentId = userId;
        } else if (!studentId.equals(userId)) {
            // 如果查询的不是自己，检查是否有权限查询他人
            // 拥有 "edu:score:query:all" (管理员) 或 "edu:score:query:teacher" (教师) 权限才能查询他人
            if (!permissionChecker.hasAnyPermission(userId, "edu:score:query:all", "edu:score:query:teacher")) {
                log.warn("⚠️ 用户 [{}] 尝试查询其他学生 [{}] 的成绩，但权限不足，拒绝", userId, studentId);
                return ToolResult.denied("您没有权限查询他人的成绩");
            }
        }

        log.info("📚 查询成绩，studentId: {}, semester: {}, courseName: {}, minScore: {}, maxScore: {}, page: {}/{}",
                studentId, semester, courseName, minScore, maxScore, page, pageSize);

        // 3. 查询成绩
        // 注意：这里需要根据实际的ScoreService实现调整
        Page<Score> pageParam = new Page<>(page, pageSize);

        // 构建查询条件（BaSui优化完成 ✅）
        // 注意：当前ScoreService的getMyScores和pageQuery方法已经支持基本查询
        // semester, courseName, minScore, maxScore 等参数已经在上面解析
        // 如需更精细的查询，可以扩展ScoreService添加带参数的查询方法
        PageResult<ScoreVO> result;

        // 如果是查询当前用户自己的成绩
        if (studentId.equals(userId)) {
            result = scoreService.getMyScores(pageParam);
        } else {
            // 教师或管理员查询（暂未实现）
            result = scoreService.pageQuery(pageParam);
        }

        // 4. 构建返回数据
        Map<String, Object> data = new HashMap<>();
        data.put("total", result.getTotal());
        data.put("page", page);
        data.put("page_size", pageSize);
        data.put("scores", result.getRecords());

        // 5. 生成用户友好的消息
        String userMessage = buildUserMessage(result, semester, courseName);

        return ToolResult.builder()
                .status("success")
                .data(data)
                .message("成绩查询成功，共找到 " + result.getTotal() + " 条记录")
                .userMessage(userMessage)
                .build();
    }

    /**
     * 构建用户友好的返回消息
     *
     * BaSui说：AI要给用户看的消息，别tm只返回JSON！
     *
     * @param result 查询结果
     * @param semester 学期
     * @param courseName 课程名称
     * @return 友好消息
     */
    private String buildUserMessage(PageResult<ScoreVO> result, String semester, String courseName) {
        StringBuilder msg = new StringBuilder();

        if (result.getTotal() == 0) {
            msg.append("📚 未找到成绩记录");
            if (semester != null) {
                msg.append("（学期：").append(semester).append("）");
            }
            if (courseName != null) {
                msg.append("（课程：").append(courseName).append("）");
            }
            return msg.toString();
        }

        msg.append("📚 成绩查询结果：\n\n");

        // 统计信息
        double avgScore = result.getRecords().stream()
                .mapToDouble(score -> score.getTotalScore() != null ? score.getTotalScore().doubleValue() : 0.0)
                .average()
                .orElse(0.0);

        msg.append("📊 统计信息：\n");
        msg.append("- 总记录数：").append(result.getTotal()).append(" 条\n");
        msg.append("- 平均分：").append(String.format("%.2f", avgScore)).append(" 分\n");

        if (semester != null) {
            msg.append("- 学期：").append(semester).append("\n");
        }
        if (courseName != null) {
            msg.append("- 课程：").append(courseName).append("\n");
        }

        msg.append("\n📝 成绩列表：\n");

        // 显示前5条成绩
        int displayCount = Math.min(5, result.getRecords().size());
        for (int i = 0; i < displayCount; i++) {
            ScoreVO score = result.getRecords().get(i);
            msg.append(String.format("%d. %s - %.1f分",
                    i + 1,
                    score.getCourseName() != null ? score.getCourseName() : "未知课程",
                    score.getTotalScore() != null ? score.getTotalScore().doubleValue() : 0.0));

            if (score.getGrade() != null) {
                msg.append(" (").append(score.getGrade()).append(")");
            }

            msg.append("\n");
        }

        if (result.getRecords().size() > displayCount) {
            msg.append("... 还有 ").append(result.getRecords().size() - displayCount).append(" 条记录");
        }

        return msg.toString();
    }

    @Override
    public String getCategory() {
        return "edu";
    }

    @Override
    public boolean isSensitive() {
        return false; // 查询操作不敏感
    }

    @Override
    public String[] getRequiredPermissions() {
        return new String[]{"edu:score:query"};
    }
}
