package com.smartcampus.integration.education.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.Map;

/**
 * 省教育厅数据报送DTO
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EducationBureauDataDTO implements Serializable {
    
    @Serial
    private static final long serialVersionUID = 1L;
    
    /**
     * 数据类型（STUDENT学生数据/TEACHER教师数据/COURSE课程数据）
     */
    @NotBlank(message = "数据类型不能为空")
    private String dataType;
    
    /**
     * 学校代码
     */
    @NotBlank(message = "学校代码不能为空")
    private String schoolCode;
    
    /**
     * 学校名称
     */
    @NotBlank(message = "学校名称不能为空")
    private String schoolName;
    
    /**
     * 数据年度（例如：2024）
     */
    @NotNull(message = "数据年度不能为空")
    private Integer year;
    
    /**
     * 数据学期（1春季/2秋季）
     */
    @NotNull(message = "数据学期不能为空")
    private Integer semester;
    
    /**
     * 统计数据（JSON格式，包含各项指标）
     * 示例：
     * {
     *   "studentCount": 10000,  // 学生总数
     *   "teacherCount": 500,    // 教师总数
     *   "courseCount": 300,     // 课程总数
     *   "majorCount": 50,       // 专业总数
     *   "graduateCount": 2500,  // 毕业生数
     *   "employmentRate": 0.95  // 就业率
     * }
     */
    @NotNull(message = "统计数据不能为空")
    private Map<String, Object> statisticsData;
    
    /**
     * 学生数据列表（仅dataType=STUDENT时使用）
     */
    private Object studentDataList;
    
    /**
     * 教师数据列表（仅dataType=TEACHER时使用）
     */
    private Object teacherDataList;
    
    /**
     * 课程数据列表（仅dataType=COURSE时使用）
     */
    private Object courseDataList;
    
    /**
     * 备注说明
     */
    private String remark;
}
