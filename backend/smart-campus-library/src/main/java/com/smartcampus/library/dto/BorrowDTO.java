package com.smartcampus.library.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * 借阅DTO
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 图书借阅请求参数
 */
@Data
@Schema(description = "图书借阅请求参数")
public class BorrowDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "用户ID不能为空")
    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1001")
    private Long userId;

    @NotNull(message = "图书ID不能为空")
    @Schema(description = "图书ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2001")
    private Long bookId;

    @Schema(description = "借阅天数（默认30天）", example = "30")
    private Integer borrowDays = 30;

    @Schema(description = "借阅日期（默认当天）", example = "2025-10-12")
    private LocalDate borrowDate;

    @Schema(description = "操作员ID", example = "100")
    private Long operatorId;

    @Schema(description = "借书地点", example = "主图书馆")
    private String borrowLocation = "主图书馆";

    @Schema(description = "备注", example = "教学用书")
    private String remark;

    @Schema(description = "是否允许续借", example = "true")
    private Boolean allowRenew = true;

    @Schema(description = "最大续借次数", example = "2")
    private Integer maxRenewCount = 2;
}