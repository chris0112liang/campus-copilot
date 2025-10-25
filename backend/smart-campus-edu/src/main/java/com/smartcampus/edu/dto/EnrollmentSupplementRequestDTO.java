package com.smartcampus.edu.dto;

import com.smartcampus.edu.enums.SupplementType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 补退选申请DTO
 *
 * @author BaSui
 * @date 2025-10-18
 * @description Phase 3: 补退选管理 - 申请请求参数
 */
@Data
@Schema(description = "补退选申请DTO")
public class EnrollmentSupplementRequestDTO {

    @Schema(description = "学生ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long studentId;

    @Schema(description = "课程ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long courseId;

    @Schema(description = "学期", example = "2025-1", requiredMode = Schema.RequiredMode.REQUIRED)
    private String semester;

    @Schema(description = "类型（SUPPLEMENT-补选，WITHDRAWAL-退选）", requiredMode = Schema.RequiredMode.REQUIRED)
    private SupplementType type;

    @Schema(description = "申请理由", example = "错过了正选时间，希望补选该课程")
    private String reason;
}
