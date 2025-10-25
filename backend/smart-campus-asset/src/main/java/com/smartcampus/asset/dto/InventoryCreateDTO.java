package com.smartcampus.asset.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/**
 * 盘点任务创建DTO
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Data
@Schema(description = "盘点任务创建DTO")
public class InventoryCreateDTO {
    
    @Schema(description = "盘点名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "盘点名称不能为空")
    private String inventoryName;
    
    @Schema(description = "盘点日期", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "盘点日期不能为空")
    private LocalDate inventoryDate;
    
    @Schema(description = "盘点部门ID")
    private Long departmentId;
    
    @Schema(description = "备注")
    private String remark;
}
