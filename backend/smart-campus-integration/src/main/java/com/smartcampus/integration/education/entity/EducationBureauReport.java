package com.smartcampus.integration.education.entity;

import com.smartcampus.integration.education.enums.ReportStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 省教育厅数据报送记录实体
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EducationBureauReport implements Serializable {
    
    @Serial
    private static final long serialVersionUID = 1L;
    
    /**
     * 报送记录ID
     */
    private Long id;
    
    /**
     * 报送ID（教育厅返回）
     */
    private String reportId;
    
    /**
     * 数据类型（STUDENT学生数据/TEACHER教师数据/COURSE课程数据）
     */
    private String dataType;
    
    /**
     * 报送内容（JSON格式）
     */
    private String content;
    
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
     * 数据年度（例如：2024）
     */
    private Integer year;
    
    /**
     * 数据学期（1春季/2秋季）
     */
    private Integer semester;
    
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
