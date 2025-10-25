package com.smartcampus.hr.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.hr.dto.JobApplicationDTO;
import com.smartcampus.hr.dto.JobPostingDTO;
import com.smartcampus.hr.entity.Interview;
import com.smartcampus.hr.entity.JobApplication;
import com.smartcampus.hr.entity.JobPosting;
import com.smartcampus.hr.mapper.InterviewMapper;
import com.smartcampus.hr.mapper.JobApplicationMapper;
import com.smartcampus.hr.mapper.JobPostingMapper;
import com.smartcampus.hr.service.RecruitmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 招聘服务实现
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Service
@RequiredArgsConstructor
public class RecruitmentServiceImpl implements RecruitmentService {

    private final JobPostingMapper jobPostingMapper;
    private final JobApplicationMapper applicationMapper;
    private final InterviewMapper interviewMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long publishJob(JobPostingDTO dto) {
        // 创建职位
        JobPosting job = new JobPosting();
        BeanUtils.copyProperties(dto, job);
        job.setPostingStatus(1); // 已发布

        jobPostingMapper.insert(job);

        return job.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void closeJob(Long jobId) {
        // 查询职位
        JobPosting job = jobPostingMapper.selectById(jobId);
        if (job == null) {
            throw new BusinessException("职位不存在");
        }

        // 更新状态
        job.setPostingStatus(2); // 已关闭
        jobPostingMapper.updateById(job);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitApplication(JobApplicationDTO dto) {
        // 查询职位
        JobPosting job = jobPostingMapper.selectById(dto.getJobPostingId());
        if (job == null) {
            throw new BusinessException("职位不存在");
        }

        // 校验职位状态
        if (job.getPostingStatus() != 1) {
            throw new BusinessException("职位已关闭，不能投递简历");
        }

        // 创建申请
        JobApplication application = new JobApplication();
        BeanUtils.copyProperties(dto, application);
        application.setScreeningStatus(0); // 待筛选
        application.setApplicationDate(LocalDate.now());

        applicationMapper.insert(application);

        return application.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void screenApplication(Long applicationId, boolean passed, String comments) {
        // 查询申请
        JobApplication application = applicationMapper.selectById(applicationId);
        if (application == null) {
            throw new BusinessException("申请不存在");
        }

        // 校验状态
        if (application.getScreeningStatus() != 0) {
            throw new BusinessException("申请已筛选");
        }

        // 更新筛选结果
        application.setScreeningStatus(passed ? 1 : 4); // 1-通过筛选，4-已拒绝
        application.setScreeningComments(comments);
        applicationMapper.updateById(application);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long scheduleInterview(Long applicationId, Integer interviewType,
                                  LocalDateTime interviewDate, String location, String interviewer) {
        // 查询申请
        JobApplication application = applicationMapper.selectById(applicationId);
        if (application == null) {
            throw new BusinessException("申请不存在");
        }

        // 校验状态
        if (application.getScreeningStatus() != 1) {
            throw new BusinessException("申请未通过筛选");
        }

        // 创建面试
        Interview interview = new Interview();
        interview.setApplicationId(applicationId);
        interview.setInterviewType(interviewType);
        interview.setInterviewDate(interviewDate);
        interview.setInterviewLocation(location);
        interview.setInterviewer(interviewer);
        interview.setInterviewStatus(0); // 待面试
        interview.setInterviewResult(0); // 待定

        interviewMapper.insert(interview);

        // 更新申请状态
        application.setScreeningStatus(2); // 面试中
        applicationMapper.updateById(application);

        return interview.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void evaluateInterview(Long interviewId, BigDecimal score, String comments, boolean passed) {
        // 查询面试
        Interview interview = interviewMapper.selectById(interviewId);
        if (interview == null) {
            throw new BusinessException("面试记录不存在");
        }

        // 更新评价
        interview.setInterviewScore(score);
        interview.setInterviewComments(comments);
        interview.setInterviewStatus(1); // 已完成
        interview.setInterviewResult(passed ? 1 : 2); // 1-通过，2-不通过

        interviewMapper.updateById(interview);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendOffer(Long applicationId) {
        // 查询申请
        JobApplication application = applicationMapper.selectById(applicationId);
        if (application == null) {
            throw new BusinessException("申请不存在");
        }

        // 更新状态
        application.setScreeningStatus(3); // 已录用
        applicationMapper.updateById(application);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmOffer(Long applicationId, boolean accepted) {
        // 查询申请
        JobApplication application = applicationMapper.selectById(applicationId);
        if (application == null) {
            throw new BusinessException("申请不存在");
        }

        // 更新状态
        if (accepted) {
            application.setScreeningStatus(5); // 已入职
        } else {
            application.setScreeningStatus(6); // 拒绝Offer
        }
        applicationMapper.updateById(application);
    }

    @Override
    public Page<JobApplication> pageApplications(int pageNum, int pageSize, Long jobPostingId) {
        Page<JobApplication> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<JobApplication> wrapper = new LambdaQueryWrapper<>();
        if (jobPostingId != null) {
            wrapper.eq(JobApplication::getJobPostingId, jobPostingId);
        }
        wrapper.orderByDesc(JobApplication::getApplicationDate);
        return applicationMapper.selectPage(page, wrapper);
    }

    @Override
    public JobPosting getJobById(Long id) {
        return jobPostingMapper.selectById(id);
    }
}
