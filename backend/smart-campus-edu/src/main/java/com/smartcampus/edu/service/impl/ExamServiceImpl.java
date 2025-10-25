package com.smartcampus.edu.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.edu.dto.ExamDTO;
import com.smartcampus.edu.entity.Exam;
import com.smartcampus.edu.mapper.ExamMapper;
import com.smartcampus.edu.service.ExamService;
import com.smartcampus.edu.vo.ExamVO;
import com.smartcampus.edu.entity.Course;
import com.smartcampus.edu.mapper.CourseMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import com.smartcampus.common.util.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;
import java.util.stream.Collectors;

/**
 * 考试业务逻辑实现
 *
 * @author BaSui
 * @date 2025-10-08
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ExamServiceImpl extends ServiceImpl<ExamMapper, Exam> implements ExamService {
    
    private final CourseMapper courseMapper;

    @Override
    @Transactional
    public Long add(ExamDTO examDTO) {
        log.info("添加考试安排，课程ID：{}", examDTO.getCourseId());
        
        // 权限校验，只有教师或管理员能操作
        if (!SecurityUtils.hasTeacherOrAdminRole()) {
            throw new BusinessException("无权限添加考试安排");
        }
        
        // 检查课程是否存在
        Course course = courseMapper.selectById(examDTO.getCourseId());
        if (course == null) {
            throw new BusinessException("课程不存在");
        }
        
        Exam exam = new Exam();
        BeanUtils.copyProperties(examDTO, exam);
        baseMapper.insert(exam);
        
        log.info("考试安排添加成功，考试ID：{}", exam.getId());
        return exam.getId();
    }

    @Override
    @Transactional
    public void modify(ExamDTO examDTO) {
        log.info("修改考试安排，考试ID：{}", examDTO.getId());
        
        Exam exam = baseMapper.selectById(examDTO.getId());
        if (exam == null) {
            throw new BusinessException("考试安排不存在");
        }
        
        // 权限校验，只有教师或管理员能操作
        if (!SecurityUtils.hasTeacherOrAdminRole()) {
            throw new BusinessException("无权限修改考试安排");
        }
        
        // 检查课程是否存在
        Course course = courseMapper.selectById(examDTO.getCourseId());
        if (course == null) {
            throw new BusinessException("课程不存在");
        }
        
        BeanUtils.copyProperties(examDTO, exam);
        baseMapper.updateById(exam);
        
        log.info("考试安排修改成功，考试ID：{}", exam.getId());
    }

    @Override
    public PageResult<ExamVO> pageQuery(Page<Exam> page) {
        Page<Exam> examPage = baseMapper.selectPage(page, null);
        List<ExamVO> examVOList = examPage.getRecords().stream().map(exam -> {
            ExamVO examVO = new ExamVO();
            BeanUtils.copyProperties(exam, examVO);
            
            // 关联查询课程名称
            Course course = courseMapper.selectById(exam.getCourseId());
            if (course != null) {
                examVO.setCourseName(course.getCourseName());
                examVO.setCourseCode(course.getCourseCode());
            }
            
            return examVO;
        }).collect(Collectors.toList());

        return PageResult.of(examVOList, examPage.getTotal());
    }

    @Override
    public ExamVO getExamVoById(Long id) {
        Exam exam = baseMapper.selectById(id);
        if (exam == null) {
            return null;
        }
        ExamVO examVO = new ExamVO();
        BeanUtils.copyProperties(exam, examVO);
        
        // 关联查询课程名称
        Course course = courseMapper.selectById(exam.getCourseId());
        if (course != null) {
            examVO.setCourseName(course.getCourseName());
            examVO.setCourseCode(course.getCourseCode());
        }
        
        return examVO;
    }
}