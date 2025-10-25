package com.smartcampus.library.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 罚款VO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data
@Schema(description = "罚款信息")
public class FineVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "罚款ID")
    private Long id;

    @Schema(description = "借阅记录ID")
    private Long borrowId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户姓名")
    private String userName;

    @Schema(description = "图书ID")
    private Long bookId;

    @Schema(description = "图书标题")
    private String bookTitle;

    @Schema(description = "罚款类型（OVERDUE-逾期，DAMAGE-损坏，LOST-丢失）")
    private String fineType;

    @Schema(description = "罚款类型名称")
    private String fineTypeName;

    @Schema(description = "罚款金额")
    private BigDecimal amount;

    @Schema(description = "已缴金额")
    private BigDecimal paidAmount;

    @Schema(description = "减免金额")
    private BigDecimal reducedAmount;

    @Schema(description = "应缴金额")
    private BigDecimal dueAmount;

    @Schema(description = "逾期天数")
    private Integer overdueDays;

    @Schema(description = "罚款原因")
    private String reason;

    @Schema(description = "状态：0-未缴纳，1-已缴纳，2-已减免")
    private Integer status;

    @Schema(description = "状态名称")
    private String statusName;

    @Schema(description = "缴纳时间")
    private LocalDateTime payTime;

    @Schema(description = "支付方式")
    private String paymentMethod;

    @Schema(description = "减免原因")
    private String reduceReason;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
