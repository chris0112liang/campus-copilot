package com.smartcampus.hr.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.hr.dto.JobApplicationDTO;
import com.smartcampus.hr.dto.JobPostingDTO;
import com.smartcampus.hr.entity.JobApplication;
import com.smartcampus.hr.entity.JobPosting;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 招聘服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface RecruitmentService {

    /**
     * 发布职位
     */
    Long publishJob(JobPostingDTO dto);

    /**
     * 关闭职位
     */
    void closeJob(Long jobId);

    /**
     * 投递简历
     */
    Long submitApplication(JobApplicationDTO dto);

    /**
     * 筛选简历
     */
    void screenApplication(Long applicationId, boolean passed, String comments);

    /**
     * 安排面试
     */
    Long scheduleInterview(Long applicationId, Integer interviewType, 
                          LocalDateTime interviewDate, String location, String interviewer);

    /**
     * 面试评价
     */
    void evaluateInterview(Long interviewId, BigDecimal score, String comments, boolean passed);

    /**
     * 发送Offer
     */
    void sendOffer(Long applicationId);

    /**
     * Offer确认
     */
    void confirmOffer(Long applicationId, boolean accepted);

    /**
     * 分页查询应聘者
     */
    Page<JobApplication> pageApplications(int pageNum, int pageSize, Long jobPostingId);

    /**
     * 查询职位详情
     */
    JobPosting getJobById(Long id);
}
