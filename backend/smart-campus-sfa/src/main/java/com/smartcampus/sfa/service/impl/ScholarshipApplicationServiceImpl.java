package com.smartcampus.sfa.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.sfa.dto.ScholarshipApplicationCreateDTO;
import com.smartcampus.sfa.dto.ScholarshipApplicationQueryDTO;
import com.smartcampus.sfa.entity.Scholarship;
import com.smartcampus.sfa.entity.ScholarshipApplication;
import com.smartcampus.sfa.enums.ApplicationStatus;
import com.smartcampus.sfa.mapper.ScholarshipApplicationMapper;
import com.smartcampus.sfa.mapper.ScholarshipMapper;
import com.smartcampus.sfa.service.ScholarshipApplicationService;
import com.smartcampus.sfa.service.ScholarshipService;
import com.smartcampus.sfa.vo.ScholarshipStatisticsVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 奖学金申请服务实现类
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ScholarshipApplicationServiceImpl implements ScholarshipApplicationService {

    private final ScholarshipApplicationMapper applicationMapper;
    private final ScholarshipMapper scholarshipMapper;
    private final ScholarshipService scholarshipService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitApplication(ScholarshipApplicationCreateDTO createDTO) {
        // 1. 验证奖学金是否存在
        Scholarship scholarship = scholarshipMapper.selectById(createDTO.getScholarshipId());
        if (scholarship == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "奖学金不存在");
        }

        // 2. 验证奖学金是否可申请（时间窗口、名额）
        if (!scholarshipService.isScholarshipApplicable(scholarship)) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "奖学金当前不可申请");
        }

        // 3. 验证学生是否已申请该奖学金
        LambdaQueryWrapper<ScholarshipApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ScholarshipApplication::getScholarshipId, createDTO.getScholarshipId())
                .eq(ScholarshipApplication::getStudentId, createDTO.getStudentId())
                .eq(ScholarshipApplication::getAcademicYear, scholarship.getAcademicYear())
                .eq(ScholarshipApplication::getSemester, scholarship.getSemester());
        long count = applicationMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "您已申请该奖学金，请勿重复申请");
        }

        // 4. 验证申请条件（绩点、综合测评）
        validateApplicationRequirements(createDTO, scholarship);

        // 5. 创建申请记录
        ScholarshipApplication application = BeanUtil.copyProperties(createDTO, ScholarshipApplication.class);
        application.setAcademicYear(scholarship.getAcademicYear());
        application.setSemester(scholarship.getSemester());
        application.setStatus(ApplicationStatus.PENDING);

        int result = applicationMapper.insert(application);
        if (result != 1) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "提交申请失败");
        }

        log.info("学生{}提交奖学金申请成功，申请ID: {}", createDTO.getStudentName(), application.getId());
        return application.getId();
    }

    @Override
    public List<ScholarshipApplication> getMyApplications(Long studentId, String academicYear, String semester) {
        LambdaQueryWrapper<ScholarshipApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ScholarshipApplication::getStudentId, studentId);

        if (StringUtils.hasText(academicYear)) {
            wrapper.eq(ScholarshipApplication::getAcademicYear, academicYear);
        }
        if (StringUtils.hasText(semester)) {
            wrapper.eq(ScholarshipApplication::getSemester, semester);
        }

        wrapper.orderByDesc(ScholarshipApplication::getCreateTime);

        return applicationMapper.selectList(wrapper);
    }

    @Override
    public IPage<ScholarshipApplication> pageApplications(ScholarshipApplicationQueryDTO queryDTO, int pageNum, int pageSize) {
        // 构建查询条件
        LambdaQueryWrapper<ScholarshipApplication> wrapper = new LambdaQueryWrapper<>();

        if (queryDTO.getScholarshipId() != null) {
            wrapper.eq(ScholarshipApplication::getScholarshipId, queryDTO.getScholarshipId());
        }
        if (queryDTO.getStudentId() != null) {
            wrapper.eq(ScholarshipApplication::getStudentId, queryDTO.getStudentId());
        }
        if (StringUtils.hasText(queryDTO.getStudentName())) {
            wrapper.like(ScholarshipApplication::getStudentName, queryDTO.getStudentName());
        }
        if (StringUtils.hasText(queryDTO.getStudentNo())) {
            wrapper.like(ScholarshipApplication::getStudentNo, queryDTO.getStudentNo());
        }
        if (queryDTO.getMajorId() != null) {
            wrapper.eq(ScholarshipApplication::getMajorId, queryDTO.getMajorId());
        }
        if (queryDTO.getClassId() != null) {
            wrapper.eq(ScholarshipApplication::getClassId, queryDTO.getClassId());
        }
        if (StringUtils.hasText(queryDTO.getAcademicYear())) {
            wrapper.eq(ScholarshipApplication::getAcademicYear, queryDTO.getAcademicYear());
        }
        if (StringUtils.hasText(queryDTO.getSemester())) {
            wrapper.eq(ScholarshipApplication::getSemester, queryDTO.getSemester());
        }
        if (queryDTO.getStatus() != null) {
            wrapper.eq(ScholarshipApplication::getStatus, queryDTO.getStatus());
        }

        wrapper.orderByDesc(ScholarshipApplication::getCreateTime);

        // 分页查询
        Page<ScholarshipApplication> page = new Page<>(pageNum, pageSize);
        return applicationMapper.selectPage(page, wrapper);
    }

    @Override
    public ScholarshipApplication getApplicationById(Long id) {
        ScholarshipApplication application = applicationMapper.selectById(id);
        if (application == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "申请记录不存在");
        }
        return application;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelApplication(Long id, Long studentId) {
        // 1. 查询申请记录
        ScholarshipApplication application = getApplicationById(id);

        // 2. 验证权限（只能取消自己的申请）
        if (!application.getStudentId().equals(studentId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "只能取消自己的申请");
        }

        // 3. 验证状态（只有待审核状态可以取消）
        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "只有待审核状态的申请可以取消");
        }

        // 4. 更新状态为已取消
        application.setStatus(ApplicationStatus.CANCELLED);
        int result = applicationMapper.updateById(application);
        if (result != 1) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "取消申请失败");
        }

        log.info("学生{}取消奖学金申请成功，申请ID: {}", application.getStudentName(), id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void firstReview(Long applicationId, Boolean approved, Long reviewerId, String reviewerName, String comment) {
        // 1. 查询申请记录
        ScholarshipApplication application = getApplicationById(applicationId);

        // 2. 验证状态（只有待审核状态可以初审）
        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "只有待审核状态的申请可以进行初审");
        }

        // 3. 更新初审信息
        application.setFirstReviewerId(reviewerId);
        application.setFirstReviewerName(reviewerName);
        application.setFirstReviewComment(comment);
        application.setFirstReviewTime(LocalDateTime.now());
        application.setStatus(approved ? ApplicationStatus.FIRST_APPROVED : ApplicationStatus.FIRST_REJECTED);

        int result = applicationMapper.updateById(application);
        if (result != 1) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "初审失败");
        }

        log.info("初审完成，申请ID: {}，结果: {}", applicationId, approved ? "通过" : "驳回");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void secondReview(Long applicationId, Boolean approved, Long reviewerId, String reviewerName, String comment) {
        // 1. 查询申请记录
        ScholarshipApplication application = getApplicationById(applicationId);

        // 2. 验证状态（只有初审通过状态可以复审）
        if (application.getStatus() != ApplicationStatus.FIRST_APPROVED) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "只有初审通过的申请可以进行复审");
        }

        // 3. 更新复审信息
        application.setSecondReviewerId(reviewerId);
        application.setSecondReviewerName(reviewerName);
        application.setSecondReviewComment(comment);
        application.setSecondReviewTime(LocalDateTime.now());
        application.setStatus(approved ? ApplicationStatus.SECOND_APPROVED : ApplicationStatus.SECOND_REJECTED);

        int result = applicationMapper.updateById(application);
        if (result != 1) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "复审失败");
        }

        log.info("复审完成，申请ID: {}，结果: {}", applicationId, approved ? "通过" : "驳回");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startPublicize(List<Long> applicationIds, LocalDateTime startTime, LocalDateTime endTime) {
        // 1. 验证时间
        if (endTime.isBefore(startTime)) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "公示结束时间不能早于开始时间");
        }

        // 2. 批量更新公示信息
        for (Long applicationId : applicationIds) {
            ScholarshipApplication application = getApplicationById(applicationId);

            // 验证状态（只有复审通过状态可以公示）
            if (application.getStatus() != ApplicationStatus.SECOND_APPROVED) {
                throw new BusinessException(ErrorCode.BUSINESS_ERROR,
                        String.format("申请ID: %d 不是复审通过状态，不能公示", applicationId));
            }

            application.setPublicizeStartTime(startTime);
            application.setPublicizeEndTime(endTime);
            application.setStatus(ApplicationStatus.PUBLICIZING);

            int result = applicationMapper.updateById(application);
            if (result != 1) {
                throw new BusinessException(ErrorCode.BUSINESS_ERROR, "开始公示失败");
            }
        }

        log.info("批量开始公示，申请数量: {}", applicationIds.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveApplication(Long applicationId) {
        // 1. 查询申请记录
        ScholarshipApplication application = getApplicationById(applicationId);

        // 2. 验证状态（只有公示中状态可以批准）
        if (application.getStatus() != ApplicationStatus.PUBLICIZING) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "只有公示中的申请可以批准");
        }

        // 3. 验证公示期是否结束
        if (application.getPublicizeEndTime() != null
                && LocalDateTime.now().isBefore(application.getPublicizeEndTime())) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "公示期未结束，不能批准");
        }

        // 4. 更新状态为已批准
        application.setStatus(ApplicationStatus.APPROVED);

        int result = applicationMapper.updateById(application);
        if (result != 1) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "批准申请失败");
        }

        log.info("批准申请成功，申请ID: {}", applicationId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payScholarships(List<Long> applicationIds, BigDecimal payAmount) {
        for (Long applicationId : applicationIds) {
            // 1. 查询申请记录
            ScholarshipApplication application = getApplicationById(applicationId);

            // 2. 验证状态（只有已批准状态可以发放）
            if (application.getStatus() != ApplicationStatus.APPROVED) {
                throw new BusinessException(ErrorCode.BUSINESS_ERROR,
                        String.format("申请ID: %d 不是已批准状态，不能发放", applicationId));
            }

            // 3. 确定发放金额
            BigDecimal finalAmount = payAmount;
            if (finalAmount == null) {
                // 使用奖学金设置的金额
                Scholarship scholarship = scholarshipMapper.selectById(application.getScholarshipId());
                if (scholarship == null) {
                    throw new BusinessException(ErrorCode.NOT_FOUND, "奖学金不存在");
                }
                finalAmount = scholarship.getAmount();
            }

            // 4. 更新发放信息
            application.setPaidTime(LocalDateTime.now());
            application.setPaidAmount(finalAmount);
            application.setStatus(ApplicationStatus.PAID);

            int result = applicationMapper.updateById(application);
            if (result != 1) {
                throw new BusinessException(ErrorCode.BUSINESS_ERROR, "发放奖学金失败");
            }
        }

        log.info("批量发放奖学金完成，申请数量: {}", applicationIds.size());
    }

    @Override
    public List<ScholarshipApplication> listPaidApplications(Long scholarshipId, String academicYear, String semester) {
        LambdaQueryWrapper<ScholarshipApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ScholarshipApplication::getStatus, ApplicationStatus.PAID);

        if (scholarshipId != null) {
            wrapper.eq(ScholarshipApplication::getScholarshipId, scholarshipId);
        }
        if (StringUtils.hasText(academicYear)) {
            wrapper.eq(ScholarshipApplication::getAcademicYear, academicYear);
        }
        if (StringUtils.hasText(semester)) {
            wrapper.eq(ScholarshipApplication::getSemester, semester);
        }

        wrapper.orderByDesc(ScholarshipApplication::getPaidTime);

        return applicationMapper.selectList(wrapper);
    }

    @Override
    public ScholarshipStatisticsVO getStatistics(Long scholarshipId, String academicYear, String semester) {
        // 1. 统计申请总数
        LambdaQueryWrapper<ScholarshipApplication> totalWrapper = buildBaseWrapper(scholarshipId, academicYear, semester);
        Long totalApplications = applicationMapper.selectCount(totalWrapper);

        // 2. 统计已批准数量
        LambdaQueryWrapper<ScholarshipApplication> approvedWrapper = buildBaseWrapper(scholarshipId, academicYear, semester);
        approvedWrapper.eq(ScholarshipApplication::getStatus, ApplicationStatus.APPROVED);
        Long approvedCount = applicationMapper.selectCount(approvedWrapper);

        // 3. 查询已发放记录
        LambdaQueryWrapper<ScholarshipApplication> paidWrapper = buildBaseWrapper(scholarshipId, academicYear, semester);
        paidWrapper.eq(ScholarshipApplication::getStatus, ApplicationStatus.PAID);
        List<ScholarshipApplication> paidApplications = applicationMapper.selectList(paidWrapper);

        // 4. 计算发放统计
        int paidCount = paidApplications.size();
        BigDecimal totalAmount = paidApplications.stream()
                .map(ScholarshipApplication::getPaidAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal avgAmount = paidCount > 0 
                ? totalAmount.divide(new BigDecimal(paidCount), 2, RoundingMode.HALF_UP) 
                : BigDecimal.ZERO;
        BigDecimal coverageRate = totalApplications > 0 
                ? new BigDecimal(paidCount).divide(new BigDecimal(totalApplications), 4, RoundingMode.HALF_UP) 
                : BigDecimal.ZERO;

        // 5. 获取奖学金名称
        String scholarshipName = null;
        if (scholarshipId != null) {
            Scholarship scholarship = scholarshipMapper.selectById(scholarshipId);
            if (scholarship != null) {
                scholarshipName = scholarship.getName();
            }
        }

        // 6. 构建统计结果
        return ScholarshipStatisticsVO.builder()
                .academicYear(academicYear)
                .semester(semester)
                .scholarshipId(scholarshipId)
                .scholarshipName(scholarshipName)
                .totalApplications(totalApplications.intValue())
                .approvedCount(approvedCount.intValue())
                .paidCount(paidCount)
                .totalAmount(totalAmount)
                .avgAmount(avgAmount)
                .coverageRate(coverageRate)
                .build();
    }

    /**
     * 构建基础查询条件
     */
    private LambdaQueryWrapper<ScholarshipApplication> buildBaseWrapper(Long scholarshipId, String academicYear, String semester) {
        LambdaQueryWrapper<ScholarshipApplication> wrapper = new LambdaQueryWrapper<>();
        if (scholarshipId != null) {
            wrapper.eq(ScholarshipApplication::getScholarshipId, scholarshipId);
        }
        if (StringUtils.hasText(academicYear)) {
            wrapper.eq(ScholarshipApplication::getAcademicYear, academicYear);
        }
        if (StringUtils.hasText(semester)) {
            wrapper.eq(ScholarshipApplication::getSemester, semester);
        }
        return wrapper;
    }

    /**
     * 验证申请条件
     */
    private void validateApplicationRequirements(ScholarshipApplicationCreateDTO createDTO, Scholarship scholarship) {
        // 验证绩点要求
        if (scholarship.getGpaRequirement() != null
                && createDTO.getGpa().compareTo(scholarship.getGpaRequirement()) < 0) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR,
                    String.format("绩点不满足要求，要求：%s，当前：%s",
                            scholarship.getGpaRequirement(), createDTO.getGpa()));
        }

        // 验证综合测评要求
        if (scholarship.getEvaluationRequirement() != null
                && createDTO.getEvaluationScore().compareTo(scholarship.getEvaluationRequirement()) < 0) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR,
                    String.format("综合测评分数不满足要求，要求：%s，当前：%s",
                            scholarship.getEvaluationRequirement(), createDTO.getEvaluationScore()));
        }
    }
}
