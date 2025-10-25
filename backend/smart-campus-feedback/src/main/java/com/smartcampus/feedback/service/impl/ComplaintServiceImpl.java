package com.smartcampus.feedback.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.feedback.dto.ComplaintSubmitDTO;
import com.smartcampus.feedback.entity.Complaint;
import com.smartcampus.feedback.mapper.ComplaintMapper;
import com.smartcampus.feedback.service.ComplaintService;
import com.smartcampus.feedback.vo.ComplaintVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 投诉建议Service实现类
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ComplaintServiceImpl implements ComplaintService {

    private final ComplaintMapper complaintMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String submit(ComplaintSubmitDTO dto, String ipAddress) {
        // 生成16位查询码
        String queryCode = generateQueryCode();

        Complaint complaint = new Complaint();
        complaint.setQueryCode(queryCode);
        complaint.setType(dto.getType());
        complaint.setCategory(dto.getCategory());
        complaint.setTitle(dto.getTitle());
        complaint.setContent(dto.getContent());
        complaint.setIsAnonymous(dto.getIsAnonymous());
        complaint.setStatus("待处理");
        complaint.setIpAddress(ipAddress);

        // 如果不是匿名，保存提交人信息
        if (!dto.getIsAnonymous()) {
            complaint.setSubmitterName(dto.getSubmitterName());
            complaint.setSubmitterContact(dto.getSubmitterContact());
        }

        complaintMapper.insert(complaint);

        log.info("投诉建议提交成功，类型: {}, 查询码: {}", dto.getType(), queryCode);
        return queryCode;
    }

    @Override
    public ComplaintVO queryByCode(String queryCode) {
        Complaint complaint = complaintMapper.selectOne(
                new LambdaQueryWrapper<Complaint>()
                        .eq(Complaint::getQueryCode, queryCode)
        );

        if (complaint == null) {
            throw new BusinessException("查询码不存在或已失效");
        }

        return convertToVO(complaint);
    }

    @Override
    public Page<ComplaintVO> page(Page<Complaint> page, String type, String status) {
        LambdaQueryWrapper<Complaint> wrapper = new LambdaQueryWrapper<>();

        if (type != null && !type.isEmpty()) {
            wrapper.eq(Complaint::getType, type);
        }

        if (status != null && !status.isEmpty()) {
            wrapper.eq(Complaint::getStatus, status);
        }

        wrapper.orderByDesc(Complaint::getCreateTime);

        Page<Complaint> result = complaintMapper.selectPage(page, wrapper);

        Page<ComplaintVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        List<ComplaintVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        voPage.setRecords(voList);

        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assign(Long id, Long deptId) {
        Complaint complaint = getById(id);

        complaint.setAssignedDeptId(deptId);
        complaint.setStatus("处理中");

        complaintMapper.updateById(complaint);
        log.info("投诉建议[{}]已分配给部门[{}]", id, deptId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(Long id, String handleResult, Long operatorId) {
        Complaint complaint = getById(id);

        complaint.setHandleResult(handleResult);
        complaint.setStatus("已处理");

        complaintMapper.updateById(complaint);
        log.info("投诉建议[{}]已处理，操作人[{}]", id, operatorId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void close(Long id, Long operatorId) {
        Complaint complaint = getById(id);

        complaint.setStatus("已关闭");
        complaintMapper.updateById(complaint);

        log.info("投诉建议[{}]已关闭，操作人[{}]", id, operatorId);
    }

    @Override
    public Long count(String type, String status) {
        LambdaQueryWrapper<Complaint> wrapper = new LambdaQueryWrapper<>();

        if (type != null && !type.isEmpty()) {
            wrapper.eq(Complaint::getType, type);
        }

        if (status != null && !status.isEmpty()) {
            wrapper.eq(Complaint::getStatus, status);
        }

        return complaintMapper.selectCount(wrapper);
    }

    /**
     * 根据ID获取投诉建议
     */
    private Complaint getById(Long id) {
        Complaint complaint = complaintMapper.selectById(id);
        if (complaint == null) {
            throw new BusinessException("投诉建议不存在");
        }
        return complaint;
    }

    /**
     * 生成16位查询码
     */
    private String generateQueryCode() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }

    @Override
    public Map<String, Long> getCategoryStats(String type) {
        LambdaQueryWrapper<Complaint> wrapper = new LambdaQueryWrapper<>();
        
        if (type != null && !type.isEmpty()) {
            wrapper.eq(Complaint::getType, type);
        }

        List<Complaint> complaints = complaintMapper.selectList(wrapper);

        return complaints.stream()
                .collect(Collectors.groupingBy(
                        Complaint::getCategory,
                        Collectors.counting()
                ));
    }

    @Override
    public Map<String, Long> getTrend(String type, Integer days) {
        if (days == null) {
            days = 7; // 默认7天
        }

        LocalDateTime startDate = LocalDateTime.now().minusDays(days).withHour(0).withMinute(0).withSecond(0);

        LambdaQueryWrapper<Complaint> wrapper = new LambdaQueryWrapper<>();
        
        if (type != null && !type.isEmpty()) {
            wrapper.eq(Complaint::getType, type);
        }
        
        wrapper.ge(Complaint::getCreateTime, startDate);

        List<Complaint> complaints = complaintMapper.selectList(wrapper);

        // 按日期分组统计
        Map<String, Long> trendMap = new LinkedHashMap<>();
        for (int i = days - 1; i >= 0; i--) {
            LocalDateTime date = LocalDateTime.now().minusDays(i);
            String dateStr = date.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            trendMap.put(dateStr, 0L);
        }

        // 填充实际数据
        complaints.stream()
                .collect(Collectors.groupingBy(
                        c -> c.getCreateTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                        Collectors.counting()
                ))
                .forEach(trendMap::put);

        return trendMap;
    }

    /**
     * 转换为VO
     */
    private ComplaintVO convertToVO(Complaint complaint) {
        ComplaintVO vo = new ComplaintVO();
        BeanUtils.copyProperties(complaint, vo);
        return vo;
    }
}
