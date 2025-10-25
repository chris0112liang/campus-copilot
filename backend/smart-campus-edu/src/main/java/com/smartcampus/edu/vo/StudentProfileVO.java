package com.smartcampus.edu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 学生档案视图对象
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用于返回学生档案详细信息
 */
@Data
@Schema(description = "学生档案视图对象")
public class StudentProfileVO {

    @Schema(description = "档案ID")
    private Long id;

    @Schema(description = "学生用户ID")
    private Long studentId;

    @Schema(description = "学号")
    private String studentNo;

    @Schema(description = "学生姓名")
    private String studentName;

    @Schema(description = "专业ID")
    private Long majorId;

    @Schema(description = "专业名称")
    private String majorName;

    @Schema(description = "年级（如2024）")
    private Integer grade;

    @Schema(description = "班级名称")
    private String className;

    @Schema(description = "入学年份")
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

    @Schema(description = "学籍状态文本")
    private String statusText;

    @Schema(description = "当前年级")
    private Integer currentGrade;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
