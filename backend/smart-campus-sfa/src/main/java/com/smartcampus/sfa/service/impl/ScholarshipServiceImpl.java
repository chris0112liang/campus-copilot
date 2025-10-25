package com.smartcampus.sfa.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.sfa.dto.ScholarshipCreateDTO;
import com.smartcampus.sfa.dto.ScholarshipQueryDTO;
import com.smartcampus.sfa.dto.ScholarshipUpdateDTO;
import com.smartcampus.sfa.entity.Scholarship;
import com.smartcampus.sfa.enums.ScholarshipStatus;
import com.smartcampus.sfa.mapper.ScholarshipMapper;
import com.smartcampus.sfa.service.ScholarshipService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 奖学金服务实现类
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ScholarshipServiceImpl implements ScholarshipService {

    private final ScholarshipMapper scholarshipMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createScholarship(ScholarshipCreateDTO createDTO) {
        // 参数校验
        validateCreateDTO(createDTO);

        // 转换为实体类
        Scholarship scholarship = BeanUtil.copyProperties(createDTO, Scholarship.class);
        scholarship.setUsedQuota(0);
        scholarship.setStatus(ScholarshipStatus.ENABLED);

        // 插入数据库
        int result = scholarshipMapper.insert(scholarship);
        if (result != 1) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "创建奖学金失败");
        }

        log.info("创建奖学金成功，ID: {}", scholarship.getId());
        return scholarship.getId();
    }

    @Override
    public Scholarship getScholarshipById(Long id) {
        Scholarship scholarship = scholarshipMapper.selectById(id);
        if (scholarship == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "奖学金不存在");
        }
        return scholarship;
    }

    @Override
    public IPage<Scholarship> pageScholarships(ScholarshipQueryDTO queryDTO, int pageNum, int pageSize) {
        // 构建查询条件
        LambdaQueryWrapper<Scholarship> queryWrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(queryDTO.getName())) {
            queryWrapper.like(Scholarship::getName, queryDTO.getName());
        }
        if (queryDTO.getLevel() != null) {
            queryWrapper.eq(Scholarship::getLevel, queryDTO.getLevel());
        }
        if (StringUtils.hasText(queryDTO.getAcademicYear())) {
            queryWrapper.eq(Scholarship::getAcademicYear, queryDTO.getAcademicYear());
        }
        if (StringUtils.hasText(queryDTO.getSemester())) {
            queryWrapper.eq(Scholarship::getSemester, queryDTO.getSemester());
        }
        if (queryDTO.getStatus() != null) {
            queryWrapper.eq(Scholarship::getStatus, queryDTO.getStatus());
        }

        queryWrapper.orderByDesc(Scholarship::getCreateTime);

        // 分页查询
        Page<Scholarship> page = new Page<>(pageNum, pageSize);
        return scholarshipMapper.selectPage(page, queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateScholarship(ScholarshipUpdateDTO updateDTO) {
        // 检查奖学金是否存在
        Scholarship scholarship = getScholarshipById(updateDTO.getId());

        // 参数校验
        if (updateDTO.getAmount() != null && updateDTO.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "奖学金金额必须大于0");
        }
        if (updateDTO.getQuota() != null && updateDTO.getQuota() < 1) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "名额必须大于0");
        }

        // 更新字段
        if (StringUtils.hasText(updateDTO.getName())) {
            scholarship.setName(updateDTO.getName());
        }
        if (updateDTO.getLevel() != null) {
            scholarship.setLevel(updateDTO.getLevel());
        }
        if (updateDTO.getAmount() != null) {
            scholarship.setAmount(updateDTO.getAmount());
        }
        if (StringUtils.hasText(updateDTO.getCriteria())) {
            scholarship.setCriteria(updateDTO.getCriteria());
        }
        if (updateDTO.getGpaRequirement() != null) {
            scholarship.setGpaRequirement(updateDTO.getGpaRequirement());
        }
        if (updateDTO.getEvaluationRequirement() != null) {
            scholarship.setEvaluationRequirement(updateDTO.getEvaluationRequirement());
        }
        if (updateDTO.getQuota() != null) {
            scholarship.setQuota(updateDTO.getQuota());
        }
        if (updateDTO.getApplicationStartTime() != null) {
            scholarship.setApplicationStartTime(updateDTO.getApplicationStartTime());
        }
        if (updateDTO.getApplicationEndTime() != null) {
            scholarship.setApplicationEndTime(updateDTO.getApplicationEndTime());
        }
        if (StringUtils.hasText(updateDTO.getRemark())) {
            scholarship.setRemark(updateDTO.getRemark());
        }

        // 更新数据库
        int result = scholarshipMapper.updateById(scholarship);
        if (result != 1) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "更新奖学金失败");
        }

        log.info("更新奖学金成功，ID: {}", scholarship.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void enableScholarship(Long id) {
        Scholarship scholarship = getScholarshipById(id);
        scholarship.setStatus(ScholarshipStatus.ENABLED);

        int result = scholarshipMapper.updateById(scholarship);
        if (result != 1) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "启用奖学金失败");
        }

        log.info("启用奖学金成功，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disableScholarship(Long id) {
        Scholarship scholarship = getScholarshipById(id);
        scholarship.setStatus(ScholarshipStatus.DISABLED);

        int result = scholarshipMapper.updateById(scholarship);
        if (result != 1) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "禁用奖学金失败");
        }

        log.info("禁用奖学金成功，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteScholarship(Long id) {
        Scholarship scholarship = getScholarshipById(id);

        // 检查是否有学生已申请
        if (scholarship.getUsedQuota() != null && scholarship.getUsedQuota() > 0) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "已有学生申请的奖学金不允许删除");
        }

        int result = scholarshipMapper.deleteById(id);
        if (result != 1) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "删除奖学金失败");
        }

        log.info("删除奖学金成功，ID: {}", id);
    }

    @Override
    public List<Scholarship> listEnabledScholarships(String academicYear, String semester) {
        LambdaQueryWrapper<Scholarship> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Scholarship::getStatus, ScholarshipStatus.ENABLED);

        if (StringUtils.hasText(academicYear)) {
            queryWrapper.eq(Scholarship::getAcademicYear, academicYear);
        }
        if (StringUtils.hasText(semester)) {
            queryWrapper.eq(Scholarship::getSemester, semester);
        }

        queryWrapper.orderByDesc(Scholarship::getCreateTime);

        return scholarshipMapper.selectList(queryWrapper);
    }

    @Override
    public boolean isScholarshipApplicable(Scholarship scholarship) {
        if (scholarship == null) {
            return false;
        }

        // 检查状态
        if (scholarship.getStatus() != ScholarshipStatus.ENABLED) {
            return false;
        }

        // 检查申请时间
        LocalDateTime now = LocalDateTime.now();
        if (scholarship.getApplicationStartTime() != null
                && now.isBefore(scholarship.getApplicationStartTime())) {
            return false;
        }
        if (scholarship.getApplicationEndTime() != null
                && now.isAfter(scholarship.getApplicationEndTime())) {
            return false;
        }

        // 检查名额
        if (scholarship.getUsedQuota() != null
                && scholarship.getQuota() != null
                && scholarship.getUsedQuota() >= scholarship.getQuota()) {
            return false;
        }

        return true;
    }

    /**
     * 验证创建DTO
     */
    private void validateCreateDTO(ScholarshipCreateDTO createDTO) {
        if (!StringUtils.hasText(createDTO.getName())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "奖学金名称不能为空");
        }
        if (createDTO.getAmount() == null || createDTO.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "奖学金金额必须大于0");
        }
        if (createDTO.getQuota() == null || createDTO.getQuota() < 1) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "名额必须大于0");
        }
        if (createDTO.getApplicationStartTime() != null
                && createDTO.getApplicationEndTime() != null
                && createDTO.getApplicationStartTime().isAfter(createDTO.getApplicationEndTime())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "申请开始时间不能晚于结束时间");
        }
    }
}
