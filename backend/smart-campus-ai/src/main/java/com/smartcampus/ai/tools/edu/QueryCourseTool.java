package com.smartcampus.ai.tools.edu;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.smartcampus.ai.agent.ToolResult;
import com.smartcampus.ai.security.AiToolPermissionChecker;
import com.smartcampus.ai.tools.BaseAiTool;
import com.smartcampus.edu.entity.Course;
import com.smartcampus.edu.service.CourseService;
import com.smartcampus.edu.service.TeacherService;
import com.smartcampus.edu.vo.TeacherVO;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 课程查询工具
 *
 * 功能：查询课程信息，包括课程名称、学分、课时、教师等
 * 权限：所有登录用户都可以查询课程
 * BaSui说：这是选课的第一步，得知道有哪些课！
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Slf4j
@Component
public class QueryCourseTool extends BaseAiTool {

    private final CourseService courseService;
    private final TeacherService teacherService;
    private final UserService userService;

    public QueryCourseTool(AiToolPermissionChecker permissionChecker,
                           CourseService courseService,
                           TeacherService teacherService,
                           UserService userService) {
        super(permissionChecker);
        this.courseService = courseService;
        this.teacherService = teacherService;
        this.userService = userService;
    }

    @Override
    public String getName() {
        return "query_course";
    }

    @Override
    public String getDescription() {
        return "查询课程信息，可以按课程名称、课程代码、学期筛选。" +
                "返回课程的详细信息，包括课程名称、学分、课时、任课教师、上课时间等。" +
                "示例：查询数据结构课程信息";
    }

    @Override
    public JsonNode getParamsSchema() {
        ObjectNode schema = objectMapper.createObjectNode();
        schema.put("type", "object");

        ObjectNode properties = objectMapper.createObjectNode();

        // course_name - 课程名称（可选）
        properties.set("course_name",
                createSchemaProperty("string", "课程名称，支持模糊匹配（可选）"));

        // course_code - 课程代码（可选）
        properties.set("course_code",
                createSchemaProperty("string", "课程代码，精确匹配（可选）"));

        // semester - 学期（可选）
        properties.set("semester",
                createSchemaProperty("string", "学期，格式：2024-2025-1（可选）"));

        // teacher_name - 教师姓名（可选）
        properties.set("teacher_name",
                createSchemaProperty("string", "任课教师姓名（可选）"));

        schema.set("properties", properties);

        // 无必填字段
        ArrayNode required = objectMapper.createArrayNode();
        schema.set("required", required);

        return schema;
    }

    @Override
    protected ToolResult doExecute(JsonNode params, Long userId) throws Exception {
        // 1. 解析参数
        String courseName = getStringParam(params, "course_name");
        String courseCode = getStringParam(params, "course_code");
        String semester = getStringParam(params, "semester");
        String teacherName = getStringParam(params, "teacher_name");

        log.info("📚 查询课程，courseName: {}, courseCode: {}, semester: {}, teacher: {}",
                courseName, courseCode, semester, teacherName);

        // 2. 构建查询条件
        LambdaQueryWrapper<Course> queryWrapper = new LambdaQueryWrapper<>();

        if (courseName != null && !courseName.trim().isEmpty()) {
            queryWrapper.like(Course::getCourseName, courseName);
        }

        if (courseCode != null && !courseCode.trim().isEmpty()) {
            queryWrapper.eq(Course::getCourseCode, courseCode);
        }

        if (semester != null && !semester.trim().isEmpty()) {
            queryWrapper.eq(Course::getSemester, semester);
        }

        // 教师姓名查询需要关联teacher表（BaSui优化完成 ✅）
        if (teacherName != null && !teacherName.trim().isEmpty()) {
            // 使用UserService分页查询获取匹配的用户（User表存储真实姓名）
            Page<User> userPage = userService.listUsers(1L, 100L, null, teacherName, null);
            List<User> users = userPage.getRecords();

            if (!users.isEmpty()) {
                // 根据userId查询Teacher，获取teacherId
                List<Long> teacherIds = new java.util.ArrayList<>();
                for (User user : users) {
                    TeacherVO teacher = teacherService.getTeacherByUserId(user.getId());
                    if (teacher != null) {
                        teacherIds.add(teacher.getId());
                    }
                }

                if (!teacherIds.isEmpty()) {
                    queryWrapper.in(Course::getTeacherId, teacherIds);
                    log.info("✅ 根据教师姓名 [{}] 查询到 {} 个教师", teacherName, teacherIds.size());
                } else {
                    log.warn("⚠️ 未找到教师姓名包含 [{}] 的教师记录", teacherName);
                    queryWrapper.eq(Course::getId, -1L);
                }
            } else {
                log.warn("⚠️ 未找到姓名包含 [{}] 的用户", teacherName);
                queryWrapper.eq(Course::getId, -1L);
            }
        }

        // 限制返回数量（防止返回过多数据）
        queryWrapper.last("LIMIT 20");

        // 3. 查询课程
        List<Course> courses = courseService.list(queryWrapper);

        // 4. 构建返回数据
        Map<String, Object> data = new HashMap<>();
        data.put("total", courses.size());
        data.put("courses", courses);

        // 5. 生成用户友好的消息
        String userMessage = buildUserMessage(courses, courseName);

        return ToolResult.builder()
                .status("success")
                .data(data)
                .message("课程查询成功，共找到 " + courses.size() + " 门课程")
                .userMessage(userMessage)
                .build();
    }

    /**
     * 构建用户友好的返回消息
     *
     * @param courses 课程列表
     * @param courseName 查询的课程名称
     * @return 友好消息
     */
    private String buildUserMessage(List<Course> courses, String courseName) {
        StringBuilder msg = new StringBuilder();

        if (courses.isEmpty()) {
            msg.append("📚 未找到课程");
            if (courseName != null) {
                msg.append("（课程名：").append(courseName).append("）");
            }
            return msg.toString();
        }

        msg.append("📚 课程查询结果：\n\n");
        msg.append("共找到 ").append(courses.size()).append(" 门课程：\n\n");

        // 显示课程列表
        for (int i = 0; i < courses.size(); i++) {
            Course course = courses.get(i);
            msg.append(String.format("%d. 【%s】%s\n",
                    i + 1,
                    course.getCourseCode() != null ? course.getCourseCode() : "未知代码",
                    course.getCourseName() != null ? course.getCourseName() : "未知课程"));

            msg.append("   - 学分：").append(course.getCredit() != null ? course.getCredit() : "未知").append("\n");
            msg.append("   - 课时：").append(course.getTotalHours() != null ? course.getTotalHours() : "未知").append("\n");

            if (course.getSemester() != null) {
                msg.append("   - 学期：").append(course.getSemester()).append("\n");
            }

            if (course.getDescription() != null && !course.getDescription().isEmpty()) {
                String desc = course.getDescription();
                if (desc.length() > 50) {
                    desc = desc.substring(0, 50) + "...";
                }
                msg.append("   - 简介：").append(desc).append("\n");
            }

            msg.append("\n");
        }

        if (courses.size() >= 20) {
            msg.append("💡 提示：结果已达到上限（20门），如需查看更多，请使用更精确的筛选条件");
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
        return new String[]{"edu:course:query"};
    }
}
