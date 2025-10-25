package com.smartcampus.edu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.edu.dto.ExamDTO;
import com.smartcampus.edu.entity.Exam;
import com.smartcampus.edu.vo.ExamVO;
import com.smartcampus.common.model.dto.response.PageResult;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * 考试业务逻辑接口
 *
 * @author BaSui
 * @date 2025-10-08
 */
public interface ExamService extends IService<Exam> {

    /**
     * 新增考试
     * @param examDTO 考试信息
     * @return 考试ID
     */
    Long add(ExamDTO examDTO);

    /**
     * 修改考试
     * @param examDTO 考试信息
     */
    void modify(ExamDTO examDTO);

    /**
     * 分页查询考试
     * @param page 分页参数
     * @return 考试分页结果
     */
    PageResult<ExamVO> pageQuery(Page<Exam> page);

    /**
     * 查询考试详情
     * @param id 考试ID
     * @return 考试详情
     */
    ExamVO getExamVoById(Long id);
}