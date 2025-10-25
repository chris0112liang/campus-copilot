package com.smartcampus.integration.education.entity;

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
 * 1+X证书记录实体
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VocationalCertificate implements Serializable {
    
    @Serial
    private static final long serialVersionUID = 1L;
    
    /**
     * 证书记录ID
     */
    private Long id;
    
    /**
     * 学生ID（本系统）
     */
    private Long studentId;
    
    /**
     * 学生姓名
     */
    private String studentName;
    
    /**
     * 身份证号
     */
    private String idCard;
    
    /**
     * 证书编号
     */
    private String certificateNo;
    
    /**
     * 证书名称
     */
    private String certificateName;
    
    /**
     * 证书等级（初级/中级/高级）
     */
    private String certificateLevel;
    
    /**
     * 职业技能领域
     */
    private String skillField;
    
    /**
     * 颁发日期
     */
    private LocalDate issueDate;
    
    /**
     * 有效期至
     */
    private LocalDate expiryDate;
    
    /**
     * 颁发机构
     */
    private String issuer;
    
    /**
     * 申请状态
     */
    private ReportStatus applyStatus;
    
    /**
     * 申请时间
     */
    private LocalDateTime applyTime;
    
    /**
     * 是否已撤销
     */
    private Boolean revoked;
    
    /**
     * 撤销原因
     */
    private String revokeReason;
    
    /**
     * 撤销时间
     */
    private LocalDateTime revokeTime;
    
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
     * 证书图片URL
     */
    private String certificateImageUrl;
    
    /**
     * 备注说明
     */
    private String remark;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
