package com.smartcampus.ai.tools.dorm;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.smartcampus.ai.agent.ToolResult;
import com.smartcampus.ai.security.AiToolPermissionChecker;
import com.smartcampus.ai.tools.BaseAiTool;
import com.smartcampus.dorm.entity.DormAssignment;
import com.smartcampus.dorm.entity.DormRoom;
import com.smartcampus.dorm.service.DormAssignmentService;
import com.smartcampus.dorm.service.DormRoomService;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 宿舍查询工具
 *
 * 功能：查询学生宿舍分配信息
 * 权限：学生只能查自己的宿舍
 * BaSui说：宿舍信息也要保密，别tm泄露了！
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Slf4j
@Component
public class QueryDormTool extends BaseAiTool {

    private final DormAssignmentService dormAssignmentService;
    private final DormRoomService dormRoomService;
    private final UserService userService;

    public QueryDormTool(AiToolPermissionChecker permissionChecker,
                        DormAssignmentService dormAssignmentService,
                        DormRoomService dormRoomService,
                        UserService userService) {
        super(permissionChecker);
        this.dormAssignmentService = dormAssignmentService;
        this.dormRoomService = dormRoomService;
        this.userService = userService;
    }

    @Override
    public String getName() {
        return "query_dorm";
    }

    @Override
    public String getDescription() {
        return "查询学生宿舍分配信息，包括宿舍楼、房间号、床位号、室友信息等。" +
                "学生只能查询自己的宿舍信息。" +
                "示例：查询我的宿舍信息";
    }

    @Override
    public JsonNode getParamsSchema() {
        ObjectNode schema = objectMapper.createObjectNode();
        schema.put("type", "object");

        ObjectNode properties = objectMapper.createObjectNode();

        // student_id - 学生ID（可选）
        properties.set("student_id",
                createSchemaProperty("integer", "学生ID（可选，不填则查询自己）"));

        schema.set("properties", properties);

        ArrayNode required = objectMapper.createArrayNode();
        schema.set("required", required);

        return schema;
    }

    @Override
    protected ToolResult doExecute(JsonNode params, Long userId) throws Exception {
        // 1. 解析参数
        Long studentId = getLongParam(params, "student_id");

        // 默认查询当前用户
        if (studentId == null) {
            studentId = userId;
        }

        log.info("🏠 查询宿舍，studentId: {}", studentId);

        // 2. 数据范围权限校验（学生只能查自己）
        if (!studentId.equals(userId)) {
            // 检查是否为宿管或管理员（拥有查询所有学生宿舍的权限）
            boolean hasAllQueryPermission = permissionChecker.hasPermission(userId, "dorm:assignment:query:all");

            if (!hasAllQueryPermission) {
                log.warn("⚠️ 用户 [{}] 尝试查询其他学生 [{}] 的宿舍，拒绝（缺少dorm:assignment:query:all权限）", userId, studentId);
                return ToolResult.denied("您只能查询自己的宿舍信息。宿管和管理员如需查询学生宿舍，请联系管理员申请权限。");
            }

            log.info("✅ 用户 [{}] 拥有dorm:assignment:query:all权限，允许查询学生 [{}] 的宿舍", userId, studentId);
        }

        // 3. 查询宿舍分配
        LambdaQueryWrapper<DormAssignment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DormAssignment::getStudentId, studentId);
        queryWrapper.orderByDesc(DormAssignment::getCreateTime);

        List<DormAssignment> assignments = dormAssignmentService.list(queryWrapper);

        if (assignments.isEmpty()) {
            return ToolResult.builder()
                    .status("success")
                    .data(null)
                    .message("未找到宿舍分配记录")
                    .userMessage("🏠 您还没有分配宿舍\n\n请联系宿管老师进行宿舍分配。")
                    .build();
        }

        // 4. 获取当前有效的宿舍分配
        DormAssignment currentAssignment = assignments.get(0);

        // 5. 构建返回数据
        Map<String, Object> data = new HashMap<>();
        data.put("assignment", currentAssignment);

        // 查询室友信息（BaSui优化完成 ✅）
        LambdaQueryWrapper<DormAssignment> roommateQuery = new LambdaQueryWrapper<>();
        roommateQuery.eq(DormAssignment::getRoomId, currentAssignment.getRoomId());
        roommateQuery.ne(DormAssignment::getStudentId, studentId);

        List<DormAssignment> roommateAssignments = dormAssignmentService.list(roommateQuery);
        List<User> roommates = new java.util.ArrayList<>();

        for (DormAssignment assignment : roommateAssignments) {
            User roommate = userService.getUserById(assignment.getStudentId());
            if (roommate != null) {
                roommates.add(roommate);
            }
        }

        data.put("roommates", roommates);
        log.info("✅ 查询到 {} 个室友", roommates.size());

        // 6. 生成用户友好的消息
        String userMessage = buildUserMessage(currentAssignment, roommates);

        return ToolResult.builder()
                .status("success")
                .data(data)
                .message("宿舍查询成功")
                .userMessage(userMessage)
                .build();
    }

    /**
     * 构建用户友好的返回消息
     */
    private String buildUserMessage(DormAssignment assignment, List<User> roommates) {
        StringBuilder msg = new StringBuilder();

        msg.append("🏠 您的宿舍信息：\n\n");

        msg.append("📍 宿舍位置：\n");
        // 关联查询宿舍楼、房间信息（BaSui优化完成 ✅）
        DormRoom room = dormRoomService.getById(assignment.getRoomId());
        if (room != null) {
            msg.append("- 宿舍楼：").append(room.getBuildingId() != null ? room.getBuildingId() + "号楼" : "未知").append("\n");
            msg.append("- 房间号：").append(room.getRoomNumber() != null ? room.getRoomNumber() : "未知").append("\n");
        } else {
            msg.append("- 房间ID：").append(assignment.getRoomId()).append("\n");
        }
        msg.append("- 床位号：").append(assignment.getBedNumber() != null ? assignment.getBedNumber() : "未分配").append("\n");

        if (assignment.getCheckInDate() != null) {
            msg.append("\n📅 入住信息：\n");
            msg.append("- 入住日期：").append(assignment.getCheckInDate()).append("\n");
        }

        // 显示室友信息（BaSui优化完成 ✅）
        if (!roommates.isEmpty()) {
            msg.append("\n👥 室友信息：\n");
            for (User roommate : roommates) {
                String name = roommate.getRealName() != null ? roommate.getRealName() : roommate.getUsername();
                msg.append("- ").append(name).append("\n");
            }
        } else {
            msg.append("\n👥 室友信息：暂无室友\n");
        }

        msg.append("\n💡 提示：如需调换宿舍，请联系宿管老师或提交调换申请。");

        return msg.toString();
    }

    @Override
    public String getCategory() {
        return "dorm";
    }

    @Override
    public boolean isSensitive() {
        return false; // 查询不敏感
    }

    @Override
    public String[] getRequiredPermissions() {
        return new String[]{"dorm:assignment:query"};
    }
}
