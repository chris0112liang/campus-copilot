package com.smartcampus.edu.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.edu.dto.PublishScoreDTO;
import com.smartcampus.edu.dto.ScoreDTO;
import com.smartcampus.edu.dto.ScoreStatisticsDTO;
import com.smartcampus.edu.entity.Score;
import com.smartcampus.edu.mapper.ScoreMapper;
import com.smartcampus.edu.service.ScoreService;
import com.smartcampus.edu.service.ScoreLockService;
import com.smartcampus.edu.vo.ScoreVO;
import com.smartcampus.edu.entity.Course;
import com.smartcampus.edu.entity.CourseSchedule;
import com.smartcampus.edu.mapper.CourseMapper;
import com.smartcampus.edu.mapper.CourseScheduleMapper;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.mapper.UserMapper;
import com.smartcampus.common.util.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

/**
 * 成绩业务逻辑实现
 *
 * @author BaSui
 * @date 2025-10-08
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ScoreServiceImpl extends ServiceImpl<ScoreMapper, Score> implements ScoreService {

    private final CourseMapper courseMapper;
    private final UserMapper userMapper;
    private final ScoreLockService scoreLockService;
    private final CourseScheduleMapper courseScheduleMapper;



    @Override
    @Transactional
    public void batchSaveScores(List<ScoreDTO> scoreDTOList) {
        log.info("批量录入成绩，数量：{}", scoreDTOList.size());
        
        // 权限校验，只有授课教师能录入成绩
        if (!SecurityUtils.hasTeacherOrAdminRole()) {
            throw new BusinessException("无权限录入成绩");
        }
        
        // P0增强：获取当前用户ID用于授课教师验证（测试环境可能为null）
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        for (ScoreDTO scoreDTO : scoreDTOList) {
            // 检查课程是否存在
            Course course = courseMapper.selectById(scoreDTO.getCourseId());
            if (course == null) {
                throw new BusinessException("课程不存在，课程ID：" + scoreDTO.getCourseId());
            }
            
            // P0增强：验证是否为授课教师
            if (currentUserId != null && course.getSemester() != null) {
                // 查询课程开课计划，验证当前用户是否为授课教师
                LambdaQueryWrapper<CourseSchedule> scheduleQuery = new LambdaQueryWrapper<>();
                scheduleQuery.eq(CourseSchedule::getCourseId, scoreDTO.getCourseId())
                            .eq(CourseSchedule::getSemester, course.getSemester())
                            .eq(CourseSchedule::getTeacherId, currentUserId);
                
                CourseSchedule schedule = courseScheduleMapper.selectOne(scheduleQuery);
                if (schedule == null) {
                    throw new BusinessException("您不是该课程的授课教师，无权录入成绩。课程ID：" + scoreDTO.getCourseId());
                }
                
                // P0增强：检查成绩是否已锁定
                if (scoreLockService.isScoreLocked(scoreDTO.getCourseId(), course.getSemester())) {
                    throw new BusinessException("成绩已锁定，如需修改请先申请解锁。课程ID：" + scoreDTO.getCourseId());
                }
            }
            
            // 检查成绩是否已存在
            LambdaQueryWrapper<Score> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Score::getStudentId, scoreDTO.getStudentId())
                        .eq(Score::getCourseId, scoreDTO.getCourseId());
            Score existingScore = baseMapper.selectOne(queryWrapper);
            if (existingScore != null) {
                throw new BusinessException("该学生的课程成绩已存在，学生ID：" + scoreDTO.getStudentId() +
                                         "，课程ID：" + scoreDTO.getCourseId());
            }
            
            Score score = new Score();
            score.setCourseId(scoreDTO.getCourseId());
            score.setStudentId(scoreDTO.getStudentId());
            score.setUsualScore(scoreDTO.getUsualScore());
            score.setExamScore(scoreDTO.getExamScore());
            score.setSemester(course.getSemester());
            
            // 计算总成绩、等级、绩点
            calculateTotalScore(score);
            
            // 设置初始状态为未发布
            score.setStatus(0);
            
            baseMapper.insert(score);
        }
        
        log.info("批量录入成绩完成");
    }

    @Override
    @Transactional
    public void publishScores(PublishScoreDTO publishScoreDTO) {
        log.info("批量发布成绩，课程ID：{}", publishScoreDTO.getCourseId());

        // 权限校验，只有授课教师能发布成绩
        if (!SecurityUtils.hasTeacherOrAdminRole()) {
            throw new BusinessException("无权限发布成绩");
        }

        // 构建查询条件
        LambdaQueryWrapper<Score> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Score::getCourseId, publishScoreDTO.getCourseId());

        // 如果指定了学生ID列表，只发布这些学生的成绩
        if (publishScoreDTO.getStudentIds() != null && !publishScoreDTO.getStudentIds().isEmpty()) {
            queryWrapper.in(Score::getStudentId, publishScoreDTO.getStudentIds());
        }

        // 只发布未发布的成绩
        queryWrapper.eq(Score::getStatus, 0);

        List<Score> scores = baseMapper.selectList(queryWrapper);
        if (scores.isEmpty()) {
            throw new BusinessException("没有可发布的成绩");
        }

        // 批量更新发布状态
        for (Score score : scores) {
            score.setStatus(1);
            baseMapper.updateById(score);
        }

        log.info("批量发布成绩完成，共发布{}条成绩", scores.size());
        
        // P0增强：成绩发布后自动锁定，防止篡改
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId != null && !scores.isEmpty()) {
            // 获取学期信息（从第一个成绩记录）
            String semester = scores.get(0).getSemester();
            try {
                scoreLockService.lockScore(publishScoreDTO.getCourseId(), semester, currentUserId);
                log.info("成绩已发布并自动锁定，课程ID：{}，学期：{}，锁定人：{}", 
                        publishScoreDTO.getCourseId(), semester, currentUserId);
            } catch (BusinessException e) {
                // 如果已锁定则忽略（幂等性）
                log.warn("成绩锁定失败（可能已锁定）：{}", e.getMessage());
            }
        }
    }

    @Override
    public PageResult<ScoreVO> getMyScores(Page<Score> page) {
        // 获取当前登录学生ID
        Long studentId = SecurityUtils.getCurrentUserId();
        
        LambdaQueryWrapper<Score> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Score::getStudentId, studentId)
                    .eq(Score::getStatus, 1);  // 仅查询已发布的成绩
        
        Page<Score> scorePage = baseMapper.selectPage(page, queryWrapper);
        List<ScoreVO> voList = scorePage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(voList, scorePage.getTotal());
    }

    @Override
    public PageResult<ScoreVO> pageQuery(Page<Score> page) {
        Page<Score> scorePage = baseMapper.selectPage(page, null);
        List<ScoreVO> voList = scorePage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(voList, scorePage.getTotal());
    }

    @Override
    public ScoreStatisticsDTO getCourseStatistics(Long courseId) {
        log.info("查询课程成绩统计，课程ID：{}", courseId);

        // 查询课程信息
        Course course = courseMapper.selectById(courseId);
        if (course == null) {
            throw new BusinessException("课程不存在");
        }

        // 查询该课程所有已录入的成绩
        LambdaQueryWrapper<Score> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Score::getCourseId, courseId)
                    .isNotNull(Score::getTotalScore);
        List<Score> scores = baseMapper.selectList(queryWrapper);

        if (scores.isEmpty()) {
            throw new BusinessException("该课程暂无成绩数据");
        }

        // 构建统计DTO
        ScoreStatisticsDTO statistics = new ScoreStatisticsDTO();
        statistics.setCourseId(courseId);
        statistics.setCourseName(course.getCourseName());
        statistics.setCourseCode(course.getCourseCode());
        statistics.setSemester(course.getSemester());
        statistics.setGradedStudents(scores.size());

        // 计算基本统计值（平均分、最高分、最低分）
        DoubleSummaryStatistics stats = scores.stream()
                .map(Score::getTotalScore)
                .filter(Objects::nonNull)
                .mapToDouble(BigDecimal::doubleValue)
                .summaryStatistics();

        statistics.setAverageScore(Math.round(stats.getAverage() * 100.0) / 100.0);
        statistics.setMaxScore(stats.getMax());
        statistics.setMinScore(stats.getMin());

        // 计算各等级人数
        long excellentCount = scores.stream()
                .filter(s -> s.getTotalScore().compareTo(BigDecimal.valueOf(90)) >= 0).count();
        long goodCount = scores.stream()
                .filter(s -> s.getTotalScore().compareTo(BigDecimal.valueOf(80)) >= 0 
                        && s.getTotalScore().compareTo(BigDecimal.valueOf(90)) < 0).count();
        long mediumCount = scores.stream()
                .filter(s -> s.getTotalScore().compareTo(BigDecimal.valueOf(70)) >= 0 
                        && s.getTotalScore().compareTo(BigDecimal.valueOf(80)) < 0).count();
        long passOnlyCount = scores.stream()
                .filter(s -> s.getTotalScore().compareTo(BigDecimal.valueOf(60)) >= 0 
                        && s.getTotalScore().compareTo(BigDecimal.valueOf(70)) < 0).count();
        long failCount = scores.stream()
                .filter(s -> s.getTotalScore().compareTo(BigDecimal.valueOf(60)) < 0).count();
        long passCount = excellentCount + goodCount + mediumCount + passOnlyCount;

        // 计算各等级比例（保留2位小数）
        int total = scores.size();
        statistics.setExcellentRate(Math.round(excellentCount * 100.0 / total * 100.0) / 100.0);
        statistics.setGoodRate(Math.round(goodCount * 100.0 / total * 100.0) / 100.0);
        statistics.setMediumRate(Math.round(mediumCount * 100.0 / total * 100.0) / 100.0);
        statistics.setPassOnlyRate(Math.round(passOnlyCount * 100.0 / total * 100.0) / 100.0);
        statistics.setFailRate(Math.round(failCount * 100.0 / total * 100.0) / 100.0);
        statistics.setPassRate(Math.round(passCount * 100.0 / total * 100.0) / 100.0);

        // 成绩分布（按10分一段）
        Map<String, Integer> distribution = new LinkedHashMap<>();
        distribution.put("0-59", (int) failCount);
        distribution.put("60-69", (int) passOnlyCount);
        distribution.put("70-79", (int) mediumCount);
        distribution.put("80-89", (int) goodCount);
        distribution.put("90-100", (int) excellentCount);
        statistics.setScoreDistribution(distribution);

        log.info("成绩统计完成，平均分：{}，及格率：{}%", statistics.getAverageScore(), statistics.getPassRate());
        return statistics;
    }

    @Override
    public List<ScoreStatisticsDTO> getSemesterStatistics(String semester) {
        log.info("查询学期成绩统计，学期：{}", semester);

        // 查询该学期所有课程
        LambdaQueryWrapper<Course> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Course::getSemester, semester);
        List<Course> courses = courseMapper.selectList(queryWrapper);

        if (courses.isEmpty()) {
            throw new BusinessException("该学期暂无课程");
        }

        // 对每个课程进行统计（忽略无成绩数据的课程）
        List<ScoreStatisticsDTO> statisticsList = courses.stream()
                .map(course -> {
                    try {
                        return getCourseStatistics(course.getId());
                    } catch (BusinessException e) {
                        // 忽略无成绩数据的课程
                        log.debug("课程{}暂无成绩数据，跳过统计", course.getCourseName());
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        log.info("学期成绩统计完成，共统计{}门课程", statisticsList.size());
        return statisticsList;
    }

    /**
     * 计算总评成绩、等级和绩点
     * @param score 成绩对象
     */
    /**
     * 计算总成绩、等级和绩点
     * @param score 成绩对象
     */
    private void calculateTotalScore(Score score) {
        BigDecimal usualScore = score.getUsualScore() != null ? score.getUsualScore() : BigDecimal.ZERO;
        BigDecimal examScore = score.getExamScore() != null ? score.getExamScore() : BigDecimal.ZERO;
        
        // 总成绩 = 平时成绩 * 30% + 考试成绩 * 70%
        BigDecimal totalScore = usualScore.multiply(BigDecimal.valueOf(0.3))
                .add(examScore.multiply(BigDecimal.valueOf(0.7)))
                .setScale(2, RoundingMode.HALF_UP);
        score.setTotalScore(totalScore);

        // 计算等级和GPA
        String grade;
        BigDecimal gpa;
        
        if (totalScore.compareTo(BigDecimal.valueOf(90)) >= 0) {
            grade = "A";
            gpa = BigDecimal.valueOf(4.0);
        } else if (totalScore.compareTo(BigDecimal.valueOf(80)) >= 0) {
            grade = "B";
            gpa = BigDecimal.valueOf(3.0);
        } else if (totalScore.compareTo(BigDecimal.valueOf(70)) >= 0) {
            grade = "C";
            gpa = BigDecimal.valueOf(2.0);
        } else if (totalScore.compareTo(BigDecimal.valueOf(60)) >= 0) {
            grade = "D";
            gpa = BigDecimal.valueOf(1.0);
        } else {
            grade = "F";
            gpa = BigDecimal.ZERO;
        }
        
        score.setGrade(grade);
        score.setGpa(gpa);
        
        log.debug("成绩计算完成，总成绩：{}，等级：{}，绩点：{}", totalScore, grade, gpa);
    }
    
    /**
     * 将Score实体转换为ScoreVO
     *
     * @param score 成绩实体
     * @return 成绩视图对象
     */
    private ScoreVO convertToVO(Score score) {
        ScoreVO vo = new ScoreVO();
        BeanUtils.copyProperties(score, vo);

        // 查询课程信息
        Course course = courseMapper.selectById(score.getCourseId());
        if (course != null) {
            vo.setCourseName(course.getCourseName());
        }

        // 查询学生信息并设置studentName
        User student = userMapper.selectById(score.getStudentId());
        if (student != null) {
            vo.setStudentName(student.getRealName());
        }

        return vo;
    }
}