package com.smartcampus.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.edu.entity.StudentCredits;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 学生学分统计Mapper接口
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Mapper
public interface StudentCreditsMapper extends BaseMapper<StudentCredits> {

    /**
     * 根据学生ID和学期查询学分统计
     *
     * @param studentId 学生ID
     * @param semester  学期
     * @return 学分统计记录
     */
    StudentCredits selectByStudentAndSemester(@Param("studentId") Long studentId,
                                              @Param("semester") String semester);

    /**
     * 查询专业排名
     *
     * @param studentId 学生ID
     * @param majorId   专业ID
     * @param semester  学期
     * @return 排名（从1开始）
     */
    Integer selectMajorRank(@Param("studentId") Long studentId,
                           @Param("majorId") Long majorId,
                           @Param("semester") String semester);

    /**
     * 查询班级排名
     *
     * @param studentId 学生ID
     * @param classId   班级ID
     * @param semester  学期
     * @return 排名（从1开始）
     */
    Integer selectClassRank(@Param("studentId") Long studentId,
                           @Param("classId") Long classId,
                           @Param("semester") String semester);
}
