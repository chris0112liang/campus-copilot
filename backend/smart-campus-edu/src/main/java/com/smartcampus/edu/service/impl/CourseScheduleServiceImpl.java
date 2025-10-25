package com.smartcampus.edu.service.impl;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.edu.entity.Course;
import com.smartcampus.edu.entity.CourseSchedule;
import com.smartcampus.edu.mapper.CourseMapper;
import com.smartcampus.edu.mapper.CourseScheduleMapper;
import com.smartcampus.edu.service.CourseScheduleService;
import com.smartcampus.edu.vo.CourseScheduleVO;
import com.smartcampus.edu.vo.WeekScheduleVO;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.mapper.UserMapper;
import com.smartcampus.system.service.SemesterService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import com.smartcampus.common.util.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 课程时间表服务实现
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class CourseScheduleServiceImpl implements CourseScheduleService {

    private final CourseScheduleMapper scheduleMapper;
    private final CourseMapper courseMapper;
    private final UserMapper userMapper;
    private final SemesterService semesterService;

    /**
     * 星期几中文映射
     */
    private static final Map<Integer, String> WEEK_DAY_NAMES = Map.of(
            1, "周一",
            2, "周二",
            3, "周三",
            4, "周四",
            5, "周五",
            6, "周六",
            7, "周日"
    );

    @Override
    public List<WeekScheduleVO> getStudentSchedule(Long studentId) {
        String currentSemester = getCurrentSemester();
        log.info("查询学生课表（当前学期），学生ID：{}，学期：{}", studentId, currentSemester);
        List<CourseScheduleVO> schedules = getStudentSchedule(studentId, currentSemester);

        // 按周次分组转换为WeekScheduleVO列表
        return convertToWeekSchedules(schedules, currentSemester);
    }

    @Override
    public List<CourseScheduleVO> getStudentSchedule(Long studentId, String semester) {
        log.info("查询学生课表，学生ID：{}，学期：{}", studentId, semester);
        List<CourseSchedule> schedules = scheduleMapper.selectStudentSchedule(studentId, semester);
        return schedules.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public WeekScheduleVO getStudentWeekSchedule(Long studentId, Integer weekNumber) {
        String currentSemester = getCurrentSemester();
        log.info("查询学生指定周次课表，学生ID：{}，学期：{}，周次：{}", studentId, currentSemester, weekNumber);
        return getWeekSchedule(studentId, currentSemester, weekNumber, "student");
    }

    @Override
    public List<WeekScheduleVO> getTeacherSchedule(Long teacherId) {
        String currentSemester = getCurrentSemester();
        log.info("查询教师课表（当前学期），教师ID：{}，学期：{}", teacherId, currentSemester);
        List<CourseScheduleVO> schedules = getTeacherSchedule(teacherId, currentSemester);

        // 按周次分组转换为WeekScheduleVO列表
        return convertToWeekSchedules(schedules, currentSemester);
    }

    @Override
    public List<CourseScheduleVO> getTeacherSchedule(Long teacherId, String semester) {
        log.info("查询教师课表，教师ID：{}，学期：{}", teacherId, semester);
        List<CourseSchedule> schedules = scheduleMapper.selectTeacherSchedule(teacherId, semester);
        return schedules.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<WeekScheduleVO> getClassroomSchedule(Long classroomId) {
        String currentSemester = getCurrentSemester();
        log.info("查询教室课表（当前学期），教室ID：{}，学期：{}", classroomId, currentSemester);
        List<CourseScheduleVO> schedules = getClassroomSchedule(classroomId, currentSemester);

        // 按周次分组转换为WeekScheduleVO列表
        return convertToWeekSchedules(schedules, currentSemester);
    }

    @Override
    public List<CourseScheduleVO> getClassroomSchedule(Long classroomId, String semester) {
        log.info("查询教室课表，教室ID：{}，学期：{}", classroomId, semester);
        List<CourseSchedule> schedules = scheduleMapper.selectClassroomSchedule(classroomId, semester);
        return schedules.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public WeekScheduleVO getWeekSchedule(Long userId, String semester, Integer weekNumber, String userType) {
        log.info("查询周课表，用户ID：{}，用户类型：{}，学期：{}，周次：{}", userId, userType, semester, weekNumber);

        // 根据用户类型查询课表
        List<CourseScheduleVO> schedules;
        if ("teacher".equalsIgnoreCase(userType)) {
            schedules = getTeacherSchedule(userId, semester);
        } else {
            schedules = getStudentSchedule(userId, semester);
        }

        // 过滤出指定周次的课程
        List<CourseScheduleVO> weekSchedules = schedules.stream()
                .filter(s -> weekNumber >= s.getStartWeek() && weekNumber <= s.getEndWeek())
                .collect(Collectors.toList());

        // 构建周课表视图
        WeekScheduleVO weekScheduleVO = new WeekScheduleVO();
        weekScheduleVO.setSemester(semester);
        weekScheduleVO.setWeekNumber(weekNumber);

        // 按星期分组
        Map<Integer, List<CourseScheduleVO>> groupedSchedules = weekSchedules.stream()
                .collect(Collectors.groupingBy(CourseScheduleVO::getWeekDay));

        weekScheduleVO.setSchedules(groupedSchedules);

        // 计算统计信息
        WeekScheduleVO.Statistics statistics = calculateStatistics(weekSchedules);
        weekScheduleVO.setStatistics(statistics);

        return weekScheduleVO;
    }

    @Override
    public List<CourseScheduleVO> getMySchedule(String semester) {
        Long userId = SecurityUtils.getCurrentUserId();
        log.info("查询我的课表，用户ID：{}，学期：{}", userId, semester);

        // 判断用户角色
        boolean isTeacher = SecurityUtils.hasTeacherOrAdminRole();

        if (isTeacher) {
            return getTeacherSchedule(userId, semester);
        } else {
            return getStudentSchedule(userId, semester);
        }
    }

    @Override
    public boolean checkTimeConflict(CourseSchedule schedule) {
        log.info("检查时间冲突，课程ID：{}，星期{}，时间：{}-{}", 
                schedule.getCourseId(), schedule.getWeekDay(), 
                schedule.getStartTime(), schedule.getEndTime());

        List<CourseSchedule> conflicts = scheduleMapper.checkTimeConflict(
                schedule.getSemester(),
                schedule.getWeekDay(),
                schedule.getStartWeek(),
                schedule.getEndWeek(),
                schedule.getStartTime(),
                schedule.getEndTime(),
                schedule.getClassroomId()
        );

        // 排除自己（更新时）
        if (schedule.getId() != null) {
            conflicts = conflicts.stream()
                    .filter(c -> !c.getId().equals(schedule.getId()))
                    .collect(Collectors.toList());
        }

        boolean hasConflict = !conflicts.isEmpty();
        if (hasConflict) {
            log.warn("发现时间冲突，冲突课程数：{}", conflicts.size());
        }
        return hasConflict;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addCourseSchedule(CourseSchedule schedule) {
        log.info("添加课程时间，课程ID：{}", schedule.getCourseId());

        // 校验课程是否存在
        Course course = courseMapper.selectById(schedule.getCourseId());
        if (course == null) {
            throw new BusinessException("课程不存在");
        }

        // 检查时间冲突
        if (checkTimeConflict(schedule)) {
            throw new BusinessException("课程时间冲突，请重新选择时间或教室");
        }

        // 插入记录
        int rows = scheduleMapper.insert(schedule);
        log.info("添加课程时间成功，ID：{}", schedule.getId());
        return rows > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCourseSchedule(CourseSchedule schedule) {
        log.info("更新课程时间，ID：{}", schedule.getId());

        // 检查记录是否存在
        CourseSchedule existing = scheduleMapper.selectById(schedule.getId());
        if (existing == null) {
            throw new BusinessException("课程时间记录不存在");
        }

        // 检查时间冲突
        if (checkTimeConflict(schedule)) {
            throw new BusinessException("课程时间冲突，请重新选择时间或教室");
        }

        // 更新记录
        int rows = scheduleMapper.updateById(schedule);
        log.info("更新课程时间成功");
        return rows > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteCourseSchedule(Long id) {
        log.info("删除课程时间，ID：{}", id);

        // 检查记录是否存在
        CourseSchedule existing = scheduleMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("课程时间记录不存在");
        }

        // 逻辑删除
        int rows = scheduleMapper.deleteById(id);
        log.info("删除课程时间成功");
        return rows > 0;
    }

    @Override
    public List<CourseScheduleVO> getByCourseId(Long courseId) {
        log.info("查询课程时间，课程ID：{}", courseId);
        List<CourseSchedule> schedules = scheduleMapper.selectByCourseId(courseId);
        return schedules.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    /**
     * 将CourseSchedule实体转换为CourseScheduleVO
     *
     * @param schedule 课程时间实体
     * @return 课程时间视图对象
     */
    private CourseScheduleVO convertToVO(CourseSchedule schedule) {
        CourseScheduleVO vo = new CourseScheduleVO();
        BeanUtils.copyProperties(schedule, vo);

        // 设置星期几中文
        vo.setWeekDayName(WEEK_DAY_NAMES.getOrDefault(schedule.getWeekDay(), "未知"));

        // 查询课程信息
        Course course = courseMapper.selectById(schedule.getCourseId());
        if (course != null) {
            vo.setCourseName(course.getCourseName());
            vo.setCourseCode(course.getCourseCode());
            vo.setCredit(course.getCredit());

            // 查询教师信息
            if (course.getTeacherId() != null) {
                User teacher = userMapper.selectById(course.getTeacherId());
                if (teacher != null) {
                    vo.setTeacherName(teacher.getRealName());
                }
            }
        }

        return vo;
    }

    /**
     * 计算周课表统计信息
     *
     * @param schedules 课程时间列表
     * @return 统计信息
     */
    private WeekScheduleVO.Statistics calculateStatistics(List<CourseScheduleVO> schedules) {
        WeekScheduleVO.Statistics statistics = new WeekScheduleVO.Statistics();

        if (schedules.isEmpty()) {
            statistics.setTotalHours(0);
            statistics.setCourseCount(0);
            return statistics;
        }

        // 计算总课时数（去重）
        long totalHours = schedules.stream()
                .mapToLong(s -> {
                    LocalTime start = s.getStartTime();
                    LocalTime end = s.getEndTime();
                    return java.time.Duration.between(start, end).toHours();
                })
                .sum();

        statistics.setTotalHours((int) totalHours);
        statistics.setCourseCount(schedules.size());

        // 最早上课时间
        Optional<LocalTime> earliest = schedules.stream()
                .map(CourseScheduleVO::getStartTime)
                .min(LocalTime::compareTo);
        earliest.ifPresent(time -> statistics.setEarliestTime(time.toString()));

        // 最晚下课时间
        Optional<LocalTime> latest = schedules.stream()
                .map(CourseScheduleVO::getEndTime)
                .max(LocalTime::compareTo);
        latest.ifPresent(time -> statistics.setLatestTime(time.toString()));

        return statistics;
    }

    /**
     * 获取当前学期
     *
     * @return 当前学期（格式：2025-1）
     * @author BaSui
     * @date 2025-10-10
     */
    private String getCurrentSemester() {
        return semesterService.getCurrentSemesterCached();
    }

    /**
     * 将课程时间列表转换为周课表列表
     *
     * @param schedules 课程时间列表
     * @param semester  学期
     * @return 周课表列表
     */
    private List<WeekScheduleVO> convertToWeekSchedules(List<CourseScheduleVO> schedules, String semester) {
        if (schedules.isEmpty()) {
            return Collections.emptyList();
        }

        // 获取所有涉及的周次范围
        int minWeek = schedules.stream()
                .mapToInt(CourseScheduleVO::getStartWeek)
                .min()
                .orElse(1);
        int maxWeek = schedules.stream()
                .mapToInt(CourseScheduleVO::getEndWeek)
                .max()
                .orElse(20);

        // 为每个周次生成WeekScheduleVO
        List<WeekScheduleVO> weekSchedules = new ArrayList<>();
        for (int week = minWeek; week <= maxWeek; week++) {
            final int currentWeek = week;

            // 过滤出当前周次的课程
            List<CourseScheduleVO> weekCourses = schedules.stream()
                    .filter(s -> currentWeek >= s.getStartWeek() && currentWeek <= s.getEndWeek())
                    .collect(Collectors.toList());

            if (!weekCourses.isEmpty()) {
                WeekScheduleVO weekScheduleVO = new WeekScheduleVO();
                weekScheduleVO.setSemester(semester);
                weekScheduleVO.setWeekNumber(currentWeek);

                // 按星期分组
                Map<Integer, List<CourseScheduleVO>> groupedSchedules = weekCourses.stream()
                        .collect(Collectors.groupingBy(CourseScheduleVO::getWeekDay));
                weekScheduleVO.setSchedules(groupedSchedules);

                // 计算统计信息
                WeekScheduleVO.Statistics statistics = calculateStatistics(weekCourses);
                weekScheduleVO.setStatistics(statistics);

                weekSchedules.add(weekScheduleVO);
            }
        }

        return weekSchedules;
    }

    @Override
    public List<CourseScheduleVO> getClassSchedule(Long classId, String semester) {
        log.info("✅ 查询班级课表: classId={}, semester={}", classId, semester);

        // 1. 从数据库查询班级课程安排
        List<CourseSchedule> schedules = scheduleMapper.selectClassSchedule(classId, semester);

        if (schedules.isEmpty()) {
            log.warn("⚠️ 班级课表为空: classId={}, semester={}", classId, semester);
            return Collections.emptyList();
        }

        // 2. 转换为VO并填充课程信息
        return schedules.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
}
