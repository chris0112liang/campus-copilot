package com.smartcampus.integration.education.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * 学信网学生数据DTO
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChsiStudentDTO implements Serializable {
    
    @Serial
    private static final long serialVersionUID = 1L;
    
    /**
     * 学号
     */
    @NotBlank(message = "学号不能为空")
    private String studentNo;
    
    /**
     * 学生姓名
     */
    @NotBlank(message = "学生姓名不能为空")
    private String studentName;
    
    /**
     * 身份证号
     */
    @NotBlank(message = "身份证号不能为空")
    @Pattern(regexp = "^[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[\\dXx]$", 
             message = "身份证号格式不正确")
    private String idCard;
    
    /**
     * 性别（1男/2女）
     */
    @NotNull(message = "性别不能为空")
    private Integer gender;
    
    /**
     * 出生日期
     */
    @NotNull(message = "出生日期不能为空")
    private LocalDate birthday;
    
    /**
     * 民族代码
     */
    private String ethnicCode;
    
    /**
     * 政治面貌代码
     */
    private String politicalCode;
    
    /**
     * 专业代码
     */
    @NotBlank(message = "专业代码不能为空")
    private String majorCode;
    
    /**
     * 专业名称
     */
    @NotBlank(message = "专业名称不能为空")
    private String majorName;
    
    /**
     * 学制（年）
     */
    @NotNull(message = "学制不能为空")
    private Integer duration;
    
    /**
     * 入学日期
     */
    @NotNull(message = "入学日期不能为空")
    private LocalDate admissionDate;
    
    /**
     * 学籍状态（在读/毕业/休学/退学）
     */
    @NotBlank(message = "学籍状态不能为空")
    private String studentStatus;
    
    /**
     * 学历层次（专科/本科/硕士/博士）
     */
    @NotBlank(message = "学历层次不能为空")
    private String educationLevel;
    
    /**
     * 学习形式（全日制/非全日制）
     */
    @NotBlank(message = "学习形式不能为空")
    private String studyForm;
    
    /**
     * 联系电话
     */
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "联系电话格式不正确")
    private String phone;
    
    /**
     * 家庭住址
     */
    private String address;
}
