package com.smartcampus.edu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.edu.dto.ApproveDTO;
import com.smartcampus.edu.dto.EnrollDTO;
import com.smartcampus.edu.dto.WithdrawDTO;
import com.smartcampus.edu.entity.Enrollment;
import com.smartcampus.edu.vo.EnrollmentVO;
import com.smartcampus.common.model.dto.response.PageResult;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * 选课业务逻辑接口
 *
 * @author BaSui
 * @date 2025-10-08
 */
public interface EnrollmentService extends IService<Enrollment> {

    /**
     * 学生选课
     * @param enrollDTO 选课信息
     */
    void enroll(EnrollDTO enrollDTO);

    /**
     * 学生退课
     * @param withdrawDTO 退课信息
     */
    void withdraw(WithdrawDTO withdrawDTO);

    /**
     * 教务审核
     * @param approveDTO 审核信息
     */
    void approve(ApproveDTO approveDTO);

    /**
     * 查询我的选课
     * @param page 分页参数
     * @return 选课分页结果
     */
    PageResult<EnrollmentVO> getMyEnrollments(Page<Enrollment> page);

    /**
     * 分页查询选课记录
     * @param page 分页参数
     * @return 选课分页结果
     */
    PageResult<EnrollmentVO> pageQuery(Page<Enrollment> page);
}