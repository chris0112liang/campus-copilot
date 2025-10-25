package com.smartcampus.integration.education.dto;

import com.smartcampus.integration.education.enums.ResourceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 智慧教育平台课程资源DTO
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseResourceDTO implements Serializable {
    
    @Serial
    private static final long serialVersionUID = 1L;
    
    /**
     * 课程ID（本系统）
     */
    @NotNull(message = "课程ID不能为空")
    private Long courseId;
    
    /**
     * 课程名称
     */
    @NotBlank(message = "课程名称不能为空")
    private String courseName;
    
    /**
     * 课程代码
     */
    @NotBlank(message = "课程代码不能为空")
    private String courseCode;
    
    /**
     * 资源类型
     */
    @NotNull(message = "资源类型不能为空")
    private ResourceType resourceType;
    
    /**
     * 资源URL
     */
    @NotBlank(message = "资源URL不能为空")
    private String resourceUrl;
    
    /**
     * 资源大小（字节）
     */
    @NotNull(message = "资源大小不能为空")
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
     * 课程简介
     */
    private String introduction;
    
    /**
     * 授课教师
     */
    @NotBlank(message = "授课教师不能为空")
    private String teacherName;
    
    /**
     * 教师简介
     */
    private String teacherIntro;
    
    /**
     * 课程学时
     */
    private Integer courseHours;
    
    /**
     * 课程学分
     */
    private Double credits;
    
    /**
     * 适用专业列表
     */
    private List<String> applicableMajors;
    
    /**
     * 标签列表（用于搜索）
     */
    private List<String> tags;
    
    /**
     * 是否公开（公开后其他学校可见）
     */
    @NotNull(message = "是否公开不能为空")
    private Boolean isPublic;
    
    /**
     * 共享目标学校列表（仅isPublic=false时有效）
     */
    private List<String> targetSchools;
}
