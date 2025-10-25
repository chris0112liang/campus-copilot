package com.smartcampus.integration.education.entity;

import com.smartcampus.integration.education.enums.ReportStatus;
import com.smartcampus.integration.education.enums.ResourceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 智慧教育平台课程资源共享记录实体
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseResourceShare implements Serializable {
    
    @Serial
    private static final long serialVersionUID = 1L;
    
    /**
     * 记录ID
     */
    private Long id;
    
    /**
     * 课程ID（本系统）
     */
    private Long courseId;
    
    /**
     * 课程名称
     */
    private String courseName;
    
    /**
     * 资源ID（智慧教育平台返回）
     */
    private String resourceId;
    
    /**
     * 资源类型
     */
    private ResourceType resourceType;
    
    /**
     * 资源URL
     */
    private String resourceUrl;
    
    /**
     * 资源大小（字节）
     */
    private Long resourceSize;
    
    /**
     * 封面图片URL
     */
    private String coverImageUrl;
    
    /**
     * 资源描述
     */
    private String description;
    
    /**
     * 共享状态
     */
    private ReportStatus shareStatus;
    
    /**
     * 共享时间
     */
    private LocalDateTime shareTime;
    
    /**
     * 下载次数
     */
    private Integer downloadCount;
    
    /**
     * 评分（1-5星）
     */
    private Double rating;
    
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
     * 创建人
     */
    private String createdBy;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
