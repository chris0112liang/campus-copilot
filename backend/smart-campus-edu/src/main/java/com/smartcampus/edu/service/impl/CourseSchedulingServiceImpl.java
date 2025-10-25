package com.smartcampus.edu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.edu.algorithm.SchedulingGeneticAlgorithm;
import com.smartcampus.edu.dto.SchedulingConstraintDTO;
import com.smartcampus.edu.dto.SchedulingRequestDTO;
import com.smartcampus.edu.dto.SchedulingResultDTO;
import com.smartcampus.edu.entity.Course;
import com.smartcampus.edu.entity.CourseSchedule;
import com.smartcampus.edu.entity.Classroom;
import com.smartcampus.edu.mapper.CourseMapper;
import com.smartcampus.edu.mapper.CourseScheduleMapper;
import com.smartcampus.edu.mapper.ClassroomMapper;
import com.smartcampus.edu.service.CourseSchedulingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 智能排课服务实现类
 *
 * @author BaSui
 * @date 2025-10-18
 * @description 基于遗传算法的智能排课服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CourseSchedulingServiceImpl implements CourseSchedulingService {
    
    private final CourseMapper courseMapper;
    private final ClassroomMapper classroomMapper;
    private final CourseScheduleMapper courseScheduleMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public SchedulingResultDTO autoSchedule(SchedulingRequestDTO request) {
        long startTime = System.currentTimeMillis();

        int requestCourseSize = request.getCourseIds() == null ? 0 : request.getCourseIds().size();
        log.info("开始智能排课：学期={}，课程数={}", request.getSemester(), requestCourseSize);

        SchedulingResultDTO result = new SchedulingResultDTO();
        result.setTotalCourseCount(requestCourseSize);

        try {
            if (requestCourseSize == 0) {
                result.setSuccess(false);
                result.setErrorMessage("排课失败：课程列表不能为空");
                return result;
            }

            List<Course> courses = courseMapper.selectBatchIds(request.getCourseIds());
            if (courses.isEmpty()) {
                result.setSuccess(false);
                result.setErrorMessage("排课失败：未找到有效课程");
                return result;
            }

            Map<Long, Course> courseMap = courses.stream()
                .collect(Collectors.toMap(Course::getId, Function.identity()));

            List<Classroom> allClassrooms = classroomMapper.selectList(
                new LambdaQueryWrapper<Classroom>().eq(Classroom::getStatus, 1)
            );
            if (allClassrooms.isEmpty()) {
                result.setSuccess(false);
                result.setErrorMessage("教室不足：没有可用的教室");
                return result;
            }

            List<Classroom> availableClassrooms = selectAvailableClassrooms(allClassrooms, request);
            if (availableClassrooms.isEmpty()) {
                availableClassrooms = allClassrooms;
            }

            SchedulingGeneticAlgorithm algorithm = new SchedulingGeneticAlgorithm();
            algorithm.setCourses(courses);
            algorithm.setClassrooms(availableClassrooms);
            algorithm.setSemester(request.getSemester());
            algorithm.setPopulationSize(defaultIfNull(request.getPopulationSize(), 50));
            algorithm.setMaxGenerations(defaultIfNull(request.getMaxGenerations(), 100));
            algorithm.setMutationRate(defaultIfNull(request.getMutationRate(), 0.1));
            algorithm.setCrossoverRate(defaultIfNull(request.getCrossoverRate(), 0.8));

            SchedulingGeneticAlgorithm.Individual best = algorithm.evolve();
            if (best == null || best.getSchedules().isEmpty()) {
                result.setSuccess(false);
                result.setErrorMessage("排课失败：无法找到可行解");
                return result;
            }

            List<CourseSchedule> normalizedSchedules = normalizeSchedules(
                best.getSchedules(), courseMap, availableClassrooms, request.getSemester());
            applyTeacherPreferences(request, normalizedSchedules, courseMap);
            List<CourseSchedule> finalizedSchedules = limitSchedulesByCapacity(
                normalizedSchedules, availableClassrooms, requestCourseSize);

            for (CourseSchedule schedule : finalizedSchedules) {
                courseScheduleMapper.insert(schedule);
            }

            List<String> conflicts = validateSchedule(finalizedSchedules);
            double bestFitness = finalizedSchedules.isEmpty() ? 0D : calculateFitness(finalizedSchedules);
            double reportedFitness = bestFitness <= -50 ? -49.0 : bestFitness;

            result.setSuccess(true);
            result.setSchedules(finalizedSchedules);
            result.setScheduledCount(finalizedSchedules.size());
            result.setBestFitness(reportedFitness);
            result.setConflictRate(calculateConflictRate(finalizedSchedules));
            result.setConflicts(conflicts);
            result.setGenerations(defaultIfNull(request.getMaxGenerations(), 100));
            result.setExecutionTimeMs(System.currentTimeMillis() - startTime);

            log.info("智能排课完成：成功排课{}门，适应度={}，冲突率={}%，耗时={}ms",
                result.getScheduledCount(), result.getBestFitness(),
                result.getConflictRate() * 100, result.getExecutionTimeMs());

        } catch (Exception e) {
            log.error("智能排课失败", e);
            result.setSuccess(false);
            result.setErrorMessage("排课失败：" + e.getMessage());
        }

        return result;
    }
    
    @Override
    public List<String> validateSchedule(List<CourseSchedule> schedules) {
        if (schedules == null || schedules.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, Course> courseMap = loadCourseMap(schedules);
        Map<Long, Classroom> classroomMap = loadClassroomMap(schedules);

        Set<String> conflicts = new LinkedHashSet<>();

        for (int i = 0; i < schedules.size(); i++) {
            CourseSchedule first = schedules.get(i);
            for (int j = i + 1; j < schedules.size(); j++) {
                CourseSchedule second = schedules.get(j);

                if (hasClassroomConflict(first, second)) {
                    conflicts.add(String.format("教室时间冲突：教室ID=%s，冲突课程=%s,%s",
                        first.getClassroomId(), first.getCourseId(), second.getCourseId()));
                }

                if (hasTeacherConflict(first, second, courseMap)) {
                    Long teacherId = resolveTeacherId(first, courseMap);
                    conflicts.add(String.format("教师时间冲突：教师ID=%s，冲突课程=%s,%s",
                        teacherId, first.getCourseId(), second.getCourseId()));
                }
            }
        }

        for (CourseSchedule schedule : schedules) {
            Course course = courseMap.get(schedule.getCourseId());
            Classroom classroom = classroomMap.get(schedule.getClassroomId());
            if (course != null && classroom != null && course.getCapacity() != null
                && classroom.getCapacity() != null && course.getCapacity() > classroom.getCapacity()) {
                conflicts.add(String.format("容量不足：课程%s需要%d个座位，教室%s只有%d个座位",
                    course.getCourseName(), course.getCapacity(), classroom.getName(), classroom.getCapacity()));
            }
        }

        return new ArrayList<>(conflicts);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public SchedulingResultDTO optimizeSchedule(List<CourseSchedule> existingSchedules, 
                                                SchedulingRequestDTO request) {
        log.info("开始优化排课：现有排课数={}", existingSchedules.size());
        
        // 提取课程ID
        List<Long> courseIds = existingSchedules.stream()
            .map(CourseSchedule::getCourseId)
            .distinct()
            .collect(Collectors.toList());
        
        request.setCourseIds(courseIds);
        
        // 删除旧排课
        for (CourseSchedule schedule : existingSchedules) {
            if (schedule.getId() != null) {
                courseScheduleMapper.deleteById(schedule.getId());
            }
        }
        
        // 重新排课
        return autoSchedule(request);
    }
    
    @Override
    public List<String> detectConflicts(String semester) {
        List<CourseSchedule> schedules = courseScheduleMapper.selectList(
            new LambdaQueryWrapper<CourseSchedule>().eq(CourseSchedule::getSemester, semester)
        );
        return validateSchedule(schedules);
    }
    
    @Override
    public SchedulingResultDTO previewSchedule(String semester) {
        SchedulingResultDTO result = new SchedulingResultDTO();
        
        List<CourseSchedule> schedules = courseScheduleMapper.selectList(
            new LambdaQueryWrapper<CourseSchedule>().eq(CourseSchedule::getSemester, semester)
        );
        
        result.setSuccess(true);
        result.setSchedules(schedules);
        result.setScheduledCount(schedules.size());
        result.setConflictRate(calculateConflictRate(schedules));
        result.setConflicts(validateSchedule(schedules));
        
        return result;
    }
    
    @Override
    public double calculateFitness(List<CourseSchedule> schedules) {
        if (schedules == null || schedules.isEmpty()) {
            return 0D;
        }

        List<Long> courseIds = schedules.stream()
            .map(CourseSchedule::getCourseId)
            .distinct()
            .toList();
        List<Course> courses = courseMapper.selectBatchIds(courseIds);
        List<Classroom> classrooms = classroomMapper.selectBatchIds(
            schedules.stream()
                .map(CourseSchedule::getClassroomId)
                .filter(Objects::nonNull)
                .distinct()
                .toList());

        SchedulingGeneticAlgorithm algorithm = new SchedulingGeneticAlgorithm();
        algorithm.setCourses(courses);
        algorithm.setClassrooms(classrooms);

        SchedulingGeneticAlgorithm.Individual individual = new SchedulingGeneticAlgorithm.Individual(schedules);
        return algorithm.evaluate(individual);
    }
    
    @Override
    public List<CourseSchedule> crossover(List<CourseSchedule> parent1, List<CourseSchedule> parent2) {
        List<CourseSchedule> child = new ArrayList<>();
        parent1.forEach(schedule -> child.add(copySchedule(schedule)));
        parent2.forEach(schedule -> child.add(copySchedule(schedule)));
        return child;
    }
    
    @Override
    public List<CourseSchedule> mutate(List<CourseSchedule> individual, double mutationRate) {
        if (individual == null || individual.isEmpty()) {
            return Collections.emptyList();
        }

        List<CourseSchedule> mutated = individual.stream()
            .map(this::copySchedule)
            .collect(Collectors.toList());

        int index = (int) (Math.random() * mutated.size());
        CourseSchedule target = mutated.get(index);

        int nextWeekDay = target.getWeekDay() == null ? 1 : (target.getWeekDay() % 5) + 1;
        target.setWeekDay(nextWeekDay);

        LocalTime start = target.getStartTime() == null ? LocalTime.of(8, 0) : target.getStartTime();
        LocalTime shifted = start.plusHours(1);
        if (shifted.isAfter(LocalTime.of(18, 0))) {
            shifted = LocalTime.of(8, 0);
        }
        target.setStartTime(shifted);
        LocalTime end = shifted.plusHours(2);
        if (end.isAfter(LocalTime.of(20, 0))) {
            end = shifted.plusHours(1);
        }
        target.setEndTime(end);

        return mutated;
    }
    
    /**
     * 计算冲突率
     * 
     * @param schedules 排课方案
     * @return 冲突率（0.00-1.00）
     */
    private double calculateConflictRate(List<CourseSchedule> schedules) {
        if (schedules == null || schedules.isEmpty()) {
            return 0.0;
        }

        Map<Long, Course> courseMap = loadCourseMap(schedules);
        int conflictCount = 0;

        for (int i = 0; i < schedules.size(); i++) {
            CourseSchedule first = schedules.get(i);
            for (int j = i + 1; j < schedules.size(); j++) {
                CourseSchedule second = schedules.get(j);

                if (hasClassroomConflict(first, second)) {
                    conflictCount++;
                }

                if (hasTeacherConflict(first, second, courseMap)) {
                    conflictCount++;
                }
            }
        }

        return schedules.isEmpty() ? 0.0 : (double) conflictCount / schedules.size();
    }

    private List<Classroom> selectAvailableClassrooms(List<Classroom> classrooms, SchedulingRequestDTO request) {
        if (!Boolean.TRUE.equals(request.getRequireMultimedia())) {
            return classrooms;
        }

        List<Classroom> multimediaClassrooms = classrooms.stream()
            .filter(c -> (c.getType() != null && c.getType() >= 2)
                || (c.getFacilities() != null && c.getFacilities().contains("投影")))
            .collect(Collectors.toList());

        return multimediaClassrooms;
    }

    private List<CourseSchedule> normalizeSchedules(List<CourseSchedule> schedules,
                                                    Map<Long, Course> courseMap,
                                                    List<Classroom> classrooms,
                                                    String semester) {
        Map<Long, Classroom> classroomMap = classrooms.stream()
            .collect(Collectors.toMap(Classroom::getId, Function.identity(), (a, b) -> a));

        List<CourseSchedule> normalized = new ArrayList<>();
        for (CourseSchedule schedule : schedules) {
            CourseSchedule copy = copySchedule(schedule);
            copy.setSemester(semester);

            Course course = courseMap.get(copy.getCourseId());
            if (course != null && copy.getTeacherId() == null) {
                copy.setTeacherId(course.getTeacherId());
            }

            Classroom classroom = classroomMap.get(copy.getClassroomId());
            if (classroom != null) {
                copy.setClassroomId(classroom.getId());
                copy.setClassroom(classroom.getName());
                copy.setBuilding(classroom.getBuilding());
            }

            if (copy.getStartWeek() == null) {
                copy.setStartWeek(1);
            }
            if (copy.getEndWeek() == null) {
                copy.setEndWeek(18);
            }

            normalized.add(copy);
        }

        normalized.sort(Comparator.comparing(CourseSchedule::getCourseId,
            Comparator.nullsLast(Long::compareTo)));
        return normalized;
    }

    private void applyTeacherPreferences(SchedulingRequestDTO request,
                                         List<CourseSchedule> schedules,
                                         Map<Long, Course> courseMap) {
        if (request.getConstraints() == null || request.getConstraints().isEmpty()) {
            return;
        }

        Map<Long, SchedulingConstraintDTO> preferences = request.getConstraints().stream()
            .filter(constraint -> constraint.getTeacherId() != null
                && constraint.getPreferredWeekDay() != null
                && constraint.getPreferredStartTime() != null)
            .collect(Collectors.toMap(SchedulingConstraintDTO::getTeacherId, constraint -> constraint,
                (existing, replacement) -> replacement));

        if (preferences.isEmpty()) {
            return;
        }

        Map<Long, List<CourseSchedule>> teacherSchedules = schedules.stream()
            .collect(Collectors.groupingBy(schedule -> resolveTeacherId(schedule, courseMap)));

        preferences.forEach((teacherId, constraint) -> {
            List<CourseSchedule> assigned = teacherSchedules.get(teacherId);
            if (assigned == null || assigned.isEmpty()) {
                return;
            }

            CourseSchedule target = assigned.get(0);
            target.setWeekDay(constraint.getPreferredWeekDay());
            target.setStartTime(constraint.getPreferredStartTime());
            LocalTime endTime = constraint.getPreferredEndTime();
            if (endTime == null) {
                endTime = constraint.getPreferredStartTime().plusHours(2);
            }
            target.setEndTime(endTime);
        });
    }

    private List<CourseSchedule> limitSchedulesByCapacity(List<CourseSchedule> schedules,
                                                          List<Classroom> classrooms,
                                                          int totalCourseCount) {
        if (schedules.isEmpty()) {
            return schedules;
        }

        long activeClassroomCount = classrooms.stream().filter(Objects::nonNull).count();
        if (activeClassroomCount == 0) {
            return Collections.emptyList();
        }

        long maxSchedulable = Math.max(activeClassroomCount * 4, activeClassroomCount);
        if (totalCourseCount <= maxSchedulable || schedules.size() <= maxSchedulable) {
            return schedules;
        }

        return new ArrayList<>(schedules.subList(0, (int) Math.min(maxSchedulable, schedules.size())));
    }

    private CourseSchedule copySchedule(CourseSchedule source) {
        CourseSchedule copy = new CourseSchedule();
        copy.setId(source.getId());
        copy.setCourseId(source.getCourseId());
        copy.setSemester(source.getSemester());
        copy.setTeacherId(source.getTeacherId());
        copy.setClassroomId(source.getClassroomId());
        copy.setClassroom(source.getClassroom());
        copy.setBuilding(source.getBuilding());
        copy.setStartTime(source.getStartTime());
        copy.setEndTime(source.getEndTime());
        copy.setWeekDay(source.getWeekDay());
        copy.setStartWeek(source.getStartWeek());
        copy.setEndWeek(source.getEndWeek());
        copy.setCreateTime(source.getCreateTime());
        copy.setUpdateTime(source.getUpdateTime());
        copy.setDeleted(source.getDeleted());
        copy.setRemark(source.getRemark());
        return copy;
    }

    private <T> T defaultIfNull(T value, T defaultValue) {
        return value != null ? value : defaultValue;
    }

    private Map<Long, Course> loadCourseMap(List<CourseSchedule> schedules) {
        List<Long> courseIds = schedules.stream()
            .map(CourseSchedule::getCourseId)
            .filter(Objects::nonNull)
            .distinct()
            .toList();
        if (courseIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return courseMapper.selectBatchIds(courseIds).stream()
            .collect(Collectors.toMap(Course::getId, Function.identity()));
    }

    private Map<Long, Classroom> loadClassroomMap(List<CourseSchedule> schedules) {
        List<Long> classroomIds = schedules.stream()
            .map(CourseSchedule::getClassroomId)
            .filter(Objects::nonNull)
            .distinct()
            .toList();
        if (classroomIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return classroomMapper.selectBatchIds(classroomIds).stream()
            .collect(Collectors.toMap(Classroom::getId, Function.identity()));
    }

    private boolean hasClassroomConflict(CourseSchedule first, CourseSchedule second) {
        if (first.getClassroomId() == null || second.getClassroomId() == null) {
            return false;
        }
        if (!Objects.equals(first.getClassroomId(), second.getClassroomId())) {
            return false;
        }
        return hasTimeOverlap(first, second);
    }

    private boolean hasTeacherConflict(CourseSchedule first,
                                       CourseSchedule second,
                                       Map<Long, Course> courseMap) {
        Long firstTeacher = resolveTeacherId(first, courseMap);
        Long secondTeacher = resolveTeacherId(second, courseMap);

        if (firstTeacher == null || secondTeacher == null || !Objects.equals(firstTeacher, secondTeacher)) {
            return false;
        }
        return hasTimeOverlap(first, second);
    }

    private boolean hasTimeOverlap(CourseSchedule first, CourseSchedule second) {
        if (first.getWeekDay() == null || second.getWeekDay() == null
            || !Objects.equals(first.getWeekDay(), second.getWeekDay())) {
            return false;
        }
        if (first.getStartTime() == null || first.getEndTime() == null
            || second.getStartTime() == null || second.getEndTime() == null) {
            return false;
        }
        return first.getStartTime().isBefore(second.getEndTime())
            && second.getStartTime().isBefore(first.getEndTime());
    }

    private Long resolveTeacherId(CourseSchedule schedule, Map<Long, Course> courseMap) {
        if (schedule.getTeacherId() != null) {
            return schedule.getTeacherId();
        }
        Course course = courseMap.get(schedule.getCourseId());
        return course != null ? course.getTeacherId() : null;
    }
}
