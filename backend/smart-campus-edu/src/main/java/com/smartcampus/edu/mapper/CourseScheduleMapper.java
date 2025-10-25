package com.smartcampus.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.edu.entity.CourseSchedule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalTime;
import java.util.List;

/**
 * 课程时间表Mapper接口
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Mapper
public interface CourseScheduleMapper extends BaseMapper<CourseSchedule> {

    /**
     * 根据课程ID查询课程时间安排
     *
     * @param courseId 课程ID
     * @return 课程时间列表
     */
    List<CourseSchedule> selectByCourseId(@Param("courseId") Long courseId);

    /**
     * 检查时间冲突
     *
     * @param semester   学期
     * @param weekDay    星期几
     * @param startWeek  开始周次
     * @param endWeek    结束周次
     * @param startTime  开始时间
     * @param endTime    结束时间
     * @param classroomId 教室ID（可为null）
     * @return 冲突的课程时间列表
     */
    List<CourseSchedule> checkTimeConflict(@Param("semester") String semester,
                                           @Param("weekDay") Integer weekDay,
                                           @Param("startWeek") Integer startWeek,
                                           @Param("endWeek") Integer endWeek,
                                           @Param("startTime") LocalTime startTime,
                                           @Param("endTime") LocalTime endTime,
                                           @Param("classroomId") Long classroomId);

    /**
     * 查询学生的课程时间表（通过选课记录关联）
     *
     * @param studentId 学生ID
     * @param semester  学期
     * @return 课程时间列表
     */
    List<CourseSchedule> selectStudentSchedule(@Param("studentId") Long studentId,
                                               @Param("semester") String semester);

    /**
     * 查询教师的课程时间表
     *
     * @param teacherId 教师ID
     * @param semester  学期
     * @return 课程时间列表
     */
    List<CourseSchedule> selectTeacherSchedule(@Param("teacherId") Long teacherId,
                                               @Param("semester") String semester);

    /**
     * 查询教室的课程时间表
     *
     * @param classroomId 教室ID
     * @param semester    学期
     * @return 课程时间列表
     */
    List<CourseSchedule> selectClassroomSchedule(@Param("classroomId") Long classroomId,
                                                 @Param("semester") String semester);

    /**
     * 查询教师在指定学期的所有课程时间（用于同教师课程冲突检测）
     *
     * @param teacherId 教师ID
     * @param semester  学期
     * @return 课程时间列表
     */
    List<CourseSchedule> selectByTeacherAndSemester(@Param("teacherId") Long teacherId,
                                                    @Param("semester") String semester);

    /**
     * 查询班级的课程时间表
     * ✅ 通过班级的学生选课记录查询课程安排
     *
     * @param classId  班级ID
     * @param semester 学期
     * @return 课程时间列表
     */
    List<CourseSchedule> selectClassSchedule(@Param("classId") Long classId,
                                             @Param("semester") String semester);
}
