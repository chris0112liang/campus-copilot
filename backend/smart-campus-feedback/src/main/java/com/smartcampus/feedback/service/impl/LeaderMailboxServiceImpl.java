package com.smartcampus.feedback.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.feedback.dto.LeaderMailboxSubmitDTO;
import com.smartcampus.feedback.entity.LeaderMailbox;
import com.smartcampus.feedback.mapper.LeaderMailboxMapper;
import com.smartcampus.feedback.service.LeaderMailboxService;
import com.smartcampus.feedback.vo.LeaderMailboxVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 领导信箱Service实现类
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LeaderMailboxServiceImpl implements LeaderMailboxService {

    private final LeaderMailboxMapper leaderMailboxMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String submit(LeaderMailboxSubmitDTO dto, String ipAddress) {
        // 生成16位查询码
        String queryCode = generateQueryCode();

        LeaderMailbox mailbox = new LeaderMailbox();
        mailbox.setQueryCode(queryCode);
        mailbox.setTitle(dto.getTitle());
        mailbox.setContent(dto.getContent());
        mailbox.setCategory(dto.getCategory());
        mailbox.setIsAnonymous(dto.getIsAnonymous());
        mailbox.setStatus("待处理");
        mailbox.setIpAddress(ipAddress);

        // 如果不是匿名，保存提交人信息
        if (!dto.getIsAnonymous()) {
            mailbox.setSubmitterName(dto.getSubmitterName());
            mailbox.setSubmitterContact(dto.getSubmitterContact());
        }

        leaderMailboxMapper.insert(mailbox);

        log.info("领导信箱提交成功，查询码: {}", queryCode);
        return queryCode;
    }

    @Override
    public LeaderMailboxVO queryByCode(String queryCode) {
        LeaderMailbox mailbox = leaderMailboxMapper.selectOne(
                new LambdaQueryWrapper<LeaderMailbox>()
                        .eq(LeaderMailbox::getQueryCode, queryCode)
        );

        if (mailbox == null) {
            throw new BusinessException("查询码不存在或已失效");
        }

        return convertToVO(mailbox);
    }

    @Override
    public Page<LeaderMailboxVO> page(Page<LeaderMailbox> page, String status, String category) {
        LambdaQueryWrapper<LeaderMailbox> wrapper = new LambdaQueryWrapper<>();

        if (status != null && !status.isEmpty()) {
            wrapper.eq(LeaderMailbox::getStatus, status);
        }

        if (category != null && !category.isEmpty()) {
            wrapper.eq(LeaderMailbox::getCategory, category);
        }

        wrapper.orderByDesc(LeaderMailbox::getCreateTime);

        Page<LeaderMailbox> result = leaderMailboxMapper.selectPage(page, wrapper);

        Page<LeaderMailboxVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        List<LeaderMailboxVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        voPage.setRecords(voList);

        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assign(Long id, Long deptId, Long userId) {
        LeaderMailbox mailbox = getById(id);

        mailbox.setAssignedDeptId(deptId);
        mailbox.setAssignedUserId(userId);
        mailbox.setStatus("处理中");

        leaderMailboxMapper.updateById(mailbox);
        log.info("领导信箱[{}]已分配给部门[{}]的用户[{}]", id, deptId, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reply(Long id, String replyContent, Long operatorId) {
        LeaderMailbox mailbox = getById(id);

        mailbox.setReplyContent(replyContent);
        mailbox.setReplyAt(LocalDateTime.now());
        mailbox.setStatus("已回复");

        leaderMailboxMapper.updateById(mailbox);
        log.info("领导信箱[{}]已回复，操作人[{}]", id, operatorId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rate(String queryCode, Integer score) {
        if (score < 1 || score > 5) {
            throw new BusinessException("评分必须在1-5之间");
        }

        LeaderMailbox mailbox = leaderMailboxMapper.selectOne(
                new LambdaQueryWrapper<LeaderMailbox>()
                        .eq(LeaderMailbox::getQueryCode, queryCode)
        );

        if (mailbox == null) {
            throw new BusinessException("查询码不存在或已失效");
        }

        mailbox.setSatisfactionScore(score);
        leaderMailboxMapper.updateById(mailbox);

        log.info("领导信箱[{}]满意度评分: {}", mailbox.getId(), score);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void close(Long id, Long operatorId) {
        LeaderMailbox mailbox = getById(id);

        mailbox.setStatus("已关闭");
        leaderMailboxMapper.updateById(mailbox);

        log.info("领导信箱[{}]已关闭，操作人[{}]", id, operatorId);
    }

    @Override
    public Long countByStatus(String status) {
        return leaderMailboxMapper.selectCount(
                new LambdaQueryWrapper<LeaderMailbox>()
                        .eq(LeaderMailbox::getStatus, status)
        );
    }

    /**
     * 根据ID获取领导信箱
     */
    private LeaderMailbox getById(Long id) {
        LeaderMailbox mailbox = leaderMailboxMapper.selectById(id);
        if (mailbox == null) {
            throw new BusinessException("领导信箱不存在");
        }
        return mailbox;
    }

    /**
     * 生成16位查询码
     */
    private String generateQueryCode() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }

    @Override
    public Double getAvgRating(String category) {
        LambdaQueryWrapper<LeaderMailbox> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNotNull(LeaderMailbox::getSatisfactionScore);
        
        if (category != null && !category.isEmpty()) {
            wrapper.eq(LeaderMailbox::getCategory, category);
        }

        List<LeaderMailbox> mailboxes = leaderMailboxMapper.selectList(wrapper);
        
        if (mailboxes.isEmpty()) {
            return 0.0;
        }

        double sum = mailboxes.stream()
                .mapToInt(LeaderMailbox::getSatisfactionScore)
                .average()
                .orElse(0.0);

        return Math.round(sum * 100.0) / 100.0; // 保留2位小数
    }

    @Override
    public Page<LeaderMailboxVO> getTimeoutList(Page<LeaderMailbox> page, Integer hours) {
        if (hours == null) {
            hours = 48; // 默认48小时
        }

        LocalDateTime timeoutThreshold = LocalDateTime.now().minusHours(hours);

        LambdaQueryWrapper<LeaderMailbox> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(LeaderMailbox::getStatus, "待处理", "处理中")
               .lt(LeaderMailbox::getCreateTime, timeoutThreshold)
               .orderByAsc(LeaderMailbox::getCreateTime);

        Page<LeaderMailbox> result = leaderMailboxMapper.selectPage(page, wrapper);

        Page<LeaderMailboxVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        List<LeaderMailboxVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        voPage.setRecords(voList);

        return voPage;
    }

    /**
     * 转换为VO
     */
    private LeaderMailboxVO convertToVO(LeaderMailbox mailbox) {
        LeaderMailboxVO vo = new LeaderMailboxVO();
        BeanUtils.copyProperties(mailbox, vo);
        return vo;
    }
}
