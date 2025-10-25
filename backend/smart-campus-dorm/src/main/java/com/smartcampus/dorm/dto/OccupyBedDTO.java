package com.smartcampus.dorm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 占用床位DTO
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用于学生占用床位的数据传输对象
 */
@Data
@Schema(description = "占用床位DTO")
public class OccupyBedDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "床位ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long bedId;

    @Schema(description = "学生ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1001")
    private Long studentId;

    @Schema(description = "学生姓名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    private String studentName;

    @Schema(description = "学号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2024001")
    private String studentNo;
}
