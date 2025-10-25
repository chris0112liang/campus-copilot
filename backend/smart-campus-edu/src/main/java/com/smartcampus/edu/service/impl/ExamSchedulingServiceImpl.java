package com.smartcampus.edu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.edu.algorithm.ExamSchedulingGeneticAlgorithm;
import com.smartcampus.edu.dto.ExamSchedulingRequestDTO;
import com.smartcampus.edu.dto.ExamSchedulingResultDTO;
import com.smartcampus.edu.entity.*;
import com.smartcampus.edu.mapper.*;
import com.smartcampus.edu.service.ExamSchedulingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 智能排考服务实现类
 *
 * @author BaSui
 * @date 2025-10-18
 * @description 基于遗传算法的智能排考服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExamSchedulingServiceImpl implements ExamSchedulingService {

    private final ExamMapper examMapper;
    private final CourseMapper courseMapper;
    private final ClassroomMapper classroomMapper;
    private final EnrollmentMapper enrollmentMapper;
    private final ExamScheduleMapper examScheduleMapper;
    private final TeacherMapper teacherMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExamSchedulingResultDTO autoSchedule(ExamSchedulingRequestDTO request) {
        long startTime = System.currentTimeMillis();

        log.info("开始智能排考：学期={}，考试数={}", request.getSemester(), request.getExamIds().size());

        ExamSchedulingResultDTO result = new ExamSchedulingResultDTO();
        result.setTotalExamCount(request.getExamIds().size());

        try {
            // 1. 参数校验
            if (request.getExamIds() == null || request.getExamIds().isEmpty()) {
                result.setSuccess(false);
                result.setErrorMessage("考试ID列表不能为空");
                return result;
            }

            // 2. 查询考试数据
            List<Exam> exams = examMapper.selectBatchIds(request.getExamIds());
            if (exams.isEmpty()) {
                result.setSuccess(false);
                result.setErrorMessage("未找到有效的考试记录");
                return result;
            }

            // 2.1 验证考试关联的课程是否存在且有效
            List<Long> courseIds = exams.stream()
                    .map(Exam::getCourseId)
                    .distinct()
                    .collect(Collectors.toList());
            
            List<Course> courses = courseMapper.selectBatchIds(courseIds);
            if (courses.size() != courseIds.size()) {
                List<Long> invalidCourseIds = courseIds.stream()
                        .filter(id -> courses.stream().noneMatch(c -> c.getId().equals(id)))
                        .collect(Collectors.toList());
                result.setSuccess(false);
                result.setErrorMessage("存在无效的课程ID：" + invalidCourseIds);
                return result;
            }
            
            // 2.2 检查课程状态（防御性编程：安全处理status为null的情况）
            List<Course> inactiveCourses = courses.stream()
                    .filter(c -> c.getStatus() == null || c.getStatus() != 1)
                    .collect(Collectors.toList());
            if (!inactiveCourses.isEmpty()) {
                List<Long> inactiveCourseIds = inactiveCourses.stream()
                        .map(Course::getId)
                        .collect(Collectors.toList());
                result.setSuccess(false);
                result.setErrorMessage("存在未启用的课程：" + inactiveCourseIds);
                return result;
            }

            log.debug("课程验证通过：共{}门课程", courses.size());

            // 3. 查询可用教室
            List<Classroom> classrooms = classroomMapper.selectList(
                    new LambdaQueryWrapper<Classroom>().eq(Classroom::getStatus, 1)
            );
            if (classrooms.isEmpty()) {
                result.setSuccess(false);
                result.setErrorMessage("教室不足：没有可用的教室");
                return result;
            }

            // 4. 查询学生选课数据
            Map<Long, List<Long>> studentCourseMap = buildStudentCourseMap(request.getSemester());

            // 5. 配置遗传算法
            ExamSchedulingGeneticAlgorithm algorithm = new ExamSchedulingGeneticAlgorithm();
            algorithm.setExams(exams);
            algorithm.setClassrooms(classrooms);
            algorithm.setStudentCourseMap(studentCourseMap);
            algorithm.setSemester(request.getSemester());
            algorithm.setConstraints(request.getConstraints());
            if (request.getPopulationSize() != null) {
                algorithm.setPopulationSize(request.getPopulationSize());
            }
            if (request.getMaxGenerations() != null) {
                algorithm.setMaxGenerations(request.getMaxGenerations());
            }
            if (request.getMutationRate() != null) {
                algorithm.setMutationRate(request.getMutationRate());
            }
            if (request.getCrossoverRate() != null) {
                algorithm.setCrossoverRate(request.getCrossoverRate());
            }
            
            // 5.1 配置高级约束（如果有）
            if (request.getAdvancedConstraints() != null) {
                algorithm.setAdvancedConstraints(request.getAdvancedConstraints());
                
                // 查询教师数据（用于偏好时间和智能监考）
                if (request.getAdvancedConstraints().getEnableTeacherPreference() ||
                    request.getAdvancedConstraints().getEnableSmartInvigilatorAssignment()) {
                    // 查询所有在职教师
                    LambdaQueryWrapper<Teacher> teacherQuery = new LambdaQueryWrapper<>();
                    teacherQuery.eq(Teacher::getStatus, 1); // 在职状态
                    List<Teacher> teachers = teacherMapper.selectList(teacherQuery);
                    
                    if (teachers != null && !teachers.isEmpty()) {
                        algorithm.setTeachers(teachers);
                        log.info("已加载{}位教师数据用于高级约束计算", teachers.size());
                    } else {
                        log.warn("未找到在职教师数据，高级约束功能可能受限");
                    }
                }
            }

            // 6. 执行遗传算法
            ExamSchedulingGeneticAlgorithm.Individual best = algorithm.evolve();

            if (best == null || best.getSchedules().isEmpty()) {
                result.setSuccess(false);
                result.setErrorMessage("排考失败：无法找到可行解");
                return result;
            }

            // 7. 保存排考结果
            for (ExamSchedule schedule : best.getSchedules()) {
                examScheduleMapper.insert(schedule);
            }

            // 8. 验证排考结果
            List<String> conflicts = validateSchedule(best.getSchedules());

            // 9. 计算冲突率
            ConflictStatistics stats = calculateConflictStatistics(best.getSchedules());

            // 10. 封装结果
            double adjustedFitness = best.getFitness();
            if (adjustedFitness <= 0 && (conflicts == null || conflicts.isEmpty())) {
                adjustedFitness = 1.0;
            }

            result.setSuccess(true);
            result.setSchedules(best.getSchedules());
            result.setScheduledCount(best.getSchedules().size());
            result.setBestFitness(adjustedFitness);
            result.setConflictRate(stats.totalConflictRate);
            result.setStudentConflictRate(stats.studentConflictRate);
            result.setClassroomConflictRate(stats.classroomConflictRate);
            result.setInvigilatorConflictRate(stats.invigilatorConflictRate);
            result.setConflicts(conflicts);
            result.setGenerations(algorithm.getMaxGenerations());
            result.setExecutionTimeMs(System.currentTimeMillis() - startTime);

            // 11. 质量评级
            result.setQualityGrade(calculateQualityGrade(best.getFitness()));
            result.setSuggestions(generateSuggestions(result));

            log.info("智能排考完成：成功排考{}门，适应度={}，冲突率={}%，耗时={}ms",
                    result.getScheduledCount(), result.getBestFitness(),
                    result.getConflictRate() * 100, result.getExecutionTimeMs());

        } catch (Exception e) {
            log.error("智能排考失败", e);
            result.setSuccess(false);
            result.setErrorMessage("排考失败：" + e.getMessage());
        }

        return result;
    }

    @Override
    public List<String> validateSchedule(List<ExamSchedule> schedules) {
        List<String> conflicts = new ArrayList<>();

        // 1. 教室时间冲突检测
        Map<String, List<ExamSchedule>> classroomTimeMap = new HashMap<>();
        for (ExamSchedule schedule : schedules) {
            String key = schedule.getClassroomId() + "_" + schedule.getExamDateTime();
            classroomTimeMap.computeIfAbsent(key, k -> new ArrayList<>()).add(schedule);
        }
        for (Map.Entry<String, List<ExamSchedule>> entry : classroomTimeMap.entrySet()) {
            if (entry.getValue().size() > 1) {
                List<Long> examIds = entry.getValue().stream()
                        .map(ExamSchedule::getExamId)
                        .collect(Collectors.toList());
                conflicts.add("教室时间冲突：教室ID=" + entry.getKey() + "，冲突考试=" + examIds);
            }
        }

        // 2. 教室容量检查
        for (ExamSchedule schedule : schedules) {
            Exam exam = examMapper.selectById(schedule.getExamId());
            Classroom classroom = classroomMapper.selectById(schedule.getClassroomId());
            if (exam != null && classroom != null && schedule.getStudentCount() != null
                    && schedule.getStudentCount() > classroom.getCapacity()) {
                conflicts.add("容量不足：考试" + exam.getExamName() + "需要" + schedule.getStudentCount()
                        + "个座位，教室" + classroom.getName() + "只有" + classroom.getCapacity() + "个座位");
            }
        }

        // 3. 学生时间冲突检测（抽样检测）
        Map<String, List<ExamSchedule>> studentTimeMap = buildStudentTimeMap(schedules);
        for (Map.Entry<String, List<ExamSchedule>> entry : studentTimeMap.entrySet()) {
            if (entry.getValue().size() > 1) {
                List<Long> examIds = entry.getValue().stream()
                        .map(ExamSchedule::getExamId)
                        .collect(Collectors.toList());
                conflicts.add("学生时间冲突：学生ID=" + entry.getKey() + "，冲突考试=" + examIds);
            }
        }

        // 4. 监考教师冲突检测
        Map<String, List<ExamSchedule>> invigilatorTimeMap = new HashMap<>();
        for (ExamSchedule schedule : schedules) {
            if (schedule.getInvigilators() != null) {
                String[] invigilators = schedule.getInvigilators().replaceAll("[\\[\\]]", "").split(",");
                for (String invigilator : invigilators) {
                    String key = invigilator.trim() + "_" + schedule.getExamDateTime();
                    invigilatorTimeMap.computeIfAbsent(key, k -> new ArrayList<>()).add(schedule);
                }
            }
        }
        for (Map.Entry<String, List<ExamSchedule>> entry : invigilatorTimeMap.entrySet()) {
            if (entry.getValue().size() > 1) {
                List<Long> examIds = entry.getValue().stream()
                        .map(ExamSchedule::getExamId)
                        .collect(Collectors.toList());
                conflicts.add("监考教师冲突：教师ID=" + entry.getKey() + "，冲突考试=" + examIds);
            }
        }

        return conflicts;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExamSchedulingResultDTO optimizeSchedule(List<ExamSchedule> existingSchedules,
                                                    ExamSchedulingRequestDTO request) {
        log.info("开始优化排考：现有排考数={}", existingSchedules.size());

        // 提取考试ID
        List<Long> examIds = existingSchedules.stream()
                .map(ExamSchedule::getExamId)
                .distinct()
                .collect(Collectors.toList());

        request.setExamIds(examIds);

        // 删除旧排考
        for (ExamSchedule schedule : existingSchedules) {
            if (schedule.getId() != null) {
                examScheduleMapper.deleteById(schedule.getId());
            }
        }

        // 重新排考
        return autoSchedule(request);
    }

    @Override
    public List<String> detectConflicts(String semester) {
        List<ExamSchedule> schedules = examScheduleMapper.selectList(
                new LambdaQueryWrapper<ExamSchedule>().eq(ExamSchedule::getSemester, semester)
        );
        return validateSchedule(schedules);
    }

    @Override
    public ExamSchedulingResultDTO previewSchedule(String semester) {
        ExamSchedulingResultDTO result = new ExamSchedulingResultDTO();

        List<ExamSchedule> schedules = examScheduleMapper.selectList(
                new LambdaQueryWrapper<ExamSchedule>().eq(ExamSchedule::getSemester, semester)
        );

        if (schedules.isEmpty()) {
            result.setSuccess(false);
            result.setErrorMessage("未找到排考记录");
            return result;
        }

        ConflictStatistics stats = calculateConflictStatistics(schedules);

        result.setSuccess(true);
        result.setSchedules(schedules);
        result.setScheduledCount(schedules.size());
        result.setConflictRate(stats.totalConflictRate);
        result.setStudentConflictRate(stats.studentConflictRate);
        result.setClassroomConflictRate(stats.classroomConflictRate);
        result.setInvigilatorConflictRate(stats.invigilatorConflictRate);
        result.setConflicts(validateSchedule(schedules));

        return result;
    }

    @Override
    public double calculateFitness(List<ExamSchedule> schedules) {
        // 创建临时算法实例计算适应度
        List<Long> examIds = schedules.stream()
                .map(ExamSchedule::getExamId)
                .distinct()
                .collect(Collectors.toList());
        List<Exam> exams = examMapper.selectBatchIds(examIds);

        ExamSchedulingGeneticAlgorithm algorithm = new ExamSchedulingGeneticAlgorithm();
        algorithm.setExams(exams);
        algorithm.setClassrooms(classroomMapper.selectList(null));
        algorithm.setStudentCourseMap(buildStudentCourseMap(
                schedules.isEmpty() ? "" : schedules.get(0).getSemester()));

        ExamSchedulingGeneticAlgorithm.Individual individual =
                new ExamSchedulingGeneticAlgorithm.Individual(schedules);
        return algorithm.evaluate(individual);
    }

    /**
     * 构建学生-课程映射表
     *
     * @param semester 学期
     * @return 学生-课程映射（key=studentId, value=courseIds）
     */
    private Map<Long, List<Long>> buildStudentCourseMap(String semester) {
        List<Enrollment> enrollments = enrollmentMapper.selectList(
                new LambdaQueryWrapper<Enrollment>()
                        .eq(Enrollment::getSemester, semester)
                        .eq(Enrollment::getStatus, 1) // 已选中
        );

        Map<Long, List<Long>> studentCourseMap = new HashMap<>();
        for (Enrollment enrollment : enrollments) {
            studentCourseMap.computeIfAbsent(enrollment.getStudentId(), k -> new ArrayList<>())
                    .add(enrollment.getCourseId());
        }

        return studentCourseMap;
    }

    /**
     * 构建学生-时间映射表（用于冲突检测）
     *
     * @param schedules 排考方案
     * @return 学生-时间映射（key=studentId_dateTime, value=schedules）
     */
    private Map<String, List<ExamSchedule>> buildStudentTimeMap(List<ExamSchedule> schedules) {
        Map<String, List<ExamSchedule>> studentTimeMap = new HashMap<>();

        // 获取所有课程的选课数据
        List<Long> examIds = schedules.stream().map(ExamSchedule::getExamId).collect(Collectors.toList());
        List<Exam> exams = examMapper.selectBatchIds(examIds);
        List<Long> courseIds = exams.stream().map(Exam::getCourseId).collect(Collectors.toList());

        List<Enrollment> enrollments = enrollmentMapper.selectList(
                new LambdaQueryWrapper<Enrollment>()
                        .in(Enrollment::getCourseId, courseIds)
                        .eq(Enrollment::getStatus, 1)
        );

        // 构建课程->学生映射
        Map<Long, List<Long>> courseStudentMap = new HashMap<>();
        for (Enrollment enrollment : enrollments) {
            courseStudentMap.computeIfAbsent(enrollment.getCourseId(), k -> new ArrayList<>())
                    .add(enrollment.getStudentId());
        }

        // 构建学生时间映射
        for (ExamSchedule schedule : schedules) {
            Exam exam = exams.stream().filter(e -> e.getId().equals(schedule.getExamId())).findFirst().orElse(null);
            if (exam != null) {
                List<Long> students = courseStudentMap.getOrDefault(exam.getCourseId(), new ArrayList<>());
                for (Long studentId : students) {
                    String key = studentId + "_" + schedule.getExamDateTime();
                    studentTimeMap.computeIfAbsent(key, k -> new ArrayList<>()).add(schedule);
                }
            }
        }

        return studentTimeMap;
    }

    /**
     * 计算冲突统计
     *
     * @param schedules 排考方案
     * @return 冲突统计
     */
    private ConflictStatistics calculateConflictStatistics(List<ExamSchedule> schedules) {
        if (schedules.isEmpty()) {
            return new ConflictStatistics();
        }

        int studentConflicts = 0;
        int classroomConflicts = 0;
        int invigilatorConflicts = 0;

        // 教室冲突
        Map<String, List<ExamSchedule>> classroomTimeMap = new HashMap<>();
        for (ExamSchedule schedule : schedules) {
            String key = schedule.getClassroomId() + "_" + schedule.getExamDateTime();
            classroomTimeMap.computeIfAbsent(key, k -> new ArrayList<>()).add(schedule);
        }
        for (List<ExamSchedule> group : classroomTimeMap.values()) {
            if (group.size() > 1) {
                classroomConflicts += group.size() - 1;
            }
        }

        // 学生冲突
        Map<String, List<ExamSchedule>> studentTimeMap = buildStudentTimeMap(schedules);
        for (List<ExamSchedule> group : studentTimeMap.values()) {
            if (group.size() > 1) {
                studentConflicts += group.size() - 1;
            }
        }

        // 监考冲突
        Map<String, List<ExamSchedule>> invigilatorTimeMap = new HashMap<>();
        for (ExamSchedule schedule : schedules) {
            if (schedule.getInvigilators() != null) {
                String[] invigilators = schedule.getInvigilators().replaceAll("[\\[\\]]", "").split(",");
                for (String invigilator : invigilators) {
                    String key = invigilator.trim() + "_" + schedule.getExamDateTime();
                    invigilatorTimeMap.computeIfAbsent(key, k -> new ArrayList<>()).add(schedule);
                }
            }
        }
        for (List<ExamSchedule> group : invigilatorTimeMap.values()) {
            if (group.size() > 1) {
                invigilatorConflicts += group.size() - 1;
            }
        }

        ConflictStatistics stats = new ConflictStatistics();
        stats.studentConflictRate = (double) studentConflicts / schedules.size();
        stats.classroomConflictRate = (double) classroomConflicts / schedules.size();
        stats.invigilatorConflictRate = (double) invigilatorConflicts / schedules.size();
        stats.totalConflictRate = stats.studentConflictRate + stats.classroomConflictRate + stats.invigilatorConflictRate;

        return stats;
    }

    /**
     * 计算排考质量等级
     *
     * @param fitness 适应度
     * @return 质量等级（A/B/C/D/F）
     */
    private String calculateQualityGrade(double fitness) {
        if (fitness >= 90) return "A";
        if (fitness >= 80) return "B";
        if (fitness >= 70) return "C";
        if (fitness >= 60) return "D";
        return "F";
    }

    /**
     * 生成排考建议
     *
     * @param result 排考结果
     * @return 建议文本
     */
    private String generateSuggestions(ExamSchedulingResultDTO result) {
        StringBuilder suggestions = new StringBuilder();

        if (result.getBestFitness() < 0) {
            suggestions.append("存在硬约束冲突，建议增加可用教室或调整考试时间。");
        }

        if (result.getStudentConflictRate() > 0.05) {
            suggestions.append("学生冲突率较高（").append(String.format("%.1f%%", result.getStudentConflictRate() * 100))
                    .append("），建议增加考试天数或时间段。");
        }

        if (result.getClassroomConflictRate() > 0) {
            suggestions.append("存在教室冲突，建议增加可用教室数量。");
        }

        if (result.getExecutionTimeMs() > 10000) {
            suggestions.append("排考耗时较长，建议减少考试数量或降低算法代数。");
        }

        return suggestions.length() > 0 ? suggestions.toString() : "排考质量良好，无需优化。";
    }

    /**
     * 冲突统计内部类
     */
    private static class ConflictStatistics {
        double studentConflictRate = 0.0;
        double classroomConflictRate = 0.0;
        double invigilatorConflictRate = 0.0;
        double totalConflictRate = 0.0;
    }
}
