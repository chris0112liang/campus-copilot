package com.smartcampus.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.edu.entity.ScoreLock;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 成绩锁定Mapper
 *
 * @author BaSui
 * @date 2025-10-16
 */
@Mapper
public interface ScoreLockMapper extends BaseMapper<ScoreLock> {

    /**
     * 根据课程ID和学期查询锁定记录
     *
     * @param courseId 课程ID
     * @param semester 学期
     * @return 锁定记录（未找到返回null）
     */
    @Select("SELECT * FROM score_lock WHERE course_id = #{courseId} AND semester = #{semester} LIMIT 1")
    ScoreLock findByCourseAndSemester(@Param("courseId") Long courseId, 
                                      @Param("semester") String semester);
}
