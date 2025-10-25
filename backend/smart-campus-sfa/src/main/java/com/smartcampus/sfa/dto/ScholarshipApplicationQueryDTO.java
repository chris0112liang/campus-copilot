package com.smartcampus.sfa.dto;

import com.smartcampus.sfa.enums.ApplicationStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 查询奖学金申请DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "查询奖学金申请DTO")
public class ScholarshipApplicationQueryDTO {

    @Schema(description = "奖学金ID")
    private Long scholarshipId;

    @Schema(description = "学生ID")
    private Long studentId;

    @Schema(description = "学生姓名（模糊查询）")
    private String studentName;

    @Schema(description = "学号（模糊查询）")
    private String studentNo;

    @Schema(description = "专业ID")
    private Long majorId;

    @Schema(description = "班级ID")
    private Long classId;

    @Schema(description = "学年")
    private String academicYear;

    @Schema(description = "学期")
    private String semester;

    @Schema(description = "申请状态")
    private ApplicationStatus status;
}
