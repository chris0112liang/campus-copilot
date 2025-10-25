package com.smartcampus.edu.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.edu.dto.CourseDTO;
import com.smartcampus.edu.entity.Course;
import com.smartcampus.edu.mapper.CourseMapper;
import com.smartcampus.edu.service.CourseService;
import com.smartcampus.edu.vo.CourseVO;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.mapper.UserMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 课程业务逻辑实现
 *
 * @author BaSui
 * @date 2025-10-08
 */
@Service


public class CourseServiceImpl extends ServiceImpl<CourseMapper, Course> implements CourseService {

    private final UserMapper userMapper;

    public CourseServiceImpl(CourseMapper courseMapper, UserMapper userMapper) {
        this.baseMapper = courseMapper;
        this.userMapper = userMapper;
    }



    @Override
    @Transactional
    public Long add(CourseDTO courseDTO) {
        Course course = new Course();
        BeanUtils.copyProperties(courseDTO, course);
        if (baseMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Course>().eq(Course::getCourseCode, courseDTO.getCourseCode())) != null) {
            throw new com.smartcampus.common.core.exception.BusinessException("课程编码已存在");
        }
        baseMapper.insert(course);
        return course.getId();
    }

    @Override
    @Transactional
    public void modify(CourseDTO courseDTO) {
        Course course = baseMapper.selectById(courseDTO.getId());
        if (course == null) {
            throw new BusinessException("课程不存在");
        }
        BeanUtils.copyProperties(courseDTO, course);
        Course existingCourse = baseMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Course>().eq(Course::getCourseCode, courseDTO.getCourseCode()));
        if (existingCourse != null && !existingCourse.getId().equals(courseDTO.getId())) {
            throw new com.smartcampus.common.core.exception.BusinessException("课程编码已存在");
        }
        baseMapper.updateById(course);
    }

    @Override
    public PageResult<CourseVO> pageQuery(Page<Course> page) {
        Page<Course> coursePage = baseMapper.selectPage(page, null);
        List<CourseVO> courseVOList = coursePage.getRecords().stream().map(course -> {
            CourseVO courseVO = new CourseVO();
            BeanUtils.copyProperties(course, courseVO);
            
            // 关联查询教师姓名
            if (course.getTeacherId() != null) {
                User teacher = userMapper.selectById(course.getTeacherId());
                if (teacher != null) {
                    courseVO.setTeacherName(teacher.getRealName());
                }
            }
            
            return courseVO;
        }).collect(Collectors.toList());

        return PageResult.of(courseVOList, coursePage.getTotal());
    }



    @Override
    public CourseVO getCourseVoById(Long id) {
        Course course = baseMapper.selectById(id);
        if (course == null) {
            return null;
        }
        CourseVO courseVO = new CourseVO();
        BeanUtils.copyProperties(course, courseVO);
        
        // 关联查询教师姓名
        if (course.getTeacherId() != null) {
            User teacher = userMapper.selectById(course.getTeacherId());
            if (teacher != null) {
                courseVO.setTeacherName(teacher.getRealName());
            }
        }
        
        return courseVO;
    }
}