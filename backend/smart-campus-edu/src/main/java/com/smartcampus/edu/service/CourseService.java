package com.smartcampus.edu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.edu.dto.CourseDTO;
import com.smartcampus.edu.entity.Course;
import com.smartcampus.edu.vo.CourseVO;
import com.smartcampus.common.model.dto.response.PageResult;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * 课程业务逻辑接口
 *
 * @author BaSui
 * @date 2025-10-08
 */
public interface CourseService extends IService<Course> {

    /**
     * 新增课程
     * @param courseDTO 课程信息
     * @return 课程ID
     */
    Long add(CourseDTO courseDTO);

    /**
     * 修改课程
     * @param courseDTO 课程信息
     */
    void modify(CourseDTO courseDTO);

    /**
     * 分页查询课程
     * @param page 分页参数
     * @return 课程分页结果
     */
    PageResult<CourseVO> pageQuery(Page<Course> page);

    /**
     * 查询课程详情
     * @param id 课程ID
     * @return 课程详情
     */
    CourseVO getCourseVoById(Long id);
}