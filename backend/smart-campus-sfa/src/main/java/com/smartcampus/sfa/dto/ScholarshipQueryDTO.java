package com.smartcampus.sfa.dto;

import com.smartcampus.sfa.enums.ScholarshipLevel;
import com.smartcampus.sfa.enums.ScholarshipStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 查询奖学金DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "查询奖学金DTO")
public class ScholarshipQueryDTO {

    @Schema(description = "奖学金名称（模糊查询）")
    private String name;

    @Schema(description = "奖学金等级")
    private ScholarshipLevel level;

    @Schema(description = "学年")
    private String academicYear;

    @Schema(description = "学期")
    private String semester;

    @Schema(description = "状态")
    private ScholarshipStatus status;
}
