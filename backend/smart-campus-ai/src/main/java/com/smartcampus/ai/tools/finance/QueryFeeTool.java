package com.smartcampus.ai.tools.finance;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.smartcampus.ai.agent.ToolResult;
import com.smartcampus.ai.security.AiToolPermissionChecker;
import com.smartcampus.ai.tools.BaseAiTool;
import com.smartcampus.finance.service.StudentFeeService;
import com.smartcampus.finance.vo.StudentFeeVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 学费查询工具
 *
 * 功能：查询学生学费缴费情况
 * 权限：学生只能查自己的学费
 * BaSui强调：学费这事儿很敏感，权限必须严格！
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Slf4j
@Component
public class QueryFeeTool extends BaseAiTool {

    private final StudentFeeService studentFeeService;

    public QueryFeeTool(AiToolPermissionChecker permissionChecker,
                       StudentFeeService studentFeeService) {
        super(permissionChecker);
        this.studentFeeService = studentFeeService;
    }

    @Override
    public String getName() {
        return "query_fee";
    }

    @Override
    public String getDescription() {
        return "查询学生学费缴费情况，包括应缴金额、已缴金额、欠费金额等。" +
                "学生只能查询自己的学费信息。" +
                "示例：查询我的学费缴费情况";
    }

    @Override
    public JsonNode getParamsSchema() {
        ObjectNode schema = objectMapper.createObjectNode();
        schema.put("type", "object");

        ObjectNode properties = objectMapper.createObjectNode();

        // student_id - 学生ID（可选，不填则查当前用户）
        properties.set("student_id",
                createSchemaProperty("integer", "学生ID（可选，不填则查询自己的学费）"));

        // academic_year - 学年（可选）
        properties.set("academic_year",
                createSchemaProperty("string", "学年，格式：2024-2025（可选）"));

        // status - 缴费状态（可选）
        properties.set("status",
                createEnumProperty("string", "缴费状态（可选）",
                        "未缴费", "部分缴费", "已缴费"));

        schema.set("properties", properties);

        ArrayNode required = objectMapper.createArrayNode();
        schema.set("required", required);

        return schema;
    }

    @Override
    protected ToolResult doExecute(JsonNode params, Long userId) throws Exception {
        // 1. 解析参数
        Long studentId = getLongParam(params, "student_id");
        String academicYear = getStringParam(params, "academic_year");
        String status = getStringParam(params, "status");

        // 默认查询当前用户
        if (studentId == null) {
            studentId = userId;
        }

        log.info("💰 查询学费，studentId: {}, academicYear: {}, status: {}",
                studentId, academicYear, status);

        // 2. 数据范围权限校验（学生只能查自己）
        if (!studentId.equals(userId)) {
            // 检查是否为财务人员或管理员（拥有查询所有学生学费的权限）
            boolean hasAllQueryPermission = permissionChecker.hasPermission(userId, "finance:fee:query:all");

            if (!hasAllQueryPermission) {
                log.warn("⚠️ 用户 [{}] 尝试查询其他学生 [{}] 的学费，拒绝（缺少finance:fee:query:all权限）",
                        userId, studentId);
                return ToolResult.denied("您只能查询自己的学费信息。如需查询其他学生学费，请联系管理员申请权限。");
            }

            log.info("✅ 用户 [{}] 拥有finance:fee:query:all权限，允许查询学生 [{}] 的学费", userId, studentId);
        }

        // 3. 解析缴费状态参数
        Integer paymentStatus = null;
        if (status != null && !status.trim().isEmpty()) {
            try {
                paymentStatus = Integer.parseInt(status);
            } catch (NumberFormatException e) {
                log.warn("⚠️ 缴费状态参数无效: {}", status);
                return ToolResult.error("缴费状态参数无效，应为 0-未缴费、1-部分缴费、2-已缴清");
            }
        }

        // 4. 调用Service查询学费记录
        List<StudentFeeVO> feeVOs = studentFeeService.listByConditions(studentId, academicYear, paymentStatus);

        log.info("💰 查询到 {} 条学费记录", feeVOs.size());

        // 5. 计算统计信息
        BigDecimal totalAmount = feeVOs.stream()
                .map(fee -> fee.getTotalAmount() != null ? fee.getTotalAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal paidAmount = feeVOs.stream()
                .map(fee -> fee.getPaidAmount() != null ? fee.getPaidAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal unpaidAmount = totalAmount.subtract(paidAmount);

        // 6. 构建返回数据
        Map<String, Object> data = new HashMap<>();
        data.put("total_count", feeVOs.size());
        data.put("total_amount", totalAmount);
        data.put("paid_amount", paidAmount);
        data.put("unpaid_amount", unpaidAmount);
        data.put("fees", feeVOs);

        // 7. 生成用户友好的消息
        String userMessage = buildUserMessage(feeVOs, totalAmount, paidAmount, unpaidAmount);

        return ToolResult.builder()
                .status("success")
                .data(data)
                .message("学费查询成功，共 " + feeVOs.size() + " 条记录")
                .userMessage(userMessage)
                .build();
    }

    /**
     * 构建用户友好的返回消息
     */
    private String buildUserMessage(List<StudentFeeVO> fees,
                                    BigDecimal totalAmount,
                                    BigDecimal paidAmount,
                                    BigDecimal unpaidAmount) {
        StringBuilder msg = new StringBuilder();

        if (fees.isEmpty()) {
            msg.append("💰 未找到学费记录");
            return msg.toString();
        }

        msg.append("💰 学费缴费情况：\n\n");

        // 统计信息
        msg.append("📊 汇总信息：\n");
        msg.append("- 应缴总额：").append(totalAmount).append(" 元\n");
        msg.append("- 已缴金额：").append(paidAmount).append(" 元\n");
        msg.append("- 欠费金额：").append(unpaidAmount).append(" 元\n");

        if (unpaidAmount.compareTo(BigDecimal.ZERO) > 0) {
            msg.append("\n⚠️ 您还有 ").append(unpaidAmount).append(" 元学费未缴清！\n");
        } else {
            msg.append("\n✅ 您的学费已全部缴清！\n");
        }

        msg.append("\n📝 学费明细：\n");

        // 显示学费明细
        for (int i = 0; i < fees.size(); i++) {
            StudentFeeVO fee = fees.get(i);
            msg.append(String.format("%d. %s学年\n",
                    i + 1,
                    fee.getAcademicYear() != null ? fee.getAcademicYear() : "未知学年"));

            msg.append("   - 应缴：").append(fee.getTotalAmount()).append(" 元\n");
            msg.append("   - 已缴：").append(fee.getPaidAmount()).append(" 元\n");
            String statusText = fee.getPaymentStatus() != null ?
                    (fee.getPaymentStatus() == 0 ? "未缴费" : fee.getPaymentStatus() == 1 ? "部分缴费" : "已缴清") : "未知";
            msg.append("   - 状态：").append(statusText).append("\n");

            if (fee.getDueDate() != null) {
                msg.append("   - 截止日期：").append(fee.getDueDate()).append("\n");
            }

            msg.append("\n");
        }

        // 温馨提示
        if (unpaidAmount.compareTo(BigDecimal.ZERO) > 0) {
            msg.append("💡 提示：请尽快缴纳欠费，以免影响学业和毕业！");
        }

        return msg.toString();
    }

    @Override
    public String getCategory() {
        return "finance";
    }

    @Override
    public boolean isSensitive() {
        return false; // 查询不敏感，缴费才敏感
    }

    @Override
    public String[] getRequiredPermissions() {
        return new String[]{"finance:fee:query"};
    }
}
