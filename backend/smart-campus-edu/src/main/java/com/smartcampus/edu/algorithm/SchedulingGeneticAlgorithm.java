package com.smartcampus.edu.algorithm;

import com.smartcampus.edu.entity.Course;
import com.smartcampus.edu.entity.Classroom;
import com.smartcampus.edu.entity.CourseSchedule;
import com.smartcampus.edu.mapper.EnrollmentMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 智能排课遗传算法
 * 
 * 用途：使用遗传算法自动生成课程排课方案
 * 
 * 算法流程：
 * 1. 初始化种群：生成N个随机排课方案（染色体）
 * 2. 适应度评估：计算每个方案的适应度（100分 - 冲突惩罚）
 * 3. 选择：轮盘赌选择优质个体
 * 4. 交叉：单点交叉产生子代
 * 5. 变异：随机改变部分基因
 * 6. 精英保留：保留最优个体
 * 7. 迭代：重复2-6直到满足条件
 * 
 * 约束条件：
 * - 硬约束：教室容量、教室时间不冲突
 * - 软约束：教师时间不冲突、学生时间不冲突
 * 
 * @author BaSui
 * @date 2025-10-18
 */
public class SchedulingGeneticAlgorithm {
    
    private static final Logger log = LoggerFactory.getLogger(SchedulingGeneticAlgorithm.class);
    
    // 输入参数
    private List<Course> courses;              // 课程列表
    private List<Classroom> classrooms;        // 教室列表
    private String semester;                   // 学期
    private Map<String, Object> constraints;   // 约束配置
    
    // 算法参数
    private int populationSize = 50;           // 种群大小
    private int maxGenerations = 100;          // 最大迭代次数
    private double mutationRate = 0.1;         // 变异率
    private double crossoverRate = 0.8;        // 交叉率
    private double eliteRate = 0.1;            // 精英保留率
    
    // 依赖服务
    private EnrollmentMapper enrollmentMapper; // 选课Mapper（用于查询选课人数）
    
    // 内部状态
    private Random random = new Random();
    
    // Getter和Setter方法
    public List<Course> getCourses() {
        return courses;
    }
    
    public void setCourses(List<Course> courses) {
        this.courses = courses;
    }
    
    public List<Classroom> getClassrooms() {
        return classrooms;
    }
    
    public void setClassrooms(List<Classroom> classrooms) {
        this.classrooms = classrooms;
    }
    
    public String getSemester() {
        return semester;
    }
    
    public void setSemester(String semester) {
        this.semester = semester;
    }
    
    public Map<String, Object> getConstraints() {
        return constraints;
    }
    
    public void setConstraints(Map<String, Object> constraints) {
        this.constraints = constraints;
    }
    
    public int getPopulationSize() {
        return populationSize;
    }
    
    public void setPopulationSize(int populationSize) {
        this.populationSize = populationSize;
    }
    
    public int getMaxGenerations() {
        return maxGenerations;
    }
    
    public void setMaxGenerations(int maxGenerations) {
        this.maxGenerations = maxGenerations;
    }
    
    public double getMutationRate() {
        return mutationRate;
    }
    
    public void setMutationRate(double mutationRate) {
        this.mutationRate = mutationRate;
    }
    
    public double getCrossoverRate() {
        return crossoverRate;
    }
    
    public void setCrossoverRate(double crossoverRate) {
        this.crossoverRate = crossoverRate;
    }
    
    public double getEliteRate() {
        return eliteRate;
    }
    
    public void setEliteRate(double eliteRate) {
        this.eliteRate = eliteRate;
    }
    
    public EnrollmentMapper getEnrollmentMapper() {
        return enrollmentMapper;
    }
    
    public void setEnrollmentMapper(EnrollmentMapper enrollmentMapper) {
        this.enrollmentMapper = enrollmentMapper;
    }
    
    /**
     * 染色体（个体）：表示一个完整的排课方案
     */
    public static class Individual {
        private List<CourseSchedule> schedules;  // 排课方案
        private double fitness;                  // 适应度
        
        public Individual(List<CourseSchedule> schedules) {
            this.schedules = new ArrayList<>(schedules);
        }
        
        public List<CourseSchedule> getSchedules() {
            return schedules;
        }
        
        public void setSchedules(List<CourseSchedule> schedules) {
            this.schedules = schedules;
        }
        
        public double getFitness() {
            return fitness;
        }
        
        public void setFitness(double fitness) {
            this.fitness = fitness;
        }
    }
    
    /**
     * 执行遗传算法
     * 
     * @return 最优个体
     */
    public Individual evolve() {
        log.info("开始课程排课遗传算法：课程{}门，教室{}间，种群{}，代数{}",
            courses.size(), classrooms.size(), populationSize, maxGenerations);
        
        long startTime = System.currentTimeMillis();
        
        // 1. 初始化种群
        List<Individual> population = initializePopulation();
        
        // 2. 评估初始种群
        for (Individual individual : population) {
            individual.setFitness(evaluate(individual));
        }
        
        Individual best = getBestIndividual(population);
        int noImprovementCount = 0;
        int generation = 0;
        
        // 3. 进化迭代
        for (generation = 0; generation < maxGenerations; generation++) {
            // 3.1 精英保留
            List<Individual> newPopulation = new ArrayList<>();
            int eliteCount = (int) (populationSize * eliteRate);
            List<Individual> elites = population.stream()
                .sorted((a, b) -> Double.compare(b.getFitness(), a.getFitness()))
                .limit(eliteCount)
                .collect(Collectors.toList());
            newPopulation.addAll(elites);
            
            // 3.2 选择、交叉、变异
            while (newPopulation.size() < populationSize) {
                Individual parent1 = select(population);
                Individual parent2 = select(population);
                
                Individual child;
                if (random.nextDouble() < crossoverRate) {
                    child = crossover(parent1, parent2);
                } else {
                    child = new Individual(parent1.getSchedules());
                }
                
                if (random.nextDouble() < mutationRate) {
                    mutate(child);
                }
                
                // ✅ 关键修复：交叉/变异后立即修复冲突（参考ExamScheduling）
                repairConflicts(child);
                
                child.setFitness(evaluate(child));
                newPopulation.add(child);
            }
            
            population = newPopulation;
            Individual currentBest = getBestIndividual(population);
            
            // 3.3 更新最优解
            if (currentBest.getFitness() > best.getFitness()) {
                best = currentBest;
                noImprovementCount = 0;
                log.debug("第{}代找到更优解：适应度={}", generation, best.getFitness());
            } else {
                noImprovementCount++;
            }
            
            // 3.4 提前终止条件
            if (best.getFitness() >= 0 && noImprovementCount >= 10) {
                log.info("适应度>=0且10代无改进，提前终止");
                break;
            }
        }
        
        long duration = System.currentTimeMillis() - startTime;
        log.info("课程排课算法完成：迭代{}代，最优适应度={}，耗时{}ms",
            generation + 1, best.getFitness(), duration);
        
        return best;
    }
    
    /**
     * 初始化种群：生成随机排课方案
     * 
     * ✅ BaSui优化（2025-01-20）：参考排考算法，初始化后立即修复约束
     */
    private List<Individual> initializePopulation() {
        List<Individual> population = new ArrayList<>();
        for (int i = 0; i < populationSize; i++) {
            List<CourseSchedule> schedules = new ArrayList<>();
            for (Course course : courses) {
                schedules.add(generateRandomSchedule(course));
            }
            Individual individual = new Individual(schedules);
            
            // ✅ 关键修复：初始化后立即修复约束冲突
            repairConflicts(individual);
            
            population.add(individual);
        }
        return population;
    }
    
    /**
     * 生成随机排课记录
     * 
     * ✅ BaSui优化（2025-01-20）：智能分配教室（根据选课人数选择合适容量）
     */
    private CourseSchedule generateRandomSchedule(Course course) {
        CourseSchedule schedule = new CourseSchedule();
        schedule.setCourseId(course.getId());
        schedule.setSemester(semester);
        if (course.getTeacherId() != null) {
            schedule.setTeacherId(course.getTeacherId());
        }
        
        // ✅ 智能分配教室：根据选课人数选择容量足够的教室
        int enrollmentCount = getEnrollmentCount(course);
        Classroom classroom = classrooms.stream()
            .filter(c -> c.getCapacity() >= enrollmentCount)
            .min(Comparator.comparingInt(Classroom::getCapacity))
            .orElse(classrooms.get(random.nextInt(classrooms.size()))); // 无合适教室时随机选
        schedule.setClassroomId(classroom.getId());
        
        // 随机选择时间（周一到周五，8:00-18:00）
        int dayOfWeek = random.nextInt(5) + 1; // 1-5（周一到周五）
        int hour = 8 + random.nextInt(10);     // 8-17点
        
        LocalDateTime startTime = LocalDateTime.now()
            .plusDays(dayOfWeek - LocalDateTime.now().getDayOfWeek().getValue())
            .withHour(hour)
            .withMinute(0)
            .withSecond(0);
        
        schedule.setStartTime(startTime.toLocalTime());
        schedule.setEndTime(startTime.plusHours(2).toLocalTime()); // 默认2小时
        schedule.setWeekDay(dayOfWeek);
        schedule.setStartWeek(1);
        schedule.setEndWeek(18);
        
        return schedule;
    }
    
    /**
     * 修复所有冲突（核心修复机制）
     * 
     * ✅ BaSui新增（2025-01-20 TDD开发）：参考ExamScheduling成功经验
     * 
     * 修复策略：
     * 1. 修复教室容量不足（硬约束）
     * 2. 修复教室时间冲突（硬约束）
     * 3. 修复教师时间冲突（软约束）
     * 
     * @param individual 待修复的个体
     */
    private void repairConflicts(Individual individual) {
        // 1. 修复教室容量不足
        repairClassroomCapacity(individual);
        
        // 2. 修复教室时间冲突
        repairClassroomTimeConflict(individual);
        
        // 3. 修复教师时间冲突
        repairTeacherTimeConflict(individual);
    }
    
    /**
     * 修复教室容量不足
     * 
     * 策略：为容量不足的课程重新分配容量足够的教室
     */
    private void repairClassroomCapacity(Individual individual) {
        for (CourseSchedule schedule : individual.getSchedules()) {
            Course course = courses.stream()
                .filter(c -> c.getId().equals(schedule.getCourseId()))
                .findFirst()
                .orElse(null);
            
            if (course != null) {
                int enrollmentCount = getEnrollmentCount(course);
                Classroom currentClassroom = classrooms.stream()
                    .filter(c -> c.getId().equals(schedule.getClassroomId()))
                    .findFirst()
                    .orElse(null);
                
                // 如果当前教室容量不足，重新分配
                if (currentClassroom == null || currentClassroom.getCapacity() < enrollmentCount) {
                    Classroom newClassroom = classrooms.stream()
                        .filter(c -> c.getCapacity() >= enrollmentCount)
                        .min(Comparator.comparingInt(Classroom::getCapacity))
                        .orElse(null);
                    
                    if (newClassroom != null) {
                        schedule.setClassroomId(newClassroom.getId());
                    }
                }
            }
        }
    }
    
    /**
     * 修复教室时间冲突
     * 
     * 策略：如果两个课程在同一教室同一时间，调整后者的时间或教室
     */
    private void repairClassroomTimeConflict(Individual individual) {
        List<CourseSchedule> schedules = individual.getSchedules();
        
        for (int i = 0; i < schedules.size(); i++) {
            for (int j = i + 1; j < schedules.size(); j++) {
                CourseSchedule s1 = schedules.get(i);
                CourseSchedule s2 = schedules.get(j);
                
                if (hasClassroomConflict(s1, s2)) {
                    // 尝试修复：更换s2的时间或教室
                    repairSingleSchedule(s2, schedules, j);
                }
            }
        }
    }
    
    /**
     * 修复教师时间冲突
     * 
     * 策略：如果两个课程同一教师同一时间，调整后者的时间
     */
    private void repairTeacherTimeConflict(Individual individual) {
        List<CourseSchedule> schedules = individual.getSchedules();
        
        for (int i = 0; i < schedules.size(); i++) {
            for (int j = i + 1; j < schedules.size(); j++) {
                CourseSchedule s1 = schedules.get(i);
                CourseSchedule s2 = schedules.get(j);
                
                if (hasTeacherConflict(s1, s2)) {
                    // 尝试修复：更换s2的时间
                    repairSingleSchedule(s2, schedules, j);
                }
            }
        }
    }
    
    /**
     * 修复单个排课记录
     * 
     * 策略：尝试找到不冲突的时间槽
     */
    private void repairSingleSchedule(CourseSchedule schedule, List<CourseSchedule> allSchedules, int currentIndex) {
        // 尝试5个不同的时间槽
        for (int attempt = 0; attempt < 5; attempt++) {
            int dayOfWeek = random.nextInt(5) + 1;
            int hour = 8 + random.nextInt(10);
            
            LocalDateTime startTime = LocalDateTime.now()
                .plusDays(dayOfWeek - LocalDateTime.now().getDayOfWeek().getValue())
                .withHour(hour)
                .withMinute(0)
                .withSecond(0);
            
            schedule.setStartTime(startTime.toLocalTime());
            schedule.setEndTime(startTime.plusHours(2).toLocalTime());
            schedule.setWeekDay(dayOfWeek);
            
            // 检查是否仍有冲突
            boolean hasConflict = false;
            for (int k = 0; k < allSchedules.size(); k++) {
                if (k != currentIndex && 
                    (hasClassroomConflict(schedule, allSchedules.get(k)) || 
                     hasTeacherConflict(schedule, allSchedules.get(k)))) {
                    hasConflict = true;
                    break;
                }
            }
            
            if (!hasConflict) {
                return; // 找到无冲突时间，修复成功
            }
        }
        // 5次尝试都失败，保持当前状态（适应度函数会惩罚）
    }
    
    /**
     * 评估个体适应度
     * 
     * 适应度 = 100分 - 硬约束违反×100 - 软约束违反×10
     * 
     * 硬约束：
     * - 教室容量不足
     * - 教室时间冲突
     * 
     * 软约束：
     * - 教师时间冲突
     * - 学生时间冲突
     */
    public double evaluate(Individual individual) {
        double fitness = 100.0;
        int hardViolations = 0;
        int softViolations = 0;
        
        List<CourseSchedule> schedules = individual.getSchedules();
        
        // 1. 检查教室容量（硬约束）
        for (CourseSchedule schedule : schedules) {
            Classroom classroom = classrooms.stream()
                .filter(c -> c.getId().equals(schedule.getClassroomId()))
                .findFirst()
                .orElse(null);
            
            if (classroom != null) {
                Course course = courses.stream()
                    .filter(c -> c.getId().equals(schedule.getCourseId()))
                    .findFirst()
                    .orElse(null);
                
                if (course != null && classroom.getCapacity() < getEnrollmentCount(course)) {
                    hardViolations++;
                }
            }
        }
        
        // 2. 检查教室时间冲突（硬约束）
        for (int i = 0; i < schedules.size(); i++) {
            for (int j = i + 1; j < schedules.size(); j++) {
                if (hasClassroomConflict(schedules.get(i), schedules.get(j))) {
                    hardViolations++;
                }
            }
        }
        
        // 3. 检查教师时间冲突（软约束）
        for (int i = 0; i < schedules.size(); i++) {
            for (int j = i + 1; j < schedules.size(); j++) {
                if (hasTeacherConflict(schedules.get(i), schedules.get(j))) {
                    softViolations++;
                }
            }
        }
        
        // 4. 计算最终适应度
        fitness -= hardViolations * 200;
        fitness -= softViolations * 10;
        
        return fitness;
    }
    
    /**
     * 检查教室时间冲突
     */
    private boolean hasClassroomConflict(CourseSchedule s1, CourseSchedule s2) {
        if (!s1.getClassroomId().equals(s2.getClassroomId())) {
            return false;
        }
        return hasTimeOverlap(s1, s2);
    }
    
    /**
     * 检查教师时间冲突
     */
    private boolean hasTeacherConflict(CourseSchedule s1, CourseSchedule s2) {
        Course c1 = courses.stream().filter(c -> c.getId().equals(s1.getCourseId())).findFirst().orElse(null);
        Course c2 = courses.stream().filter(c -> c.getId().equals(s2.getCourseId())).findFirst().orElse(null);
        
        if (c1 == null || c2 == null || !c1.getTeacherId().equals(c2.getTeacherId())) {
            return false;
        }
        return hasTimeOverlap(s1, s2);
    }
    
    /**
     * 检查时间重叠
     */
    private boolean hasTimeOverlap(CourseSchedule s1, CourseSchedule s2) {
        if (!s1.getWeekDay().equals(s2.getWeekDay())) {
            return false;
        }
        // 使用开始时间和结束时间判断重叠
        return s1.getStartTime().isBefore(s2.getEndTime()) && 
               s2.getStartTime().isBefore(s1.getEndTime());
    }
    
    /**
     * 复制排课记录
     */
    private CourseSchedule copySchedule(CourseSchedule source) {
        CourseSchedule copy = new CourseSchedule();
        copy.setCourseId(source.getCourseId());
        copy.setSemester(source.getSemester());
        copy.setClassroomId(source.getClassroomId());
        copy.setTeacherId(source.getTeacherId());
        copy.setStartTime(source.getStartTime());
        copy.setEndTime(source.getEndTime());
        copy.setWeekDay(source.getWeekDay());
        copy.setStartWeek(source.getStartWeek());
        copy.setEndWeek(source.getEndWeek());
        return copy;
    }
    
    /**
     * 获取课程选课人数
     * 
     * @param course 课程对象
     * @return 选课人数
     */
    public int getEnrollmentCount(Course course) {
        if (course == null || course.getId() == null) {
            log.warn("课程或课程ID为null，返回默认选课人数0");
            return 0;
        }
        
        if (enrollmentMapper == null) {
            log.warn("EnrollmentMapper未注入，使用course.enrolled字段值");
            return course.getEnrolled() != null ? course.getEnrolled() : 0;
        }
        
        try {
            int count = enrollmentMapper.countByCourseId(course.getId());
            log.debug("课程[{}]实际选课人数={}", course.getCourseName(), count);
            return count;
        } catch (Exception e) {
            log.error("查询课程选课人数失败，courseId={}", course.getId(), e);
            return course.getEnrolled() != null ? course.getEnrolled() : 0;
        }
    }
    
    /**
     * 轮盘赌选择
     */
    private Individual select(List<Individual> population) {
        double totalFitness = population.stream()
            .mapToDouble(Individual::getFitness)
            .map(f -> Math.max(f, 0)) // 避免负适应度
            .sum();
        
        if (totalFitness == 0) {
            return population.get(random.nextInt(population.size()));
        }
        
        double threshold = random.nextDouble() * totalFitness;
        double sum = 0;
        
        for (Individual individual : population) {
            sum += Math.max(individual.getFitness(), 0);
            if (sum >= threshold) {
                return individual;
            }
        }
        
        return population.get(population.size() - 1);
    }
    
    /**
     * 单点交叉
     */
    public Individual crossover(Individual parent1, Individual parent2) {
        int crossoverPoint = random.nextInt(courses.size());
        List<CourseSchedule> childSchedules = new ArrayList<>();
        
        for (int i = 0; i < courses.size(); i++) {
            if (i < crossoverPoint) {
                childSchedules.add(copySchedule(parent1.getSchedules().get(i)));
            } else {
                childSchedules.add(copySchedule(parent2.getSchedules().get(i)));
            }
        }
        
        return new Individual(childSchedules);
    }
    
    /**
     * 变异：随机改变部分排课记录
     */
    public void mutate(Individual individual) {
        int mutationPoint = random.nextInt(courses.size());
        Course course = courses.get(mutationPoint);
        individual.getSchedules().set(mutationPoint, generateRandomSchedule(course));
    }
    
    /**
     * 获取种群中的最优个体
     */
    private Individual getBestIndividual(List<Individual> population) {
        return population.stream()
            .max(Comparator.comparingDouble(Individual::getFitness))
            .orElse(population.get(0));
    }
}
