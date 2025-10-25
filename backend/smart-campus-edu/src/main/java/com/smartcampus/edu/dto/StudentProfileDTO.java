package com.smartcampus.edu.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 学生档案数据传输对象
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用于创建和更新学生档案信息
 */
@Data
@Schema(description = "学生档案数据传输对象")
public class StudentProfileDTO {

    @Schema(description = "学生用户ID")
    private Long studentId;

    @NotBlank(message = "学号不能为空")
    @Schema(description = "学号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String studentNo;

    @NotNull(message = "专业ID不能为空")
    @Schema(description = "专业ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long majorId;

    @Schema(description = "专业名称")
    private String majorName;

    @NotNull(message = "年级不能为空")
    @Schema(description = "年级（如2024）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2024")
    private Integer grade;

    @Schema(description = "班级ID")
    private Long classId;

    @Schema(description = "班级名称")
    private String className;

    @NotNull(message = "入学年份不能为空")
    @Schema(description = "入学年份", requiredMode = Schema.RequiredMode.REQUIRED, example = "2024")
    private Integer enrollmentYear;

    @Schema(description = "身份证号")
    private String idCard;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "家庭住址")
    private String familyAddress;

    @Schema(description = "紧急联系人")
    private String emergencyContact;

    @Schema(description = "紧急联系人电话")
    private String emergencyPhone;

    @Schema(description = "学籍状态（1-在读，2-休学，3-退学，4-毕业）")
    private Integer status;
}
