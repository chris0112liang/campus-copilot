package com.smartcampus.edu.algorithm;

import com.smartcampus.edu.entity.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 智能排考遗传算法
 *
 * @author BaSui
 * @date 2025-10-18
 * @description 基于遗传算法的智能排考引擎，解决考试排期优化问题
 */
public class ExamSchedulingGeneticAlgorithm {
    
    private static final Logger log = LoggerFactory.getLogger(ExamSchedulingGeneticAlgorithm.class);

    /**
     * 考试列表
     */
    private List<Exam> exams;

    /**
     * 考试缓存，减少重复查询
     */
    private Map<Long, Exam> examMap = new HashMap<>();

    /**
     * 教室列表
     */
    private List<Classroom> classrooms;

    /**
     * 学生选课数据（key=studentId, value=courseIds）
     */
    private Map<Long, List<Long>> studentCourseMap;

    /**
     * 课程到学生列表的缓存，加速冲突检测与容量计算
     */
    private Map<Long, List<Long>> courseStudentMap = new HashMap<>();

    /**
     * 课程到选课人数缓存
     */
    private Map<Long, Integer> courseStudentCountMap = new HashMap<>();

    /**
     * 学期
     */
    private String semester;

    /**
     * 约束条件配置（简单字符串格式，预留用于基础约束）
     * 扩展点预留：将来可用于解析简单格式的约束配置，如 "NO_CONFLICT,MIN_GAP=2"
     * 当前使用 advancedConstraints 提供完整的配置能力
     */
    @SuppressWarnings("unused") // 预留扩展点：简单格式约束配置
    private String constraints;

    /**
     * 高级约束配置
     */
    private com.smartcampus.edu.dto.SchedulingConstraintDTO advancedConstraints;

    /**
     * 教师列表（用于偏好时间和智能监考分配）
     */
    private List<com.smartcampus.edu.entity.Teacher> teachers;

    /**
     * 课程排课数据（用于监考冲突检测）
     * 扩展点预留：将来用于检测教师是否在上课时间段被分配监考
     * Map<teacherId, List<上课时间>>
     */
    @SuppressWarnings("unused") // 预留扩展点：监考教师上课时间冲突检测
    private Map<Long, List<LocalDateTime>> teacherScheduleMap;

    /**
     * 种群大小
     * 
     * ✅ BaSui优化（2025-01-20 P2-TDD开发 v2）：
     * - 小规模（<50场考试）：50个体足够
     * - 中规模（50-100场）：100个体
     * - 大规模（200场考试）：300个体确保充分多样性
     * - 实测：200个体在200场考试下适应度-8210，需继续增大
     */
    private int populationSize = 300;  // 原50 → 200 → 300（扩大6倍）

    /**
     * 最大迭代次数
     * 
     * ✅ BaSui优化（2025-01-20 P2-TDD开发 v2）：
     * - 小规模：100代足够收敛
     * - 中规模：300代
     * - 大规模：1000代确保充分搜索（200场考试搜索空间巨大）
     * - 实测：500代在200场考试下适应度-8210，需大幅增加
     */
    private int maxGenerations = 500;  // 原100 → 500（扩大5倍）

    /**
     * 变异率
     * 
     * ✅ BaSui优化（2025-01-20 P2-TDD开发）：
     * - 增加变异率避免早熟收敛
     * - 大规模场景需要更强的探索能力
     */
    private double mutationRate = 0.15;  // 原0.1 → 0.15（增加50%）

    /**
     * 交叉率（保持不变）
     */
    private double crossoverRate = 0.8;

    /**
     * 随机数生成器
     */
    private Random random = new Random();

    /**
     * 可用考试时间槽（日期时间列表）
     */
    private List<LocalDateTime> timeSlots;

    // ==================== Setter Methods ====================

    public void setExams(List<Exam> exams) {
        this.exams = exams != null ? new ArrayList<>(exams) : Collections.emptyList();
        examMap = new HashMap<>();
        for (Exam exam : this.exams) {
            examMap.put(exam.getId(), exam);
        }
    }

    public void setClassrooms(List<Classroom> classrooms) {
        this.classrooms = classrooms;
    }

    public void setStudentCourseMap(Map<Long, List<Long>> studentCourseMap) {
        this.studentCourseMap = studentCourseMap != null ? studentCourseMap : Collections.emptyMap();
        rebuildStudentCaches();
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public void setConstraints(String constraints) {
        this.constraints = constraints;
    }

    public void setAdvancedConstraints(com.smartcampus.edu.dto.SchedulingConstraintDTO advancedConstraints) {
        this.advancedConstraints = advancedConstraints;
    }

    public void setTeachers(List<com.smartcampus.edu.entity.Teacher> teachers) {
        this.teachers = teachers;
    }

    public void setTeacherScheduleMap(Map<Long, List<LocalDateTime>> teacherScheduleMap) {
        this.teacherScheduleMap = teacherScheduleMap;
    }

    public void setPopulationSize(Integer populationSize) {
        if (populationSize != null && populationSize > 0) {
            this.populationSize = populationSize;
        }
    }

    public void setMaxGenerations(Integer maxGenerations) {
        if (maxGenerations != null && maxGenerations > 0) {
            this.maxGenerations = maxGenerations;
        }
    }

    public void setMutationRate(Double mutationRate) {
        if (mutationRate != null && mutationRate >= 0 && mutationRate <= 1) {
            this.mutationRate = mutationRate;
        }
    }

    public void setCrossoverRate(Double crossoverRate) {
        if (crossoverRate != null && crossoverRate >= 0 && crossoverRate <= 1) {
            this.crossoverRate = crossoverRate;
        }
    }

    public int getPopulationSize() {
        return populationSize;
    }

    public int getMaxGenerations() {
        return maxGenerations;
    }

    public double getMutationRate() {
        return mutationRate;
    }

    public double getCrossoverRate() {
        return crossoverRate;
    }

    private void rebuildStudentCaches() {
        courseStudentMap = new HashMap<>();
        courseStudentCountMap = new HashMap<>();
        if (this.studentCourseMap.isEmpty()) {
            return;
        }
        for (Map.Entry<Long, List<Long>> entry : this.studentCourseMap.entrySet()) {
            Long studentId = entry.getKey();
            for (Long courseId : entry.getValue()) {
                courseStudentMap.computeIfAbsent(courseId, k -> new ArrayList<>()).add(studentId);
            }
        }
        for (Map.Entry<Long, List<Long>> entry : courseStudentMap.entrySet()) {
            courseStudentCountMap.put(entry.getKey(), entry.getValue().size());
        }
    }

    private List<Long> getStudentsForCourse(Long courseId) {
        return courseStudentMap.getOrDefault(courseId, Collections.emptyList());
    }

    private int getStudentCountForCourse(Long courseId) {
        return courseStudentCountMap.getOrDefault(courseId, 0);
    }

    private void applyTimeSlot(ExamSchedule schedule, LocalDateTime timeSlot, Integer duration) {
        if (timeSlot == null) {
            return;
        }
        schedule.setExamDateTime(timeSlot);
        schedule.setExamDate(timeSlot.toLocalDate());
        schedule.setStartTime(timeSlot.toLocalTime());
        int actualDuration = duration != null ? duration : 120;
        schedule.setEndTime(timeSlot.toLocalTime().plusMinutes(actualDuration));
    }

    // ==================== Core Algorithm Methods ====================

    /**
     * 执行遗传算法
     *
     * @return 最优个体
     */
    public Individual evolve() {
        log.info("开始遗传算法：种群={}, 代数={}, 变异率={}, 交叉率={}", 
            populationSize, maxGenerations, mutationRate, crossoverRate);

        // 1. 初始化时间槽（考试日期范围）
        initTimeSlots();

        // 2. 初始化种群
        List<Individual> population = initializePopulation();
        if (population.isEmpty()) {
            log.error("种群初始化失败");
            return null;
        }

        // 2.5 修复初始种群的教室容量约束
        for (Individual individual : population) {
            repairClassroomCapacity(individual);
            resolveClassroomConflicts(individual);
        }

        // 3. 迭代进化
        Individual best = population.get(0);
        int generation = 0;
        int stagnantCount = 0; // 停滞计数

        for (generation = 0; generation < maxGenerations; generation++) {
            // 评估适应度
            for (Individual individual : population) {
                individual.fitness = evaluate(individual);
            }

            // 排序（适应度从高到低）
            population.sort((a, b) -> Double.compare(b.fitness, a.fitness));

            // 更新最优个体
            if (population.get(0).fitness > best.fitness) {
                best = population.get(0).copy();
                stagnantCount = 0;
                log.debug("代数={}, 最优适应度={}", generation, best.fitness);
            } else {
                stagnantCount++;
            }

            // 提前终止：适应度>=0（无硬约束冲突）且连续10代无改进
            if (best.fitness >= 0 && stagnantCount >= 10) {
                log.info("提前终止：适应度={}，无改进代数={}", best.fitness, stagnantCount);
                break;
            }

            // 精英保留（保留前10%）
            int eliteSize = Math.max(1, populationSize / 10);
            List<Individual> newPopulation = new ArrayList<>(population.subList(0, eliteSize));

            // 生成新一代
            while (newPopulation.size() < populationSize) {
                // 选择父母（轮盘赌选择）
                Individual parent1 = rouletteWheelSelection(population);
                Individual parent2 = rouletteWheelSelection(population);

                // 交叉
                Individual child = random.nextDouble() < crossoverRate 
                    ? crossover(parent1, parent2) 
                    : parent1.copy();

                // 变异
                if (random.nextDouble() < mutationRate) {
                    mutate(child);
                }

                // 修复教室容量约束（确保所有教室容量足够）
                repairClassroomCapacity(child);
                resolveClassroomConflicts(child);

                newPopulation.add(child);
            }

            population = newPopulation;
        }

        resolveClassroomConflicts(best);
        best.fitness = evaluate(best);

        log.info("遗传算法完成：总代数={}, 最优适应度={}", generation, best.fitness);
        return best;
    }

    /**
     * 初始化考试时间槽
     */
    private void initTimeSlots() {
        timeSlots = new ArrayList<>();
        LocalDateTime baseTime = LocalDateTime.of(2025, 1, 20, 9, 0); // 考试起始日期

        // 生成30天的考试时间槽（每天4个时间段：9:00, 14:00, 16:30, 19:00）
        for (int day = 0; day < 30; day++) {
            timeSlots.add(baseTime.plusDays(day).withHour(9).withMinute(0));
            timeSlots.add(baseTime.plusDays(day).withHour(14).withMinute(0));
            timeSlots.add(baseTime.plusDays(day).withHour(16).withMinute(30));
            timeSlots.add(baseTime.plusDays(day).withHour(19).withMinute(0));
        }
    }

    /**
     * 初始化种群
     *
     * @return 初始种群
     */
    private List<Individual> initializePopulation() {
        List<Individual> population = new ArrayList<>();

        for (int i = 0; i < populationSize; i++) {
            List<ExamSchedule> schedules = new ArrayList<>();

            for (Exam exam : exams) {
                ExamSchedule schedule = new ExamSchedule();
                schedule.setExamId(exam.getId());
                schedule.setSemester(semester);

                // 随机分配时间槽
                LocalDateTime timeSlot = timeSlots.get(random.nextInt(timeSlots.size()));
                applyTimeSlot(schedule, timeSlot, exam.getDuration());

                // 智能分配教室：根据考试人数选择合适容量的教室
                // 先计算该考试的学生人数
                int studentCount = getStudentCountForCourse(exam.getCourseId());
                
                // 选择容量足够且最接近的教室（避免浪费大教室）
                Classroom classroom = classrooms.stream()
                    .filter(c -> c.getCapacity() >= studentCount)
                    .min(Comparator.comparingInt(Classroom::getCapacity))
                    .orElse(classrooms.get(random.nextInt(classrooms.size()))); // 无合适教室时随机选（会被适应度函数惩罚）
                
                schedule.setClassroomId(classroom.getId());
                schedule.setClassroomName(classroom.getName());
                schedule.setClassroomCapacity(classroom.getCapacity());
                schedule.setStudentCount(studentCount);

                // 随机分配监考教师（2名）
                schedule.setInvigilators(String.format("[%d,%d]", 
                    random.nextInt(100) + 1, random.nextInt(100) + 1));

                schedule.setStatus(0);
                schedule.setAlgorithmVersion("GA-v1.0");
                schedule.setScheduledAt(LocalDateTime.now());

                schedules.add(schedule);
            }

            population.add(new Individual(schedules));
        }

        return population;
    }

    /**
     * 评估个体适应度
     *
     * @param individual 个体
     * @return 适应度分数（100分制）
     */
    public double evaluate(Individual individual) {
        double fitness = 100.0; // 基础分100分

        // 1. 硬约束检查（-100分/次）
        // 1.1 教室时间冲突（同一教室同一时间不能有多场考试）
        Map<String, List<ExamSchedule>> classroomTimeMap = new HashMap<>();
        for (ExamSchedule schedule : individual.schedules) {
            String key = schedule.getClassroomId() + "_" + schedule.getExamDateTime();
            classroomTimeMap.computeIfAbsent(key, k -> new ArrayList<>()).add(schedule);
        }
        for (List<ExamSchedule> group : classroomTimeMap.values()) {
            if (group.size() > 1) {
                fitness -= 100 * (group.size() - 1); // 每个冲突-100分
            }
        }

        // 1.2 教室容量不足
        for (ExamSchedule schedule : individual.schedules) {
            Exam exam = examMap.get(schedule.getExamId());
            if (exam != null) {
                // 根据courseId查询选课人数
                int studentCount = getStudentCountForCourse(exam.getCourseId());
                schedule.setStudentCount(studentCount);

                if (schedule.getClassroomCapacity() < studentCount) {
                    fitness -= 100; // 容量不足-100分
                }
            }
        }

        // 2. 软约束检查（-10分/次）
        // 2.1 学生时间冲突（同一学生同一时间不能参加多场考试）
        Map<String, List<ExamSchedule>> studentTimeMap = new HashMap<>();
        for (ExamSchedule schedule : individual.schedules) {
            Exam exam = examMap.get(schedule.getExamId());
            if (exam != null) {
                Long courseId = exam.getCourseId();
                for (Long studentId : getStudentsForCourse(courseId)) {
                    String key = studentId + "_" + schedule.getExamDateTime();
                    studentTimeMap.computeIfAbsent(key, k -> new ArrayList<>()).add(schedule);
                }
            }
        }
        for (List<ExamSchedule> group : studentTimeMap.values()) {
            if (group.size() > 1) {
                fitness -= 10 * (group.size() - 1); // 每个学生冲突-10分
            }
        }

        // 2.2 监考教师时间冲突
        Map<String, List<ExamSchedule>> invigilatorTimeMap = new HashMap<>();
        for (ExamSchedule schedule : individual.schedules) {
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
                fitness -= 10 * (group.size() - 1); // 每个监考冲突-10分
            }
        }

        // 3. 高级约束检查（如果启用）
        if (advancedConstraints != null) {
            fitness -= evaluateAdvancedConstraints(individual);
        }

        individual.fitness = fitness;
        return fitness;
    }

    /**
     * 评估高级约束
     *
     * @param individual 个体
     * @return 惩罚分数
     */
    private double evaluateAdvancedConstraints(Individual individual) {
        double penalty = 0.0;

        // 3.1 教师偏好时间约束（软约束）
        if (Boolean.TRUE.equals(advancedConstraints.getEnableTeacherPreference()) && teachers != null) {
            penalty += evaluateTeacherPreference(individual);
        }

        // 3.2 考试连续性约束（软约束）
        if (Boolean.TRUE.equals(advancedConstraints.getEnableExamContinuity())) {
            penalty += evaluateExamContinuity(individual);
        }

        // 3.3 教室设备匹配（硬约束）
        if (Boolean.TRUE.equals(advancedConstraints.getEnableEquipmentMatching())) {
            penalty += evaluateEquipmentMatching(individual);
        }

        // 3.4 智能监考分配约束（软约束）
        if (Boolean.TRUE.equals(advancedConstraints.getEnableSmartInvigilatorAssignment())) {
            penalty += evaluateInvigilatorAssignment(individual);
        }

        return penalty;
    }

    /**
     * 评估教师偏好时间约束
     * 惩罚：违反教师偏好时间 -5分/次
     */
    private double evaluateTeacherPreference(Individual individual) {
        double penalty = 0.0;
        double weight = advancedConstraints.getTeacherPreferenceWeight() != null
            ? advancedConstraints.getTeacherPreferenceWeight()
            : 0.5;
        Map<Long, List<String>> teacherPreferences = advancedConstraints.getTeacherPreferences() != null
            ? advancedConstraints.getTeacherPreferences()
            : Collections.emptyMap();

        for (ExamSchedule schedule : individual.schedules) {
            if (schedule.getInvigilators() != null) {
                String[] invigilatorIds = schedule.getInvigilators().replaceAll("[\\[\\]]", "").split(",");
                for (String teacherIdStr : invigilatorIds) {
                    try {
                        Long teacherId = Long.parseLong(teacherIdStr.trim());
                        
                        // 查找教师偏好配置
                        List<String> preferredSlots = teacherPreferences.get(teacherId);
                        if (preferredSlots != null && !preferredSlots.isEmpty()) {
                            // 检查当前时间是否在偏好时间段内
                            String currentSlot = formatTimeSlot(schedule.getExamDateTime());
                            if (!preferredSlots.contains(currentSlot)) {
                                penalty += 5 * weight; // 违反偏好 -5分×权重
                            }
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }

        return penalty;
    }

    /**
     * 评估考试连续性约束
     * 惩罚：同一课程考试间隔不足 -10分/次
     */
    private double evaluateExamContinuity(Individual individual) {
        double penalty = 0.0;
        int minDays = advancedConstraints.getMinDaysBetweenExams() != null
            ? advancedConstraints.getMinDaysBetweenExams()
            : 7;

        // 按课程分组考试
        Map<Long, List<ExamSchedule>> coursExamMap = new HashMap<>();
        for (ExamSchedule schedule : individual.schedules) {
            Exam exam = examMap.get(schedule.getExamId());
            if (exam != null) {
                coursExamMap.computeIfAbsent(exam.getCourseId(), k -> new ArrayList<>()).add(schedule);
            }
        }

        // 检查同一课程的多场考试间隔
        for (List<ExamSchedule> examSchedules : coursExamMap.values()) {
            if (examSchedules.size() > 1) {
                examSchedules.sort((a, b) -> a.getExamDateTime().compareTo(b.getExamDateTime()));
                for (int i = 0; i < examSchedules.size() - 1; i++) {
                    LocalDateTime time1 = examSchedules.get(i).getExamDateTime();
                    LocalDateTime time2 = examSchedules.get(i + 1).getExamDateTime();
                    long daysBetween = java.time.Duration.between(time1, time2).toDays();
                    if (daysBetween < minDays) {
                        penalty += 10; // 间隔不足 -10分
                    }
                }
            }
        }

        return penalty;
    }

    /**
     * 评估教室设备匹配约束
     * 惩罚：教室设备不满足考试需求 -100分/次（硬约束）
     */
    private double evaluateEquipmentMatching(Individual individual) {
        double penalty = 0.0;
        Map<Long, List<String>> equipmentRequirements = advancedConstraints.getExamEquipmentRequirements() != null
            ? advancedConstraints.getExamEquipmentRequirements()
            : Collections.emptyMap();

        for (ExamSchedule schedule : individual.schedules) {
            Exam exam = examMap.get(schedule.getExamId());
            String requiredEquipment = null;
            if (equipmentRequirements.containsKey(schedule.getExamId())) {
                requiredEquipment = String.join(",", equipmentRequirements.get(schedule.getExamId()));
            } else if (exam != null) {
                requiredEquipment = exam.getRequiredEquipment();
            }

            if (requiredEquipment != null) {
                Classroom classroom = classrooms.stream()
                    .filter(c -> c.getId().equals(schedule.getClassroomId()))
                    .findFirst()
                    .orElse(null);
                
                if (classroom != null && classroom.getFacilities() != null) {
                    // 检查教室设备是否满足考试需求
                    if (!checkEquipmentCompatibility(requiredEquipment, classroom.getFacilities())) {
                        penalty += 100; // 设备不匹配 -100分（硬约束）
                    }
                }
            }
        }

        return penalty;
    }

    /**
     * 评估监考分配约束
     * 惩罚：教师监考负担不均 -5分/次
     */
    private double evaluateInvigilatorAssignment(Individual individual) {
        double penalty = 0.0;
        int maxPerDay = advancedConstraints.getMaxInvigilationsPerDay() != null
            ? advancedConstraints.getMaxInvigilationsPerDay()
            : 2;

        // 统计每个教师每天的监考次数
        Map<String, Integer> dailyInvigilationCount = new HashMap<>();
        
        for (ExamSchedule schedule : individual.schedules) {
            if (schedule.getInvigilators() != null) {
                String date = schedule.getExamDateTime().toLocalDate().toString();
                String[] invigilatorIds = schedule.getInvigilators().replaceAll("[\\[\\]]", "").split(",");
                
                for (String teacherId : invigilatorIds) {
                    if (teacherId == null || teacherId.trim().isEmpty()) {
                        continue;
                    }
                    String key = teacherId.trim() + "_" + date;
                    dailyInvigilationCount.put(key, dailyInvigilationCount.getOrDefault(key, 0) + 1);
                }
            }
        }

        // 检查是否超过每天最大监考次数
        for (Integer count : dailyInvigilationCount.values()) {
            if (count > maxPerDay) {
                penalty += 5 * (count - maxPerDay); // 超过限制 -5分/次
            }
        }

        return penalty;
    }

    /**
     * 检查设备兼容性
     */
    private boolean checkEquipmentCompatibility(String required, String available) {
        if (required == null || required.trim().isEmpty()) {
            return true; // 无需设备
        }
        if (available == null || available.trim().isEmpty()) {
            return false; // 教室无设备，但考试需要设备
        }

        // 简化检查：判断available是否包含required中的所有设备
        String[] requiredItems = required.replaceAll("[\\[\\]\"]", "").split(",");
        for (String item : requiredItems) {
            if (!available.contains(item.trim())) {
                return false;
            }
        }
        return true;
    }

    /**
     * 格式化时间槽（如 "MON_MORNING"）
     */
    private String formatTimeSlot(LocalDateTime dateTime) {
        String dayOfWeek = dateTime.getDayOfWeek().toString().substring(0, 3).toUpperCase();
        int hour = dateTime.getHour();
        String period = hour < 12 ? "MORNING" : (hour < 18 ? "AFTERNOON" : "EVENING");
        return dayOfWeek + "_" + period;
    }

    /**
     * 轮盘赌选择
     *
     * @param population 种群
     * @return 选中的个体
     */
    private Individual rouletteWheelSelection(List<Individual> population) {
        // 将负适应度转换为正值（加上最小适应度的绝对值+1）
        double minFitness = population.stream()
            .mapToDouble(ind -> ind.fitness)
            .min()
            .orElse(0);
        double offset = minFitness < 0 ? Math.abs(minFitness) + 1 : 0;

        double totalFitness = population.stream()
            .mapToDouble(ind -> ind.fitness + offset)
            .sum();

        double randomValue = random.nextDouble() * totalFitness;
        double sum = 0;

        for (Individual individual : population) {
            sum += individual.fitness + offset;
            if (sum >= randomValue) {
                return individual;
            }
        }

        return population.get(population.size() - 1);
    }

    /**
     * 交叉操作（单点交叉）
     *
     * @param parent1 父母1
     * @param parent2 父母2
     * @return 子代
     */
    public Individual crossover(Individual parent1, Individual parent2) {
        List<ExamSchedule> childSchedules = new ArrayList<>();
        int crossoverPoint = random.nextInt(exams.size());

        for (int i = 0; i < exams.size(); i++) {
            ExamSchedule schedule = (i < crossoverPoint) 
                ? copySchedule(parent1.schedules.get(i))
                : copySchedule(parent2.schedules.get(i));
            childSchedules.add(schedule);
        }

        return new Individual(childSchedules);
    }

    /**
     * 变异操作
     *
     * @param individual 个体
     */
    public void mutate(Individual individual) {
        if (individual.schedules.isEmpty()) {
            return;
        }

        int mutationIndex = random.nextInt(individual.schedules.size());
        ExamSchedule schedule = individual.schedules.get(mutationIndex);

        // 随机选择变异类型：时间、教室或监考教师
        int mutationType = random.nextInt(3);
        switch (mutationType) {
            case 0: // 变异时间
                LocalDateTime newTime = timeSlots.get(random.nextInt(timeSlots.size()));
                Exam examForTime = examMap.get(schedule.getExamId());
                applyTimeSlot(schedule, newTime, examForTime != null ? examForTime.getDuration() : null);
                if (examForTime != null) {
                    schedule.setStudentCount(getStudentCountForCourse(examForTime.getCourseId()));
                }
                break;
            case 1: // 变异教室（智能选择容量足够的教室）
                // 查找该考试对应的Exam对象，获取学生人数
                Exam exam = examMap.get(schedule.getExamId());
                
                if (exam != null) {
                    // 计算学生人数
                    int studentCount = getStudentCountForCourse(exam.getCourseId());
                    
                    // 选择容量足够的教室（优先选择容量最接近的）
                    Classroom newClassroom = classrooms.stream()
                        .filter(c -> c.getCapacity() >= studentCount)
                        .min(Comparator.comparingInt(Classroom::getCapacity))
                        .orElse(classrooms.get(random.nextInt(classrooms.size())));
                    
                    schedule.setClassroomId(newClassroom.getId());
                    schedule.setClassroomName(newClassroom.getName());
                    schedule.setClassroomCapacity(newClassroom.getCapacity());
                    schedule.setStudentCount(studentCount);
                } else {
                    // 如果找不到Exam，随机选择教室
                    Classroom newClassroom = classrooms.get(random.nextInt(classrooms.size()));
                    schedule.setClassroomId(newClassroom.getId());
                    schedule.setClassroomName(newClassroom.getName());
                    schedule.setClassroomCapacity(newClassroom.getCapacity());
                    schedule.setStudentCount(0);
                }
                break;
            case 2: // 变异监考教师
                schedule.setInvigilators(String.format("[%d,%d]", 
                    random.nextInt(100) + 1, random.nextInt(100) + 1));
                break;
        }
    }

    /**
     * 修复教室容量约束
     * 遍历所有考试，确保分配的教室容量足够
     *
     * @param individual 个体
     */
    private void repairClassroomCapacity(Individual individual) {
        for (ExamSchedule schedule : individual.schedules) {
            Exam exam = examMap.get(schedule.getExamId());
            if (exam == null) {
                continue;
            }

            int studentCount = getStudentCountForCourse(exam.getCourseId());
            schedule.setStudentCount(studentCount);

            if (schedule.getClassroomCapacity() < studentCount) {
                Classroom newClassroom = classrooms.stream()
                    .filter(c -> c.getCapacity() >= studentCount)
                    .min(Comparator.comparingInt(Classroom::getCapacity))
                    .orElse(null);

                if (newClassroom != null) {
                    schedule.setClassroomId(newClassroom.getId());
                    schedule.setClassroomName(newClassroom.getName());
                    schedule.setClassroomCapacity(newClassroom.getCapacity());
                }
            }
        }
    }

    private void resolveClassroomConflicts(Individual individual) {
        Map<LocalDateTime, Set<Long>> usedClassroomsBySlot = new HashMap<>();

        for (ExamSchedule schedule : individual.schedules) {
            LocalDateTime slot = schedule.getExamDateTime();
            if (slot == null) {
                continue;
            }

            Set<Long> usedClassrooms = usedClassroomsBySlot.computeIfAbsent(slot, k -> new HashSet<>());
            Long classroomId = schedule.getClassroomId();
            Exam exam = examMap.get(schedule.getExamId());
            int studentCount = exam != null ? getStudentCountForCourse(exam.getCourseId()) : 0;
            schedule.setStudentCount(studentCount);

            if (classroomId != null && usedClassrooms.add(classroomId)) {
                continue;
            }

            // 尝试在同一时间段分配可用教室
            Classroom reassigned = classrooms.stream()
                .filter(c -> !usedClassrooms.contains(c.getId()))
                .filter(c -> c.getCapacity() >= studentCount)
                .min(Comparator.comparingInt(Classroom::getCapacity))
                .orElse(null);

            if (reassigned != null) {
                schedule.setClassroomId(reassigned.getId());
                schedule.setClassroomName(reassigned.getName());
                schedule.setClassroomCapacity(reassigned.getCapacity());
                usedClassrooms.add(reassigned.getId());
                continue;
            }

            // 尝试寻找新的时间段与教室
            for (LocalDateTime candidateSlot : timeSlots) {
                Set<Long> candidateUsed = usedClassroomsBySlot.computeIfAbsent(candidateSlot, k -> new HashSet<>());
                Classroom candidateClassroom = classrooms.stream()
                    .filter(c -> !candidateUsed.contains(c.getId()))
                    .filter(c -> c.getCapacity() >= studentCount)
                    .min(Comparator.comparingInt(Classroom::getCapacity))
                    .orElse(null);

                if (candidateClassroom != null) {
                    applyTimeSlot(schedule, candidateSlot, exam != null ? exam.getDuration() : null);
                    schedule.setClassroomId(candidateClassroom.getId());
                    schedule.setClassroomName(candidateClassroom.getName());
                    schedule.setClassroomCapacity(candidateClassroom.getCapacity());
                    candidateUsed.add(candidateClassroom.getId());
                    break;
                }
            }
        }
    }

    /**
     * 复制排课记录
     */
    private ExamSchedule copySchedule(ExamSchedule source) {
        ExamSchedule copy = new ExamSchedule();
        copy.setExamId(source.getExamId());
        copy.setSemester(source.getSemester());
        copy.setExamDateTime(source.getExamDateTime());
        copy.setExamDate(source.getExamDate());
        copy.setStartTime(source.getStartTime());
        copy.setEndTime(source.getEndTime());
        copy.setClassroomId(source.getClassroomId());
        copy.setClassroomName(source.getClassroomName());
        copy.setInvigilators(source.getInvigilators());
        copy.setStatus(source.getStatus());
        copy.setStudentCount(source.getStudentCount());
        copy.setClassroomCapacity(source.getClassroomCapacity());
        copy.setAlgorithmVersion(source.getAlgorithmVersion());
        copy.setScheduledAt(source.getScheduledAt());
        return copy;
    }

    /**
     * 个体类（染色体）
     */
    public static class Individual {
        /**
         * 排考方案（基因）
         */
        private List<ExamSchedule> schedules;

        /**
         * 适应度
         */
        private double fitness;

        public Individual(List<ExamSchedule> schedules) {
            this.schedules = schedules;
        }
        
        public List<ExamSchedule> getSchedules() {
            return schedules;
        }
        
        public void setSchedules(List<ExamSchedule> schedules) {
            this.schedules = schedules;
        }
        
        public double getFitness() {
            return fitness;
        }
        
        public void setFitness(double fitness) {
            this.fitness = fitness;
        }

        /**
         * 复制个体
         */
        public Individual copy() {
            List<ExamSchedule> copiedSchedules = schedules.stream()
                .map(s -> {
                    ExamSchedule copy = new ExamSchedule();
                    copy.setExamId(s.getExamId());
                    copy.setSemester(s.getSemester());
                    copy.setExamDateTime(s.getExamDateTime());
                    copy.setExamDate(s.getExamDate());
                    copy.setStartTime(s.getStartTime());
                    copy.setEndTime(s.getEndTime());
                    copy.setClassroomId(s.getClassroomId());
                    copy.setClassroomName(s.getClassroomName());
                    copy.setInvigilators(s.getInvigilators());
                    copy.setStatus(s.getStatus());
                    copy.setStudentCount(s.getStudentCount());
                    copy.setClassroomCapacity(s.getClassroomCapacity());
                    copy.setAlgorithmVersion(s.getAlgorithmVersion());
                    copy.setScheduledAt(s.getScheduledAt());
                    return copy;
                })
                .collect(Collectors.toList());
            Individual copy = new Individual(copiedSchedules);
            copy.fitness = this.fitness;
            return copy;
        }

    }
}
