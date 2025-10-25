package com.smartcampus.edu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.edu.dto.TeacherEvaluationDTO;
import com.smartcampus.edu.entity.Course;
import com.smartcampus.edu.entity.Teacher;
import com.smartcampus.edu.entity.TeacherEvaluation;
import com.smartcampus.edu.mapper.CourseMapper;
import com.smartcampus.edu.mapper.TeacherEvaluationMapper;
import com.smartcampus.edu.mapper.TeacherMapper;
import com.smartcampus.edu.service.TeacherEvaluationService;
import com.smartcampus.edu.vo.TeacherEvaluationVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 教师评价服务实现类
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TeacherEvaluationServiceImpl implements TeacherEvaluationService {

    private final TeacherEvaluationMapper evaluationMapper;
    private final TeacherMapper teacherMapper;
    private final CourseMapper courseMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean submitEvaluation(TeacherEvaluationDTO evaluationDTO, Long studentId) {
        // 检查是否已评价
        if (hasEvaluated(studentId, evaluationDTO.getCourseId(), evaluationDTO.getSemester())) {
            throw new BusinessException("您已对该课程进行过评价");
        }

        // 检查教师是否存在
        Teacher teacher = teacherMapper.selectById(evaluationDTO.getTeacherId());
        if (teacher == null) {
            throw new BusinessException("教师不存在");
        }

        // 检查课程是否存在
        Course course = courseMapper.selectById(evaluationDTO.getCourseId());
        if (course == null) {
            throw new BusinessException("课程不存在");
        }

        TeacherEvaluation evaluation = new TeacherEvaluation();
        BeanUtils.copyProperties(evaluationDTO, evaluation);
        evaluation.setStudentId(studentId);

        int result = evaluationMapper.insert(evaluation);
        return result > 0;
    }

    @Override
    public Page<TeacherEvaluationVO> getEvaluations(Page<TeacherEvaluationVO> page, Long teacherId, Long courseId, String semester) {
        LambdaQueryWrapper<TeacherEvaluation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(teacherId != null, TeacherEvaluation::getTeacherId, teacherId)
               .eq(courseId != null, TeacherEvaluation::getCourseId, courseId)
               .eq(semester != null, TeacherEvaluation::getSemester, semester)
               .orderByDesc(TeacherEvaluation::getCreateTime);

        Page<TeacherEvaluation> evaluationPage = evaluationMapper.selectPage(
                new Page<>(page.getCurrent(), page.getSize()), wrapper);

        Page<TeacherEvaluationVO> voPage = new Page<>(evaluationPage.getCurrent(), evaluationPage.getSize(), evaluationPage.getTotal());
        List<TeacherEvaluationVO> voList = evaluationPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        voPage.setRecords(voList);

        return voPage;
    }

    @Override
    public Map<String, Object> getAverageScore(Long teacherId, String semester) {
        LambdaQueryWrapper<TeacherEvaluation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TeacherEvaluation::getTeacherId, teacherId)
               .eq(semester != null, TeacherEvaluation::getSemester, semester);

        List<TeacherEvaluation> evaluations = evaluationMapper.selectList(wrapper);

        if (evaluations.isEmpty()) {
            Map<String, Object> result = new HashMap<>();
            result.put("averageScore", 0.0);
            result.put("evaluationCount", 0);
            return result;
        }

        double avgScore = evaluations.stream()
                .mapToInt(TeacherEvaluation::getScore)
                .average()
                .orElse(0.0);

        double avgAttitude = evaluations.stream()
                .filter(e -> e.getAttitudeScore() != null)
                .mapToInt(TeacherEvaluation::getAttitudeScore)
                .average()
                .orElse(0.0);

        double avgContent = evaluations.stream()
                .filter(e -> e.getContentScore() != null)
                .mapToInt(TeacherEvaluation::getContentScore)
                .average()
                .orElse(0.0);

        double avgMethod = evaluations.stream()
                .filter(e -> e.getMethodScore() != null)
                .mapToInt(TeacherEvaluation::getMethodScore)
                .average()
                .orElse(0.0);

        Map<String, Object> result = new HashMap<>();
        result.put("averageScore", round(avgScore, 2));
        result.put("averageAttitudeScore", round(avgAttitude, 2));
        result.put("averageContentScore", round(avgContent, 2));
        result.put("averageMethodScore", round(avgMethod, 2));
        result.put("evaluationCount", evaluations.size());

        return result;
    }

    @Override
    public Map<String, Object> getEvaluationSummary(Long teacherId) {
        LambdaQueryWrapper<TeacherEvaluation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TeacherEvaluation::getTeacherId, teacherId);

        List<TeacherEvaluation> evaluations = evaluationMapper.selectList(wrapper);

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalCount", evaluations.size());

        // 评分分布
        Map<Integer, Long> scoreDistribution = evaluations.stream()
                .collect(Collectors.groupingBy(TeacherEvaluation::getScore, Collectors.counting()));
        summary.put("scoreDistribution", scoreDistribution);

        // 最近学期的平均分
        Map<String, Object> latestAverage = getAverageScore(teacherId, null);
        summary.put("latestAverage", latestAverage);

        return summary;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteEvaluation(Long id) {
        TeacherEvaluation evaluation = evaluationMapper.selectById(id);
        if (evaluation == null) {
            throw new BusinessException("评价记录不存在");
        }

        int result = evaluationMapper.deleteById(id);
        return result > 0;
    }

    @Override
    public boolean hasEvaluated(Long studentId, Long courseId, String semester) {
        LambdaQueryWrapper<TeacherEvaluation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TeacherEvaluation::getStudentId, studentId)
               .eq(TeacherEvaluation::getCourseId, courseId)
               .eq(TeacherEvaluation::getSemester, semester);

        return evaluationMapper.selectCount(wrapper) > 0;
    }

    /**
     * 转换为VO对象
     */
    private TeacherEvaluationVO convertToVO(TeacherEvaluation evaluation) {
        TeacherEvaluationVO vo = new TeacherEvaluationVO();
        BeanUtils.copyProperties(evaluation, vo);

        // 查询教师信息
        Teacher teacher = teacherMapper.selectById(evaluation.getTeacherId());
        if (teacher != null) {
            vo.setTeacherName(teacher.getTeacherNo()); // 简化处理，应该从User表查询真实姓名
        }

        // 查询课程信息
        Course course = courseMapper.selectById(evaluation.getCourseId());
        if (course != null) {
            vo.setCourseName(course.getCourseName());
        }

        // 匿名评价不显示学生姓名
        if (evaluation.getAnonymous() != null && evaluation.getAnonymous() == 1) {
            vo.setStudentName("匿名");
        }

        return vo;
    }

    /**
     * 四舍五入
     */
    private double round(double value, int places) {
        BigDecimal bd = BigDecimal.valueOf(value);
        bd = bd.setScale(places, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }
}
