package com.smartcampus.library.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 借阅记录VO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data
@Schema(description = "借阅记录信息")
public class BorrowRecordVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "借阅记录ID")
    private Long id;

    @Schema(description = "图书ID")
    private Long bookId;

    @Schema(description = "图书标题")
    private String bookTitle;

    @Schema(description = "作者")
    private String author;

    @Schema(description = "ISBN")
    private String isbn;

    @Schema(description = "封面URL")
    private String coverUrl;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户姓名")
    private String userName;

    @Schema(description = "借阅日期")
    private LocalDateTime borrowDate;

    @Schema(description = "应还日期")
    private LocalDateTime dueDate;

    @Schema(description = "实际归还日期")
    private LocalDateTime returnDate;

    @Schema(description = "续借次数")
    private Integer renewalCount;

    @Schema(description = "最大续借次数")
    private Integer maxRenewalCount;

    @Schema(description = "状态（BORROWED-在借，RETURNED-已还，OVERDUE-逾期，LOST-丢失）")
    private String status;

    @Schema(description = "状态名称")
    private String statusName;

    @Schema(description = "是否逾期")
    private Boolean isOverdue;

    @Schema(description = "逾期天数")
    private Integer overdueDays;

    @Schema(description = "罚款金额")
    private Double fineAmount;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
