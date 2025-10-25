package com.smartcampus.ai.tools.finance;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.smartcampus.ai.agent.ToolResult;
import com.smartcampus.ai.security.AiToolPermissionChecker;
import com.smartcampus.ai.tools.BaseAiTool;
import com.smartcampus.finance.entity.PaymentRecord;
import com.smartcampus.finance.service.PaymentRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 缴费记录查询工具
 *
 * 功能：查询学生的缴费记录
 * 权限：学生只能查自己的缴费记录
 * BaSui说：缴费记录也是敏感信息，别tm泄露了！
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Slf4j
@Component
public class QueryBillTool extends BaseAiTool {

    private final PaymentRecordService paymentRecordService;

    public QueryBillTool(AiToolPermissionChecker permissionChecker,
                        PaymentRecordService paymentRecordService) {
        super(permissionChecker);
        this.paymentRecordService = paymentRecordService;
    }

    @Override
    public String getName() {
        return "query_bill";
    }

    @Override
    public String getDescription() {
        return "查询学生的缴费记录，包括缴费金额、缴费时间、缴费方式等。" +
                "学生只能查询自己的缴费记录。" +
                "示例：查询我的缴费记录";
    }

    @Override
    public JsonNode getParamsSchema() {
        ObjectNode schema = objectMapper.createObjectNode();
        schema.put("type", "object");

        ObjectNode properties = objectMapper.createObjectNode();

        // student_id - 学生ID（可选）
        properties.set("student_id",
                createSchemaProperty("integer", "学生ID（可选，不填则查询自己）"));

        // start_date - 开始日期（可选）
        properties.set("start_date",
                createSchemaProperty("string", "开始日期，格式：YYYY-MM-DD（可选）"));

        // end_date - 结束日期（可选）
        properties.set("end_date",
                createSchemaProperty("string", "结束日期，格式：YYYY-MM-DD（可选）"));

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

        // 默认查询当前用户
        if (studentId == null) {
            studentId = userId;
        }

        log.info("💳 查询缴费记录，studentId: {}, startDate: {}, endDate: {}",
                studentId, startDate, endDate);

        // 2. 数据范围权限校验
        if (!studentId.equals(userId)) {
            log.warn("⚠️ 用户 [{}] 尝试查询其他学生 [{}] 的缴费记录，拒绝", userId, studentId);
            return ToolResult.denied("您只能查询自己的缴费记录");
        }

        // 3. 构建查询条件
        QueryWrapper<PaymentRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("student_id", studentId);

        if (startDate != null && !startDate.trim().isEmpty()) {
            queryWrapper.ge("complete_time", startDate);
        }

        if (endDate != null && !endDate.trim().isEmpty()) {
            queryWrapper.le("complete_time", endDate);
        }

        queryWrapper.orderByDesc("complete_time");
        queryWrapper.last("LIMIT 20");

        // 4. 查询缴费记录
        List<PaymentRecord> records = paymentRecordService.list(queryWrapper);

        // 5. 构建返回数据
        Map<String, Object> data = new HashMap<>();
        data.put("total", records.size());
        data.put("records", records);

        // 6. 生成用户友好的消息
        String userMessage = buildUserMessage(records);

        return ToolResult.builder()
                .status("success")
                .data(data)
                .message("缴费记录查询成功，共 " + records.size() + " 条")
                .userMessage(userMessage)
                .build();
    }

    /**
     * 构建用户友好的返回消息
     */
    private String buildUserMessage(List<PaymentRecord> records) {
        StringBuilder msg = new StringBuilder();

        if (records.isEmpty()) {
            msg.append("💳 未找到缴费记录");
            return msg.toString();
        }

        msg.append("💳 缴费记录查询结果：\n\n");
        msg.append("共找到 ").append(records.size()).append(" 条缴费记录：\n\n");

        // 显示缴费记录
        for (int i = 0; i < records.size(); i++) {
            PaymentRecord record = records.get(i);
            LocalDateTime payDate = record.getCompleteTime() != null ? record.getCompleteTime() : record.getInitiateTime();
            msg.append(String.format("%d. %s\n",
                    i + 1,
                    payDate != null ? payDate.toString() : "未知日期"));

            msg.append("   - 缴费金额：").append(record.getPaymentAmount()).append(" 元\n");
            msg.append("   - 缴费方式：").append(record.getPaymentMethod() != null ? record.getPaymentMethod() : "未知").append("\n");

            if (record.getTransactionNo() != null) {
                msg.append("   - 交易单号：").append(record.getTransactionNo()).append("\n");
            }

            if (record.getRemark() != null && !record.getRemark().isEmpty()) {
                msg.append("   - 备注：").append(record.getRemark()).append("\n");
            }

            msg.append("\n");
        }

        if (records.size() >= 20) {
            msg.append("💡 提示：最多显示20条记录，如需查看更多，请使用日期范围筛选");
        }

        return msg.toString();
    }

    @Override
    public String getCategory() {
        return "finance";
    }

    @Override
    public boolean isSensitive() {
        return false; // 查询不敏感
    }

    @Override
    public String[] getRequiredPermissions() {
        return new String[]{"finance:payment:query"};
    }
}
