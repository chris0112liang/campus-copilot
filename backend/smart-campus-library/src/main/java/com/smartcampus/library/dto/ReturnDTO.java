package com.smartcampus.library.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 归还图书DTO
 *
 * @author BaSui
 * @date 2025-10-12
 */
@Data
@Schema(description = "归还图书请求参数")
public class ReturnDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "借阅记录ID不能为空")
    @Schema(description = "借阅记录ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long borrowId;

    @Schema(description = "归还状态（NORMAL-正常，DAMAGED-损坏，LOST-丢失）")
    private String returnStatus = "NORMAL";

    @Schema(description = "备注")
    private String remark;
}
