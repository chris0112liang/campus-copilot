package com.smartcampus.integration.education.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.integration.education.enums.ReportStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 学信网学籍注册记录实体
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("integration_student_registration")
public class StudentRegistrationRecord implements Serializable {
    
    @Serial
    private static final long serialVersionUID = 1L;
    
    /**
     * 记录ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 学生ID（本系统）
     */
    private Long studentId;
    
    /**
     * 学信网学籍ID
     */
    private String chsiStudentId;
    
    /**
     * 学号
     */
    private String studentNo;
    
    /**
     * 学生姓名
     */
    private String studentName;
    
    /**
     * 身份证号
     */
    private String idCard;
    
    /**
     * 专业代码
     */
    private String majorCode;
    
    /**
     * 专业名称
     */
    private String majorName;
    
    /**
     * 入学日期
     */
    private LocalDate admissionDate;
    
    /**
     * 学籍状态（在读/毕业/休学/退学）
     */
    private String studentStatus;
    
    /**
     * 报送状态
     */
    private ReportStatus reportStatus;
    
    /**
     * 报送时间
     */
    private LocalDateTime reportTime;
    
    /**
     * 请求ID（幂等性）
     */
    private String requestId;
    
    /**
     * 重试次数
     */
    private Integer retryCount;
    
    /**
     * 失败原因
     */
    private String failureReason;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
