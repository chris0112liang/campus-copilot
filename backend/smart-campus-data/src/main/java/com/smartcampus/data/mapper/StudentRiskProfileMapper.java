package com.smartcampus.data.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.data.entity.StudentRiskProfile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 学生风险画像Mapper
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface StudentRiskProfileMapper extends BaseMapper<StudentRiskProfile> {

    /**
     * 根据学生ID和学期查询风险画像
     *
     * @param studentId 学生ID
     * @param semester  学期
     * @return 风险画像
     */
    StudentRiskProfile selectByStudentIdAndSemester(@Param("studentId") Long studentId,
                                                     @Param("semester") String semester);

    /**
     * 查询高风险学生
     *
     * @param semester  学期
     * @param riskLevel 风险等级
     * @return 高风险学生列表
     */
    List<StudentRiskProfile> selectHighRiskStudents(@Param("semester") String semester,
                                                     @Param("riskLevel") String riskLevel);
}
