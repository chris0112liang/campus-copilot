package com.smartcampus.feedback.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.feedback.dto.SupervisionReportSubmitDTO;
import com.smartcampus.feedback.entity.SupervisionReport;
import com.smartcampus.feedback.mapper.SupervisionReportMapper;
import com.smartcampus.feedback.service.EncryptionService;
import com.smartcampus.feedback.service.SupervisionReportService;
import com.smartcampus.feedback.vo.SupervisionReportVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 纪检举报Service实现
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SupervisionReportServiceImpl implements SupervisionReportService {

    private final SupervisionReportMapper supervisionReportMapper;
    private final EncryptionService encryptionService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String submit(SupervisionReportSubmitDTO dto, String ipAddress) {
        // 生成16位查询码
        String queryCode = generateQueryCode();

        // 加密举报内容和IP地址
        String encryptedContent = encryptionService.encrypt(dto.getContent());
        String encryptedIp = encryptionService.encrypt(ipAddress);

        SupervisionReport report = new SupervisionReport();
        report.setQueryCode(queryCode);
        report.setContentEncrypted(encryptedContent);
        report.setCategory(dto.getCategory());
        report.setEvidenceUrls(dto.getEvidenceUrls());
        report.setIsAnonymous(dto.getIsAnonymous() != null ? dto.getIsAnonymous() : true);
        report.setStatus("待处理");
        report.setIpAddressEncrypted(encryptedIp);

        supervisionReportMapper.insert(report);

        log.info("纪检举报提交成功，查询码: {}", queryCode);
        return queryCode;
    }

    @Override
    public SupervisionReportVO queryByCode(String queryCode) {
        SupervisionReport report = supervisionReportMapper.selectOne(
                new LambdaQueryWrapper<SupervisionReport>()
                        .eq(SupervisionReport::getQueryCode, queryCode)
        );

        if (report == null) {
            throw new BusinessException("查询码不存在或已失效");
        }

        return convertToVO(report);
    }

    @Override
    public Page<SupervisionReportVO> page(Page<SupervisionReport> page, String status, String category) {
        LambdaQueryWrapper<SupervisionReport> wrapper = new LambdaQueryWrapper<>();

        if (status != null && !status.isEmpty()) {
            wrapper.eq(SupervisionReport::getStatus, status);
        }

        if (category != null && !category.isEmpty()) {
            wrapper.eq(SupervisionReport::getCategory, category);
        }

        wrapper.orderByDesc(SupervisionReport::getCreateTime);

        Page<SupervisionReport> result = supervisionReportMapper.selectPage(page, wrapper);

        Page<SupervisionReportVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        List<SupervisionReportVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        voPage.setRecords(voList);

        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assign(Long id, Long supervisorId) {
        SupervisionReport report = supervisionReportMapper.selectById(id);
        if (report == null) {
            throw new BusinessException("举报记录不存在");
        }

        report.setAssignedSupervisorId(supervisorId);
        report.setStatus("调查中");
        supervisionReportMapper.updateById(report);

        log.info("纪检举报已分配，ID: {}, 监察人员: {}", id, supervisorId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void close(Long id, Long operatorId) {
        SupervisionReport report = supervisionReportMapper.selectById(id);
        if (report == null) {
            throw new BusinessException("举报记录不存在");
        }

        report.setStatus("已关闭");
        supervisionReportMapper.updateById(report);

        log.info("纪检举报已关闭，ID: {}, 操作人: {}", id, operatorId);
    }

    @Override
    public Long count(String status, String category) {
        LambdaQueryWrapper<SupervisionReport> wrapper = new LambdaQueryWrapper<>();

        if (status != null && !status.isEmpty()) {
            wrapper.eq(SupervisionReport::getStatus, status);
        }

        if (category != null && !category.isEmpty()) {
            wrapper.eq(SupervisionReport::getCategory, category);
        }

        return supervisionReportMapper.selectCount(wrapper);
    }

    private SupervisionReportVO convertToVO(SupervisionReport report) {
        SupervisionReportVO vo = new SupervisionReportVO();
        BeanUtils.copyProperties(report, vo);

        // 解密内容（仅纪检人员可见）
        if (report.getContentEncrypted() != null) {
            vo.setContent(encryptionService.decrypt(report.getContentEncrypted()));
        }

        // 不返回加密字段
        vo.setContentEncrypted(null);
        vo.setIpAddressEncrypted(null);

        return vo;
    }

    @Override
    public Map<String, Long> getCategoryStats() {
        List<SupervisionReport> reports = supervisionReportMapper.selectList(null);

        return reports.stream()
                .collect(Collectors.groupingBy(
                        SupervisionReport::getCategory,
                        Collectors.counting()
                ));
    }

    private String generateQueryCode() {
        // 生成SR前缀 + 14位UUID，总长16位
        return "SR" + UUID.randomUUID().toString().replace("-", "").substring(0, 14).toUpperCase();
    }
}
