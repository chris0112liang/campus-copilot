package com.smartcampus.edu.service;

import com.smartcampus.edu.entity.CourseSchedule;
import com.smartcampus.edu.vo.CourseScheduleVO;
import com.smartcampus.edu.vo.WeekScheduleVO;

import java.util.List;

/**
 * 课程时间表服务接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供课表查询、时间冲突检测等功能
 */
public interface CourseScheduleService {

    /**
     * 查询学生课表（当前学期）
     *
     * @param studentId 学生ID
     * @return 周课表列表
     */
    List<WeekScheduleVO> getStudentSchedule(Long studentId);

    /**
     * 查询学生课表（指定学期）
     *
     * @param studentId 学生ID
     * @param semester  学期（如：2025-1）
     * @return 课程时间列表
     */
    List<CourseScheduleVO> getStudentSchedule(Long studentId, String semester);

    /**
     * 查询学生指定周次课表（当前学期）
     *
     * @param studentId  学生ID
     * @param weekNumber 周次
     * @return 周课表
     */
    WeekScheduleVO getStudentWeekSchedule(Long studentId, Integer weekNumber);

    /**
     * 查询教师课表（当前学期）
     *
     * @param teacherId 教师ID
     * @return 周课表列表
     */
    List<WeekScheduleVO> getTeacherSchedule(Long teacherId);

    /**
     * 查询教师课表（指定学期）
     *
     * @param teacherId 教师ID
     * @param semester  学期（如：2025-1）
     * @return 课程时间列表
     */
    List<CourseScheduleVO> getTeacherSchedule(Long teacherId, String semester);

    /**
     * 查询教室课表（当前学期）
     *
     * @param classroomId 教室ID
     * @return 周课表列表
     */
    List<WeekScheduleVO> getClassroomSchedule(Long classroomId);

    /**
     * 查询教室课表（指定学期）
     *
     * @param classroomId 教室ID
     * @param semester    学期
     * @return 课程时间列表
     */
    List<CourseScheduleVO> getClassroomSchedule(Long classroomId, String semester);

    /**
     * 查询周课表
     *
     * @param userId     用户ID（学生或教师）
     * @param semester   学期
     * @param weekNumber 周次（如：第1周）
     * @param userType   用户类型（student/teacher）
     * @return 周课表视图对象
     */
    WeekScheduleVO getWeekSchedule(Long userId, String semester, Integer weekNumber, String userType);

    /**
     * 查询我的课表（当前登录用户）
     *
     * @param semester 学期
     * @return 课程时间列表
     */
    List<CourseScheduleVO> getMySchedule(String semester);

    /**
     * 检查时间冲突
     *
     * @param schedule 课程时间信息
     * @return 是否存在冲突（true表示有冲突）
     */
    boolean checkTimeConflict(CourseSchedule schedule);

    /**
     * 添加课程时间
     *
     * @param schedule 课程时间信息
     * @return 是否成功
     */
    boolean addCourseSchedule(CourseSchedule schedule);

    /**
     * 更新课程时间
     *
     * @param schedule 课程时间信息
     * @return 是否成功
     */
    boolean updateCourseSchedule(CourseSchedule schedule);

    /**
     * 删除课程时间
     *
     * @param id 课程时间ID
     * @return 是否成功
     */
    boolean deleteCourseSchedule(Long id);

    /**
     * 根据课程ID查询课程时间
     *
     * @param courseId 课程ID
     * @return 课程时间列表
     */
    List<CourseScheduleVO> getByCourseId(Long courseId);

    /**
     * 查询班级课表（指定学期）
     * ✅ 通过班级的学生选课记录查询课程安排
     *
     * @param classId  班级ID
     * @param semester 学期（如：2025-1）
     * @return 课程时间列表
     */
    List<CourseScheduleVO> getClassSchedule(Long classId, String semester);
}
