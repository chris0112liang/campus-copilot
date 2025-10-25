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
 * 1+X证书数据DTO
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VocationalCertDTO implements Serializable {
    
    @Serial
    private static final long serialVersionUID = 1L;
    
    /**
     * 学生ID（本系统）
     */
    @NotNull(message = "学生ID不能为空")
    private Long studentId;
    
    /**
     * 学生姓名
     */
    @NotBlank(message = "学生姓名不能为空")
    private String studentName;
    
    /**
     * 学号
     */
    @NotBlank(message = "学号不能为空")
    private String studentNo;
    
    /**
     * 身份证号
     */
    @NotBlank(message = "身份证号不能为空")
    @Pattern(regexp = "^[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[\\dXx]$", 
             message = "身份证号格式不正确")
    private String idCard;
    
    /**
     * 证书名称
     */
    @NotBlank(message = "证书名称不能为空")
    private String certificateName;
    
    /**
     * 证书代码
     */
    @NotBlank(message = "证书代码不能为空")
    private String certificateCode;
    
    /**
     * 证书等级（初级/中级/高级）
     */
    @NotBlank(message = "证书等级不能为空")
    private String certificateLevel;
    
    /**
     * 职业技能领域
     */
    @NotBlank(message = "职业技能领域不能为空")
    private String skillField;
    
    /**
     * 考核日期
     */
    @NotNull(message = "考核日期不能为空")
    private LocalDate examDate;
    
    /**
     * 考核成绩
     */
    @NotNull(message = "考核成绩不能为空")
    private Double score;
    
    /**
     * 是否通过
     */
    @NotNull(message = "是否通过不能为空")
    private Boolean passed;
    
    /**
     * 考核机构
     */
    @NotBlank(message = "考核机构不能为空")
    private String examOrganization;
    
    /**
     * 培训机构
     */
    private String trainingOrganization;
    
    /**
     * 培训学时
     */
    private Integer trainingHours;
    
    /**
     * 联系电话
     */
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "联系电话格式不正确")
    private String phone;
    
    /**
     * 备注说明
     */
    private String remark;
}
