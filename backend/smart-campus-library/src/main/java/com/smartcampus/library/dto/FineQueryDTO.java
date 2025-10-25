package com.smartcampus.library.dto;

import com.smartcampus.common.model.dto.request.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 罚款查询DTO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "罚款查询参数")
public class FineQueryDTO extends PageQuery {

    @SuppressWarnings("unused")
    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "借阅记录ID")
    private Long borrowId;

    @Schema(description = "罚款状态（UNPAID-未缴，PAID-已缴，REDUCED-已减免）")
    private String status;

    @Schema(description = "开始日期")
    private String startDate;

    @Schema(description = "结束日期")
    private String endDate;
}
