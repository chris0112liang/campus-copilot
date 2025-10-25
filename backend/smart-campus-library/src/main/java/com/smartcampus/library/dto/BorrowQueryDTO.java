package com.smartcampus.library.dto;

import com.smartcampus.common.model.dto.request.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 借阅记录查询DTO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "借阅记录查询参数")
public class BorrowQueryDTO extends PageQuery {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "图书ID")
    private Long bookId;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "是否逾期")
    private Boolean overdue;

    @Schema(description = "开始日期")
    private String startDate;

    @Schema(description = "结束日期")
    private String endDate;
}
