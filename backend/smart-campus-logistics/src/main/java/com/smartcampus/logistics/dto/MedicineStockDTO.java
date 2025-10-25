package com.smartcampus.logistics.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

/**
 * 药品库存操作DTO
 *
 * @author BaSui
 * @date 2025-10-20
 */
@Data
@Schema(description = "药品库存操作DTO")
public class MedicineStockDTO {

    @Schema(description = "药品ID")
    @NotNull(message = "药品ID不能为空")
    private Long medicineId;

    @Schema(description = "数量")
    @NotNull(message = "数量不能为空")
    @Positive(message = "数量必须大于0")
    private Integer quantity;

    @Schema(description = "操作备注")
    private String remark;
}
