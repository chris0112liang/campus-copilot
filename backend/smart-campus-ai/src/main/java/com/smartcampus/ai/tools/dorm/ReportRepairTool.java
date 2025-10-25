package com.smartcampus.ai.tools.dorm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.smartcampus.ai.agent.ToolResult;
import com.smartcampus.ai.security.AiToolPermissionChecker;
import com.smartcampus.ai.tools.BaseAiTool;
import com.smartcampus.dorm.entity.DormRepair;
import com.smartcampus.dorm.service.DormRepairService;
import com.smartcampus.dorm.service.DormAssignmentService;
import com.smartcampus.dorm.vo.DormAssignmentVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 宿舍报修工具
 *
 * 功能：提交宿舍报修申请
 * 权限：学生只能为自己的宿舍报修
 * BaSui说：宿舍坏了赶紧报修，别tm拖着！
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Slf4j
@Component
public class ReportRepairTool extends BaseAiTool {

    private final DormRepairService dormRepairService;
    private final DormAssignmentService dormAssignmentService;

    public ReportRepairTool(AiToolPermissionChecker permissionChecker,
                           DormRepairService dormRepairService,
                           DormAssignmentService dormAssignmentService) {
        super(permissionChecker);
        this.dormRepairService = dormRepairService;
        this.dormAssignmentService = dormAssignmentService;
    }

    @Override
    public String getName() {
        return "report_repair";
    }

    @Override
    public String getDescription() {
        return "提交宿舍报修申请。需要提供报修内容、报修类型等信息。" +
                "报修提交后，宿管会尽快安排维修。" +
                "示例：宿舍的灯坏了，帮我报修";
    }

    @Override
    public JsonNode getParamsSchema() {
        ObjectNode schema = objectMapper.createObjectNode();
        schema.put("type", "object");

        ObjectNode properties = objectMapper.createObjectNode();

        // room_id - 房间ID（必填）
        properties.set("room_id",
                createSchemaProperty("integer", "房间ID（必填）"));

        // repair_type - 报修类型（必填）
        properties.set("repair_type",
                createEnumProperty("string", "报修类型（必填）",
                        "水电", "家具", "门窗", "网络", "其他"));

        // description - 报修描述（必填）
        properties.set("description",
                createSchemaProperty("string", "报修问题描述（必填）"));

        // urgency - 紧急程度（可选）
        properties.set("urgency",
                createEnumProperty("string", "紧急程度（可选）",
                        "一般", "紧急", "非常紧急"));

        schema.set("properties", properties);

        // 必填字段
        ArrayNode required = objectMapper.createArrayNode();
        required.add("room_id");
        required.add("repair_type");
        required.add("description");
        schema.set("required", required);

        return schema;
    }

    @Override
    protected ToolResult validateParams(JsonNode params) {
        return checkRequiredParams(params, "room_id", "repair_type", "description");
    }

    @Override
    protected ToolResult doExecute(JsonNode params, Long userId) throws Exception {
        // 1. 解析参数
        Long roomId = getLongParam(params, "room_id");
        String repairType = getStringParam(params, "repair_type");
        String description = getStringParam(params, "description");
        String urgency = getStringParam(params, "urgency");

        // 默认紧急程度
        if (urgency == null || urgency.trim().isEmpty()) {
            urgency = "一般";
        }

        log.info("🔧 宿舍报修，userId: {}, roomId: {}, type: {}, urgency: {}",
                userId, roomId, repairType, urgency);

        // 2. 校验房间权限（学生只能为自己的宿舍报修）
        DormAssignmentVO currentDorm = dormAssignmentService.getStudentCurrentDorm(userId);

        if (currentDorm == null) {
            log.warn("⚠️ 用户 [{}] 尚未分配宿舍，拒绝报修", userId);
            return ToolResult.denied("您还没有分配宿舍，无法提交报修。请联系宿管老师分配宿舍。");
        }

        if (!currentDorm.getRoomId().equals(roomId)) {
            log.warn("⚠️ 用户 [{}] 尝试为其他房间 [{}] 报修（自己的房间是 [{}]），拒绝",
                    userId, roomId, currentDorm.getRoomId());
            return ToolResult.denied("您只能为自己的宿舍提交报修。您的宿舍房间ID: " + currentDorm.getRoomId());
        }

        log.info("✅ 用户 [{}] 房间权限验证通过，roomId: {}", userId, roomId);

        // 3. 创建报修记录
        DormRepair repair = new DormRepair();
        repair.setRoomId(roomId);
        repair.setStudentId(userId);
        repair.setRepairType(repairType);
        repair.setDescription(description);
        repair.setUrgency(urgency);
        // urgency映射到priority: 一般->1, 紧急->2, 非常紧急->3
        Integer priorityValue;
        switch (urgency) {
            case "非常紧急":
                priorityValue = 3;
                break;
            case "紧急":
                priorityValue = 2;
                break;
            default:
                priorityValue = 1;
                break;
        }
        repair.setPriority(priorityValue);
        repair.setStatus(0); // 待处理

        // 保存报修
        boolean success = dormRepairService.save(repair);

        if (!success) {
            return ToolResult.failed("报修提交失败，请稍后重试");
        }

        // 4. 构建返回数据
        Map<String, Object> data = new HashMap<>();
        data.put("repair_id", repair.getId());
        data.put("room_id", roomId);
        data.put("repair_type", repairType);
        data.put("urgency", urgency);
        data.put("status", "待处理");

        // 5. 生成用户友好的消息
        String userMessage = buildUserMessage(repair);

        return ToolResult.builder()
                .status("success")
                .data(data)
                .message("报修提交成功，报修ID: " + repair.getId())
                .userMessage(userMessage)
                .build();
    }

    /**
     * 构建用户友好的返回消息
     */
    private String buildUserMessage(DormRepair repair) {
        StringBuilder msg = new StringBuilder();

        msg.append("✅ 报修提交成功！\n\n");
        msg.append("🔧 报修信息：\n");
        msg.append("- 报修类型：").append(repair.getRepairType()).append("\n");
        msg.append("- 问题描述：").append(repair.getDescription()).append("\n");
        msg.append("- 紧急程度：").append(repair.getUrgency()).append("\n");
        msg.append("- 处理状态：待处理\n");

        msg.append("\n💡 提示：报修已提交，宿管会尽快安排维修，请保持手机畅通。");

        if ("非常紧急".equals(repair.getUrgency())) {
            msg.append("\n⚠️ 您标记为非常紧急，我们会优先处理！");
        }

        return msg.toString();
    }

    @Override
    public String getCategory() {
        return "dorm";
    }

    @Override
    public boolean isSensitive() {
        return false; // 报修不是特别敏感
    }

    @Override
    public String[] getRequiredPermissions() {
        return new String[]{"dorm:repair:create"};
    }
}
