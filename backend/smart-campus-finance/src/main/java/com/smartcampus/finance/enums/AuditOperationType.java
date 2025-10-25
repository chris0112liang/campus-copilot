package com.smartcampus.finance.enums;

import lombok.Getter;

/**
 * 审计操作类型枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
public enum AuditOperationType {
    PAYMENT(1, "缴费", "学生缴费操作"),
    REFUND(2, "退费", "退费申请、审批、执行"),
    BILL_GENERATE(3, "账单生成", "批量生成学费账单"),
    BILL_UPDATE(4, "账单修改", "修改账单信息"),
    BILL_DELETE(5, "账单删除", "删除账单"),
    REMIND(6, "催缴", "发送催缴通知"),
    INVOICE_ISSUE(7, "发票开具", "开具电子发票"),
    INVOICE_VOID(8, "发票作废", "作废已开发票"),
    STANDARD_CREATE(9, "标准创建", "创建学费标准"),
    STANDARD_UPDATE(10, "标准修改", "修改学费标准"),
    STANDARD_DELETE(11, "标准删除", "删除学费标准"),
    RECONCILIATION(12, "对账", "银行或第三方支付对账"),
    BUDGET_CREATE(13, "预算创建", "创建年度预算"),
    BUDGET_UPDATE(14, "预算修改", "修改预算数据"),
    REPORT_EXPORT(15, "报表导出", "导出财务报表"),
    OTHER(99, "其他", "其他财务操作");

    private final Integer code;
    private final String name;
    private final String description;

    AuditOperationType(Integer code, String name, String description) {
        this.code = code;
        this.name = name;
        this.description = description;
    }

    public static AuditOperationType fromCode(Integer code) {
        for (AuditOperationType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid audit operation type code: " + code);
    }
}
