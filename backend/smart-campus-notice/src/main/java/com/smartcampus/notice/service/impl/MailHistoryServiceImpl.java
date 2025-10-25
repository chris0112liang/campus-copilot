package com.smartcampus.notice.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.notice.dto.MailHistoryQueryDTO;
import com.smartcampus.notice.dto.MailHistorySaveDTO;
import com.smartcampus.notice.entity.MailHistory;
import com.smartcampus.notice.enums.MailStatus;
import com.smartcampus.notice.mapper.MailHistoryMapper;
import com.smartcampus.notice.service.MailHistoryService;
import com.smartcampus.notice.service.MailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 邮件发送历史服务实现类
 *
 * @author BaSui
 * @date 2025-10-11
 * @description 实现邮件发送历史的保存、查询、重发等功能
 */
@Slf4j
@Service
public class MailHistoryServiceImpl extends ServiceImpl<MailHistoryMapper, MailHistory> implements MailHistoryService {

    private final MailHistoryMapper mailHistoryMapper;
    private final MailService mailService;

    // 🔥 构造器注入，结合@Lazy避免循环依赖
    public MailHistoryServiceImpl(MailHistoryMapper mailHistoryMapper, @Lazy MailService mailService) {
        this.mailHistoryMapper = mailHistoryMapper;
        this.mailService = mailService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveMailHistory(MailHistorySaveDTO dto) {
        // DTO转Entity
        MailHistory mailHistory = new MailHistory();
        mailHistory.setSender(dto.getSender());
        mailHistory.setRecipients(String.join(",", dto.getRecipients()));

        // 抄送和密送可能为空
        if (dto.getCc() != null && !dto.getCc().isEmpty()) {
            mailHistory.setCc(String.join(",", dto.getCc()));
        }
        if (dto.getBcc() != null && !dto.getBcc().isEmpty()) {
            mailHistory.setBcc(String.join(",", dto.getBcc()));
        }

        mailHistory.setSubject(dto.getSubject());
        mailHistory.setContent(dto.getContent());
        mailHistory.setStatus(dto.getStatus() != null ? dto.getStatus() : MailStatus.PENDING.name());
        mailHistory.setErrorMessage(dto.getErrorMessage());

        // 保存历史记录
        this.save(mailHistory);

        log.info("保存邮件历史记录成功，ID: {}, 主题: {}, 状态: {}",
                mailHistory.getId(), mailHistory.getSubject(), mailHistory.getStatus());

        return mailHistory.getId();
    }

    @Override
    public PageResult<MailHistory> pageHistory(MailHistoryQueryDTO queryDTO) {
        // 构造分页对象
        Page<MailHistory> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

        // 构造查询条件
        LambdaQueryWrapper<MailHistory> queryWrapper = new LambdaQueryWrapper<>();

        // 发件人模糊查询
        queryWrapper.like(StrUtil.isNotBlank(queryDTO.getSender()),
                MailHistory::getSender, queryDTO.getSender());

        // 收件人模糊查询
        queryWrapper.like(StrUtil.isNotBlank(queryDTO.getRecipients()),
                MailHistory::getRecipients, queryDTO.getRecipients());

        // 邮件主题模糊查询
        queryWrapper.like(StrUtil.isNotBlank(queryDTO.getSubject()),
                MailHistory::getSubject, queryDTO.getSubject());

        // 发送状态精确查询
        queryWrapper.eq(StrUtil.isNotBlank(queryDTO.getStatus()),
                MailHistory::getStatus, queryDTO.getStatus());

        // 日期范围查询（创建时间）
        if (StrUtil.isNotBlank(queryDTO.getStartDate())) {
            queryWrapper.ge(MailHistory::getCreateTime, queryDTO.getStartDate() + " 00:00:00");
        }
        if (StrUtil.isNotBlank(queryDTO.getEndDate())) {
            queryWrapper.le(MailHistory::getCreateTime, queryDTO.getEndDate() + " 23:59:59");
        }

        // 按创建时间倒序排序（最新的在前面）
        queryWrapper.orderByDesc(MailHistory::getCreateTime);

        // 执行分页查询
        Page<MailHistory> resultPage = this.page(page, queryWrapper);

        // 转换为PageResult
        return PageResult.of(resultPage.getRecords(), resultPage.getTotal());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean resendMail(Long id) {
        // 1. 查询邮件历史记录
        MailHistory mailHistory = this.getById(id);
        if (mailHistory == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "邮件历史记录不存在");
        }

        log.info("开始重发邮件，历史记录ID: {}, 主题: {}", id, mailHistory.getSubject());

        try {
            // 2. 更新状态为SENDING
            mailHistoryMapper.updateMailStatus(id, MailStatus.SENDING.name());

            // 3. 解析收件人列表
            List<String> recipients = new ArrayList<>();
            if (StrUtil.isNotBlank(mailHistory.getRecipients())) {
                recipients.addAll(List.of(mailHistory.getRecipients().split(",")));
            }

            // 4. 调用MailService重新发送邮件（传List不是数组）
            mailService.sendHtmlMail(
                    recipients,
                    mailHistory.getSubject(),
                    mailHistory.getContent()
            );

            // 5. 更新状态为SENT
            mailHistoryMapper.updateMailSent(id, MailStatus.SENT.name(), LocalDateTime.now());

            log.info("重发邮件成功，历史记录ID: {}", id);
            return true;

        } catch (Exception e) {
            // 6. 发送失败，更新状态为FAILED
            mailHistoryMapper.updateMailFailed(id, MailStatus.FAILED.name(), e.getMessage());

            log.error("重发邮件失败，历史记录ID: {}, 错误: {}", id, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public MailHistory getHistoryById(Long id) {
        MailHistory mailHistory = this.getById(id);
        if (mailHistory == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "邮件历史记录不存在");
        }
        return mailHistory;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchSendAndSave(List<MailHistorySaveDTO> dtoList) {
        if (dtoList == null || dtoList.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "邮件列表不能为空");
        }

        int successCount = 0;

        for (MailHistorySaveDTO dto : dtoList) {
            try {
                // 1. 保存历史记录（状态为SENDING）
                dto.setStatus(MailStatus.SENDING.name());
                Long historyId = this.saveMailHistory(dto);

                // 2. 发送邮件（传List不是数组）
                mailService.sendHtmlMail(
                        dto.getRecipients(),
                        dto.getSubject(),
                        dto.getContent()
                );

                // 3. 更新状态为SENT
                mailHistoryMapper.updateMailSent(historyId, MailStatus.SENT.name(), LocalDateTime.now());

                successCount++;
                log.info("批量发送邮件成功，主题: {}", dto.getSubject());

            } catch (Exception e) {
                // 4. 发送失败，更新状态为FAILED
                log.error("批量发送邮件失败，主题: {}, 错误: {}", dto.getSubject(), e.getMessage(), e);
                // 继续发送下一封邮件（不中断循环）
            }
        }

        log.info("批量发送邮件完成，总数: {}, 成功: {}", dtoList.size(), successCount);
        return successCount;
    }
}
