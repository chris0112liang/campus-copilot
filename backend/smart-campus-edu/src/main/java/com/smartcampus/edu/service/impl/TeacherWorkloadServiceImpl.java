package com.smartcampus.edu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.edu.entity.Course;
import com.smartcampus.edu.entity.Teacher;
import com.smartcampus.edu.entity.TeacherWorkload;
import com.smartcampus.edu.mapper.CourseMapper;
import com.smartcampus.edu.mapper.TeacherMapper;
import com.smartcampus.edu.mapper.TeacherWorkloadMapper;
import com.smartcampus.edu.service.TeacherWorkloadService;
import com.smartcampus.edu.vo.TeacherSalaryVO;
import com.smartcampus.edu.vo.TeacherWorkloadVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 教师工作量统计服务实现类（TDD增强版）
 *
 * @author BaSui
 * @date 2025-10-09
 * @updated 2025-10-18 (TDD增强：课程类型统计、系数计算、工资计算、月度报表、Excel导出)
 * @description 包含课程类型统计、系数计算、工资计算、月度报表、Excel导出功能
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TeacherWorkloadServiceImpl implements TeacherWorkloadService {

    private final TeacherWorkloadMapper workloadMapper;
    private final TeacherMapper teacherMapper;
    private final CourseMapper courseMapper;

    // 课时费标准（元/课时）
    private static final BigDecimal HOURLY_PAY_RATE = new BigDecimal("100");
    
    // 基础工资
    private static final BigDecimal BASE_SALARY = new BigDecimal("5000");

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TeacherWorkloadVO calculateWorkload(Long teacherId, String semester) {
        Teacher teacher = teacherMapper.selectById(teacherId);
        if (teacher == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "教师不存在");
        }

        // 查询该教师在该学期的所有课程
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Course::getTeacherId, teacherId)
               .eq(Course::getSemester, semester);
        List<Course> courses = courseMapper.selectList(wrapper);

        // 统计数据
        int courseCount = courses.size();
        int studentCount = courses.stream()
                .mapToInt(c -> c.getEnrolled() != null ? c.getEnrolled() : 0)
                .sum();

        // 课时分类统计
        int theoryHours = 0;
        int labHours = 0;
        int practiceHours = 0;
        BigDecimal totalHours = BigDecimal.ZERO;
        BigDecimal totalWorkload = BigDecimal.ZERO;

        // 计算每门课程的工作量
        for (Course course : courses) {
            int hours = course.getTotalHours() != null ? course.getTotalHours() : 0;
            
            // 课时分类
            String courseType = course.getCourseType();
            if ("THEORY".equals(courseType)) {
                theoryHours += hours;
            } else if ("LAB".equals(courseType)) {
                labHours += hours;
            } else if ("PRACTICE".equals(courseType)) {
                practiceHours += hours;
            } else {
                // 默认按理论课统计
                theoryHours += hours;
            }
            
            totalHours = totalHours.add(new BigDecimal(hours));

            // 计算系数
            BigDecimal classSizeCoef = calculateClassSizeCoefficient(course.getEnrolled());
            BigDecimal courseLevelCoef = calculateCourseLevelCoefficient(course.getCourseLevel());
            BigDecimal courseTypeCoef = calculateCourseTypeCoefficient(course.getCourseType());

            // 单门课程工作量 = 学时 × 班级人数系数 × 课程难度系数 × 课程类型系数
            BigDecimal courseWorkload = new BigDecimal(hours)
                    .multiply(classSizeCoef)
                    .multiply(courseLevelCoef)
                    .multiply(courseTypeCoef);
            
            totalWorkload = totalWorkload.add(courseWorkload);
        }

        // 计算平均系数（用于显示）
        BigDecimal avgClassSizeCoef = courses.isEmpty() ? BigDecimal.ONE : 
                courses.stream()
                    .map(c -> calculateClassSizeCoefficient(c.getEnrolled()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(new BigDecimal(courses.size()), 2, RoundingMode.HALF_UP);

        BigDecimal avgCourseLevelCoef = courses.isEmpty() ? BigDecimal.ONE :
                courses.stream()
                    .map(c -> calculateCourseLevelCoefficient(c.getCourseLevel()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(new BigDecimal(courses.size()), 2, RoundingMode.HALF_UP);

        BigDecimal avgCourseTypeCoef = courses.isEmpty() ? BigDecimal.ONE :
                courses.stream()
                    .map(c -> calculateCourseTypeCoefficient(c.getCourseType()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(new BigDecimal(courses.size()), 2, RoundingMode.HALF_UP);

        // 保存或更新工作量记录
        LambdaQueryWrapper<TeacherWorkload> workloadWrapper = new LambdaQueryWrapper<>();
        workloadWrapper.eq(TeacherWorkload::getTeacherId, teacherId)
                       .eq(TeacherWorkload::getSemester, semester);
        TeacherWorkload existingWorkload = workloadMapper.selectOne(workloadWrapper);

        TeacherWorkload workloadEntity = new TeacherWorkload();
        workloadEntity.setTeacherId(teacherId);
        workloadEntity.setSemester(semester);
        workloadEntity.setCourseCount(courseCount);
        workloadEntity.setStudentCount(studentCount);
        workloadEntity.setTotalHours(totalHours);
        workloadEntity.setTheoryHours(theoryHours);
        workloadEntity.setLabHours(labHours);
        workloadEntity.setPracticeHours(practiceHours);
        workloadEntity.setClassSizeCoefficient(avgClassSizeCoef);
        workloadEntity.setCourseLevelCoefficient(avgCourseLevelCoef);
        workloadEntity.setCourseTypeCoefficient(avgCourseTypeCoef);
        workloadEntity.setWorkload(totalWorkload);
        workloadEntity.setStatisticsDate(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));

        if (existingWorkload != null) {
            workloadEntity.setId(existingWorkload.getId());
            workloadMapper.updateById(workloadEntity);
        } else {
            workloadMapper.insert(workloadEntity);
        }

        return convertToVO(workloadEntity, teacher);
    }

    @Override
    public TeacherSalaryVO calculateSalary(Long teacherId, String month) {
        Teacher teacher = teacherMapper.selectById(teacherId);
        if (teacher == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "教师不存在");
        }

        // 根据月份查询工作量记录
        LambdaQueryWrapper<TeacherWorkload> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TeacherWorkload::getTeacherId, teacherId)
               .like(TeacherWorkload::getStatisticsDate, month)
               .orderByDesc(TeacherWorkload::getStatisticsDate)
               .last("LIMIT 1");
        
        TeacherWorkload workload = workloadMapper.selectOne(wrapper);
        if (workload == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "该月份工作量数据不存在");
        }

        // 计算工资
        BigDecimal baseSalary = BASE_SALARY;
        BigDecimal workloadValue = workload.getWorkload() != null ? workload.getWorkload() : BigDecimal.ZERO;
        BigDecimal hourlyPay = workloadValue.multiply(HOURLY_PAY_RATE);

        // 计算绩效（基于排名）
        String semester = workload.getSemester();
        int ranking = calculateRanking(teacherId, semester);
        BigDecimal performanceCoef = calculatePerformanceCoefficient(ranking, semester);
        BigDecimal performance = baseSalary.multiply(performanceCoef).subtract(baseSalary);

        // 总工资
        BigDecimal totalSalary = baseSalary.add(hourlyPay).add(performance);

        // 更新工作量表中的工资信息
        workload.setBaseSalary(baseSalary);
        workload.setHourlyPay(hourlyPay);
        workload.setPerformance(performance);
        workload.setTotalSalary(totalSalary);
        workloadMapper.updateById(workload);

        // 转换为VO
        TeacherSalaryVO salaryVO = new TeacherSalaryVO();
        salaryVO.setTeacherId(teacherId);
        salaryVO.setTeacherNo(teacher.getTeacherNo());
        salaryVO.setTeacherName(teacher.getTeacherNo()); // 简化处理
        salaryVO.setMonth(month);
        salaryVO.setSemester(semester);
        salaryVO.setCourseCount(workload.getCourseCount());
        salaryVO.setTotalHours(workload.getTotalHours());
        salaryVO.setTheoryHours(workload.getTheoryHours());
        salaryVO.setLabHours(workload.getLabHours());
        salaryVO.setPracticeHours(workload.getPracticeHours());
        salaryVO.setWorkload(workloadValue);
        salaryVO.setBaseSalary(baseSalary);
        salaryVO.setHourlyPay(hourlyPay);
        salaryVO.setPerformance(performance);
        salaryVO.setTotalSalary(totalSalary);
        salaryVO.setRanking(ranking);
        salaryVO.setPerformanceCoefficient(performanceCoef);

        return salaryVO;
    }

    @Override
    public List<TeacherWorkloadVO> getMonthlyReport(String month) {
        // 查询该月份的所有工作量记录
        LambdaQueryWrapper<TeacherWorkload> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(TeacherWorkload::getStatisticsDate, month)
               .orderByDesc(TeacherWorkload::getWorkload);
        
        List<TeacherWorkload> workloads = workloadMapper.selectList(wrapper);

        return workloads.stream()
                .map(w -> {
                    Teacher teacher = teacherMapper.selectById(w.getTeacherId());
                    return convertToVO(w, teacher);
                })
                .collect(Collectors.toList());
    }

    @Override
    public byte[] exportWorkloadReport(String semester) {
        // 查询该学期的所有工作量记录
        LambdaQueryWrapper<TeacherWorkload> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TeacherWorkload::getSemester, semester)
               .orderByDesc(TeacherWorkload::getWorkload);
        
        List<TeacherWorkload> workloads = workloadMapper.selectList(wrapper);

        // 简单的CSV格式导出（后续用EasyExcel替换）
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            StringBuilder sb = new StringBuilder();
            
            // CSV Header
            sb.append("教师工号,学期,授课门数,学生总数,总学时,理论课时,实验课时,实习课时,工作量,基础工资,课时费,绩效,总工资\n");
            
            // CSV Data
            for (TeacherWorkload w : workloads) {
                Teacher teacher = teacherMapper.selectById(w.getTeacherId());
                String teacherNo = teacher != null ? teacher.getTeacherNo() : "未知";
                
                sb.append(teacherNo).append(",");
                sb.append(w.getSemester()).append(",");
                sb.append(w.getCourseCount()).append(",");
                sb.append(w.getStudentCount()).append(",");
                sb.append(w.getTotalHours()).append(",");
                sb.append(w.getTheoryHours() != null ? w.getTheoryHours() : 0).append(",");
                sb.append(w.getLabHours() != null ? w.getLabHours() : 0).append(",");
                sb.append(w.getPracticeHours() != null ? w.getPracticeHours() : 0).append(",");
                sb.append(w.getWorkload()).append(",");
                sb.append(w.getBaseSalary() != null ? w.getBaseSalary() : BASE_SALARY).append(",");
                sb.append(w.getHourlyPay() != null ? w.getHourlyPay() : 0).append(",");
                sb.append(w.getPerformance() != null ? w.getPerformance() : 0).append(",");
                sb.append(w.getTotalSalary() != null ? w.getTotalSalary() : 0).append("\n");
            }
            
            baos.write(sb.toString().getBytes(StandardCharsets.UTF_8));
            return baos.toByteArray();
        } catch (Exception e) {
            log.error("导出工作量报表失败", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "导出失败");
        }
    }

    @Override
    public List<TeacherWorkloadVO> getWorkloadHistory(Long teacherId) {
        Teacher teacher = teacherMapper.selectById(teacherId);
        if (teacher == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "教师不存在");
        }

        LambdaQueryWrapper<TeacherWorkload> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TeacherWorkload::getTeacherId, teacherId)
               .orderByDesc(TeacherWorkload::getSemester);

        List<TeacherWorkload> workloads = workloadMapper.selectList(wrapper);
        return workloads.stream()
                .map(w -> convertToVO(w, teacher))
                .collect(Collectors.toList());
    }

    @Override
    public List<TeacherWorkloadVO> getWorkloadRanking(String semester, Integer topN) {
        LambdaQueryWrapper<TeacherWorkload> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TeacherWorkload::getSemester, semester)
               .orderByDesc(TeacherWorkload::getWorkload)
               .last("LIMIT " + (topN != null ? topN : 10));

        List<TeacherWorkload> workloads = workloadMapper.selectList(wrapper);

        return workloads.stream()
                .map(w -> {
                    Teacher teacher = teacherMapper.selectById(w.getTeacherId());
                    return convertToVO(w, teacher);
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchCalculateWorkload(String semester) {
        // 查询所有在职教师
        LambdaQueryWrapper<Teacher> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Teacher::getStatus, 1); // 在职
        List<Teacher> teachers = teacherMapper.selectList(wrapper);

        for (Teacher teacher : teachers) {
            try {
                calculateWorkload(teacher.getId(), semester);
            } catch (Exception e) {
                log.error("统计教师工作量失败: teacherId={}, semester={}", teacher.getId(), semester, e);
            }
        }

        return true;
    }

    // ========== 私有辅助方法 ==========

    /**
     * 计算班级人数系数
     * ≤30人：1.0
     * 31-50人：1.2
     * 51-80人：1.5
     * >80人：1.8
     */
    private BigDecimal calculateClassSizeCoefficient(Integer enrolled) {
        if (enrolled == null || enrolled <= 30) {
            return new BigDecimal("1.0");
        } else if (enrolled <= 50) {
            return new BigDecimal("1.2");
        } else if (enrolled <= 80) {
            return new BigDecimal("1.5");
        } else {
            return new BigDecimal("1.8");
        }
    }

    /**
     * 计算课程难度系数
     * BASIC(基础课)：1.0
     * MAJOR(专业课)：1.2
     * CORE(核心课)：1.5
     */
    private BigDecimal calculateCourseLevelCoefficient(String courseLevel) {
        if (courseLevel == null) {
            return new BigDecimal("1.0");
        }
        return switch (courseLevel) {
            case "MAJOR" -> new BigDecimal("1.2");
            case "CORE" -> new BigDecimal("1.5");
            default -> new BigDecimal("1.0"); // BASIC或其他
        };
    }

    /**
     * 计算课程类型系数
     * THEORY(理论课)：1.0
     * LAB(实验课)：0.8
     * PRACTICE(实习课)：0.6
     */
    private BigDecimal calculateCourseTypeCoefficient(String courseType) {
        if (courseType == null) {
            return new BigDecimal("1.0");
        }
        return switch (courseType) {
            case "LAB" -> new BigDecimal("0.8");
            case "PRACTICE" -> new BigDecimal("0.6");
            default -> new BigDecimal("1.0"); // THEORY或其他
        };
    }

    /**
     * 计算教师排名
     */
    private int calculateRanking(Long teacherId, String semester) {
        LambdaQueryWrapper<TeacherWorkload> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TeacherWorkload::getSemester, semester)
               .orderByDesc(TeacherWorkload::getWorkload);
        
        List<TeacherWorkload> workloads = workloadMapper.selectList(wrapper);
        
        for (int i = 0; i < workloads.size(); i++) {
            if (workloads.get(i).getTeacherId().equals(teacherId)) {
                return i + 1; // 排名从1开始
            }
        }
        
        return workloads.size(); // 未找到则返回最后
    }

    /**
     * 计算绩效系数
     * 前10%：1.5
     * 前30%：1.2
     * 其他：1.0
     */
    private BigDecimal calculatePerformanceCoefficient(int ranking, String semester) {
        LambdaQueryWrapper<TeacherWorkload> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TeacherWorkload::getSemester, semester);
        long totalCount = workloadMapper.selectCount(wrapper);
        
        if (totalCount == 0) {
            return new BigDecimal("1.0");
        }
        
        double percentile = (double) ranking / totalCount;
        
        if (percentile <= 0.1) {
            return new BigDecimal("1.5");
        } else if (percentile <= 0.3) {
            return new BigDecimal("1.2");
        } else {
            return new BigDecimal("1.0");
        }
    }

    /**
     * 转换为VO对象
     */
    private TeacherWorkloadVO convertToVO(TeacherWorkload workload, Teacher teacher) {
        TeacherWorkloadVO vo = new TeacherWorkloadVO();
        BeanUtils.copyProperties(workload, vo);

        if (teacher != null) {
            vo.setTeacherNo(teacher.getTeacherNo());
            vo.setTeacherName(teacher.getTeacherNo());
        }

        return vo;
    }
}
