package com.smartcampus.notice.service.impl;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.core.exception.ErrorCode;
import com.smartcampus.notice.dto.MailHistorySaveDTO;
import com.smartcampus.notice.entity.MailConfig;
import com.smartcampus.notice.enums.NoticeType;
import com.smartcampus.notice.factory.MailSenderFactory;
import com.smartcampus.notice.mapper.MailHistoryMapper;
import com.smartcampus.notice.service.MailConfigService;
import com.smartcampus.notice.service.MailService;
import com.smartcampus.notice.service.MailHistoryService;
import com.smartcampus.notice.service.MessageSubscriptionService;
import com.smartcampus.notice.vo.MailConfigVO;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 邮件发送服务实现类
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 支持简单邮件、HTML邮件、带附件邮件，还支持异步发送，性能优越
 */
@Slf4j
@Service
public class MailServiceImpl implements MailService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@" +
        "(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$"
    );

    private final JavaMailSender mailSender;

    // 🔥 改用Setter注入打破循环依赖
    @Lazy
    private MailHistoryService mailHistoryService;

    private final MailHistoryMapper mailHistoryMapper;

    private final MailConfigService mailConfigService;

    private final MailSenderFactory mailSenderFactory;

    private final MessageSubscriptionService subscriptionService;

    // 🔥 构造器注入(除了mailHistoryService)
    public MailServiceImpl(JavaMailSender mailSender,
                          MailHistoryMapper mailHistoryMapper,
                          MailConfigService mailConfigService,
                          MailSenderFactory mailSenderFactory,
                          MessageSubscriptionService subscriptionService) {
        this.mailSender = mailSender;
        this.mailHistoryMapper = mailHistoryMapper;
        this.mailConfigService = mailConfigService;
        this.mailSenderFactory = mailSenderFactory;
        this.subscriptionService = subscriptionService;
    }

    // 🔥 Setter注入MailHistoryService
    @Autowired
    @Lazy
    public void setMailHistoryService(MailHistoryService mailHistoryService) {
        this.mailHistoryService = mailHistoryService;
    }

    /**
     * 发件人邮箱（从配置文件读取）
     */
    @Value("${spring.mail.username:noreply@smartcampus.com}")
    private String from;

    /**
     * 发送简单文本邮件
     *
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param content 邮件内容（纯文本）
     */
    @Override
    public void sendSimpleMail(String to, String subject, String content) {
        // 验证邮箱地址
        validateEmail(to);
        try {
            log.info("开始发送简单邮件，收件人: {}, 主题: {}", to, subject);

            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(content);

            mailSender.send(message);

            log.info("简单邮件发送成功，收件人: {}", to);
        } catch (Exception e) {
            log.error("简单邮件发送失败，收件人: {}, 错误: {}", to, e.getMessage(), e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "邮件发送失败: " + e.getMessage());
        }
    }

    /**
     * 发送简单文本邮件（多个收件人）
     *
     * @param toList 收件人列表
     * @param subject 邮件主题
     * @param content 邮件内容（纯文本）
     */
    @Override
    public void sendSimpleMail(List<String> toList, String subject, String content) {
        // 验证邮箱地址列表
        for (String email : toList) {
            validateEmail(email);
        }
        try {
            log.info("开始批量发送简单邮件，收件人数量: {}, 主题: {}", toList.size(), subject);

            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(toList.toArray(new String[0]));
            message.setSubject(subject);
            message.setText(content);

            mailSender.send(message);

            log.info("批量简单邮件发送成功，收件人数量: {}", toList.size());
        } catch (Exception e) {
            log.error("批量简单邮件发送失败，错误: {}", e.getMessage(), e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "批量邮件发送失败: " + e.getMessage());
        }
    }

    /**
     * 发送HTML邮件
     *
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param htmlContent 邮件内容（HTML格式）
     */
    @Override
    public void sendHtmlMail(String to, String subject, String htmlContent) {
        // 验证邮箱地址
        validateEmail(to);
        try {
            log.info("开始发送HTML邮件，收件人: {}, 主题: {}", to, subject);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true); // true表示HTML格式

            mailSender.send(message);

            log.info("HTML邮件发送成功，收件人: {}", to);
        } catch (Exception e) {
            log.error("HTML邮件发送失败，收件人: {}, 错误: {}", to, e.getMessage(), e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "HTML邮件发送失败: " + e.getMessage());
        }
    }

    /**
     * 发送HTML邮件（多个收件人）
     *
     * @param toList 收件人列表
     * @param subject 邮件主题
     * @param htmlContent 邮件内容（HTML格式）
     */
    @Override
    public void sendHtmlMail(List<String> toList, String subject, String htmlContent) {
        // 验证邮箱地址列表
        for (String email : toList) {
            validateEmail(email);
        }
        try {
            log.info("开始批量发送HTML邮件，收件人数量: {}, 主题: {}", toList.size(), subject);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(from);
            helper.setTo(toList.toArray(new String[0]));
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            mailSender.send(message);

            log.info("批量HTML邮件发送成功，收件人数量: {}", toList.size());
        } catch (Exception e) {
            log.error("批量HTML邮件发送失败，错误: {}", e.getMessage(), e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "批量HTML邮件发送失败: " + e.getMessage());
        }
    }

    /**
     * 发送带附件的邮件
     *
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param content 邮件内容（纯文本）
     * @param attachments 附件列表
     */
    @Override
    public void sendMailWithAttachments(String to, String subject, String content, List<File> attachments) {
        // 验证邮箱地址
        validateEmail(to);
        try {
            log.info("开始发送带附件邮件，收件人: {}, 主题: {}, 附件数量: {}", to, subject, attachments.size());

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, false);

            // 添加附件
            for (File file : attachments) {
                if (file.exists() && file.isFile()) {
                    helper.addAttachment(file.getName(), file);
                    log.debug("添加附件: {}", file.getName());
                } else {
                    log.warn("附件不存在或不是文件: {}", file.getAbsolutePath());
                }
            }

            mailSender.send(message);

            log.info("带附件邮件发送成功，收件人: {}", to);
        } catch (Exception e) {
            log.error("带附件邮件发送失败，收件人: {}, 错误: {}", to, e.getMessage(), e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "带附件邮件发送失败: " + e.getMessage());
        }
    }

    /**
     * 发送带附件的HTML邮件
     *
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param htmlContent 邮件内容（HTML格式）
     * @param attachments 附件列表
     */
    @Override
    public void sendHtmlMailWithAttachments(String to, String subject, String htmlContent, List<File> attachments) {
        // 验证邮箱地址
        validateEmail(to);
        try {
            log.info("开始发送带附件HTML邮件，收件人: {}, 主题: {}, 附件数量: {}", to, subject, attachments.size());

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            // 添加附件
            for (File file : attachments) {
                if (file.exists() && file.isFile()) {
                    helper.addAttachment(file.getName(), file);
                    log.debug("添加附件: {}", file.getName());
                } else {
                    log.warn("附件不存在或不是文件: {}", file.getAbsolutePath());
                }
            }

            mailSender.send(message);

            log.info("带附件HTML邮件发送成功，收件人: {}", to);
        } catch (Exception e) {
            log.error("带附件HTML邮件发送失败，收件人: {}, 错误: {}", to, e.getMessage(), e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "带附件HTML邮件发送失败: " + e.getMessage());
        }
    }

    /**
     * 异步发送简单邮件（不阻塞主线程）
     *
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param content 邮件内容
     */
    @Override
    @Async
    public void sendSimpleMailAsync(String to, String subject, String content) {
        log.info("异步发送简单邮件，收件人: {}, 主题: {}", to, subject);
        sendSimpleMail(to, subject, content);
    }

    /**
     * 异步发送HTML邮件（不阻塞主线程）
     *
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param htmlContent 邮件内容（HTML格式）
     */
    @Override
    @Async
    public void sendHtmlMailAsync(String to, String subject, String htmlContent) {
        log.info("异步发送HTML邮件，收件人: {}, 主题: {}", to, subject);
        sendHtmlMail(to, subject, htmlContent);
    }

    /**
     * 测试邮件配置是否正确
     *
     * @param testEmail 测试邮箱地址
     * @return 测试结果消息
     */
    @Override
    public String testMailConfig(String testEmail) {
        try {
            log.info("开始测试邮件配置，测试邮箱: {}", testEmail);

            String subject = "智慧校园系统 - 邮件配置测试";
            String content = "这是一封测试邮件，用于验证邮件服务配置是否正确。\n\n如果您收到这封邮件，说明邮件服务配置成功！\n\n-- 智慧校园系统";

            sendSimpleMail(testEmail, subject, content);

            String result = "邮件配置测试成功！测试邮件已发送至: " + testEmail;
            log.info(result);
            return result;

        } catch (Exception e) {
            String errorMsg = "邮件配置测试失败: " + e.getMessage();
            log.error(errorMsg, e);
            return errorMsg;
        }
    }

    /**
     * 解析逗号分隔的邮箱地址为数组
     *
     * @param emails 逗号分隔的邮箱地址
     * @return 邮箱地址数组
     */
    private String[] parseEmailAddresses(String emails) {
        if (emails == null || emails.trim().isEmpty()) {
            return null;
        }
        String[] emailArray = emails.split(",");
        // 验证每个邮箱地址
        for (String email : emailArray) {
            validateEmail(email.trim());
        }
        return emailArray;
    }

    /**
     * 验证邮箱地址格式
     *
     * @param email 邮箱地址
     * @throws BusinessException 如果邮箱格式无效
     */
    private void validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "邮箱地址不能为空");
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "邮箱地址格式无效: " + email);
        }
    }

    /**
     * 发送简单文本邮件（支持抄送和密送）
     *
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param content 邮件内容（纯文本）
     * @param cc 抄送人邮箱（可选，多个邮箱用逗号分隔）
     * @param bcc 密送人邮箱（可选，多个邮箱用逗号分隔）
     */
    @Override
    public void sendSimpleMail(String to, String subject, String content, String cc, String bcc) {
        // 验证主收件人邮箱
        validateEmail(to);
        
        // 发送前保存历史记录（状态SENDING）
        Long historyId = saveMailHistorySafely(from, new String[]{to}, cc, bcc, subject, content, "SENDING", null);
        
        try {
            log.info("开始发送简单邮件（含cc/bcc），收件人: {}, cc: {}, bcc: {}, 主题: {}", to, cc, bcc, subject);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, false); // false表示纯文本

            // 处理抄送
            String[] ccArray = parseEmailAddresses(cc);
            if (ccArray != null && ccArray.length > 0) {
                helper.setCc(ccArray);
                log.debug("设置抄送人: {}", (Object) ccArray);
            }

            // 处理密送
            String[] bccArray = parseEmailAddresses(bcc);
            if (bccArray != null && bccArray.length > 0) {
                helper.setBcc(bccArray);
                log.debug("设置密送人: {}", (Object) bccArray);
            }

            mailSender.send(message);

            // 发送成功，更新历史记录状态为SENT
            if (historyId != null) {
                mailHistoryMapper.updateMailSent(historyId, "SENT", java.time.LocalDateTime.now());
            }

            log.info("简单邮件（含cc/bcc）发送成功，收件人: {}", to);
        } catch (Exception e) {
            // 发送失败，更新历史记录状态为FAILED
            if (historyId != null) {
                try {
                    mailHistoryMapper.updateMailFailed(historyId, "FAILED", e.getMessage());
                } catch (Exception ex) {
                    log.error("更新邮件历史记录失败状态失败: {}", ex.getMessage());
                }
            }

            log.error("简单邮件（含cc/bcc）发送失败，收件人: {}, 错误: {}", to, e.getMessage(), e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "邮件发送失败: " + e.getMessage());
        }
    }

    /**
     * 发送HTML邮件（支持抄送和密送）
     *
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param htmlContent 邮件内容（HTML格式）
     * @param cc 抄送人邮箱（可选，多个邮箱用逗号分隔）
     * @param bcc 密送人邮箱（可选，多个邮箱用逗号分隔）
     */
    @Override
    public void sendHtmlMail(String to, String subject, String htmlContent, String cc, String bcc) {
        // 验证主收件人邮箱
        validateEmail(to);
        
        // 发送前保存历史记录（状态SENDING）
        Long historyId = saveMailHistorySafely(from, new String[]{to}, cc, bcc, subject, htmlContent, "SENDING", null);
        
        try {
            log.info("开始发送HTML邮件（含cc/bcc），收件人: {}, cc: {}, bcc: {}, 主题: {}", to, cc, bcc, subject);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true); // true表示HTML格式

            // 处理抄送
            String[] ccArray = parseEmailAddresses(cc);
            if (ccArray != null && ccArray.length > 0) {
                helper.setCc(ccArray);
                log.debug("设置抄送人: {}", (Object) ccArray);
            }

            // 处理密送
            String[] bccArray = parseEmailAddresses(bcc);
            if (bccArray != null && bccArray.length > 0) {
                helper.setBcc(bccArray);
                log.debug("设置密送人: {}", (Object) bccArray);
            }

            mailSender.send(message);

            // 发送成功，更新历史记录状态为SENT
            if (historyId != null) {
                mailHistoryMapper.updateMailSent(historyId, "SENT", java.time.LocalDateTime.now());
            }

            log.info("HTML邮件（含cc/bcc）发送成功，收件人: {}", to);
        } catch (Exception e) {
            // 发送失败，更新历史记录状态为FAILED
            if (historyId != null) {
                try {
                    mailHistoryMapper.updateMailFailed(historyId, "FAILED", e.getMessage());
                } catch (Exception ex) {
                    log.error("更新邮件历史记录失败状态失败: {}", ex.getMessage());
                }
            }

            log.error("HTML邮件（含cc/bcc）发送失败，收件人: {}, 错误: {}", to, e.getMessage(), e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "HTML邮件发送失败: " + e.getMessage());
        }
    }

    /**
     * 异步发送简单邮件（支持抄送和密送，不阻塞主线程）
     *
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param content 邮件内容
     * @param cc 抄送人邮箱（可选，多个邮箱用逗号分隔）
     * @param bcc 密送人邮箱（可选，多个邮箱用逗号分隔）
     */
    @Override
    @Async
    public void sendSimpleMailAsync(String to, String subject, String content, String cc, String bcc) {
        log.info("异步发送简单邮件（含cc/bcc），收件人: {}, 主题: {}", to, subject);
        sendSimpleMail(to, subject, content, cc, bcc);
    }

    /**
     * 异步发送HTML邮件（支持抄送和密送，不阻塞主线程）
     *
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param htmlContent 邮件内容（HTML格式）
     * @param cc 抄送人邮箱（可选，多个邮箱用逗号分隔）
     * @param bcc 密送人邮箱（可选，多个邮箱用逗号分隔）
     */
    @Override
    @Async
    public void sendHtmlMailAsync(String to, String subject, String htmlContent, String cc, String bcc) {
        log.info("异步发送HTML邮件（含cc/bcc），收件人: {}, 主题: {}", to, subject);
        sendHtmlMail(to, subject, htmlContent, cc, bcc);
    }
    /**
     * 安全保存邮件历史记录（避免因历史记录保存失败导致邮件发送失败）
     *
     * @param sender      发件人
     * @param recipients  收件人列表
     * @param cc          抄送人（可选）
     * @param bcc         密送人（可选）
     * @param subject     邮件主题
     * @param content     邮件内容
     * @param status      发送状态
     * @param errorMessage 错误信息（可选）
     * @return 历史记录ID（失败时返回null）
     */
    private Long saveMailHistorySafely(String sender, String[] recipients, String cc, String bcc,
                                       String subject, String content, String status, String errorMessage) {
        try {
            // 构造DTO
            MailHistorySaveDTO dto = new MailHistorySaveDTO();
            dto.setSender(sender);
            dto.setRecipients(java.util.Arrays.asList(recipients));
            
            // 处理cc和bcc（逗号分隔字符串转List）
            if (cc != null && !cc.trim().isEmpty()) {
                dto.setCc(java.util.Arrays.asList(cc.split(",")));
            }
            if (bcc != null && !bcc.trim().isEmpty()) {
                dto.setBcc(java.util.Arrays.asList(bcc.split(",")));
            }
            
            dto.setSubject(subject);
            dto.setContent(content);
            dto.setStatus(status);
            dto.setErrorMessage(errorMessage);

            // 保存历史记录
            Long historyId = mailHistoryService.saveMailHistory(dto);
            log.debug("邮件历史记录保存成功，ID: {}", historyId);
            return historyId;

        } catch (Exception e) {
            // 历史记录保存失败不影响邮件发送，只记录日志
            log.error("邮件历史记录保存失败，主题: {}, 错误: {}", subject, e.getMessage(), e);
            return null;
        }
    }

    // ==================== 多邮箱场景支持实现 ====================

    /**
     * 根据场景发送简单邮件
     *
     * @param scenario 场景标识
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param content 邮件内容
     */
    @Override
    public void sendMailByScenario(String scenario, String to, String subject, String content) {
        log.info("根据场景发送简单邮件，场景: {}, 收件人: {}, 主题: {}", scenario, to, subject);

        // 获取场景对应的邮箱配置
        MailConfig config = mailConfigService.getMailConfigByScenario(scenario);
        if (config == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "场景未配置邮箱: " + scenario);
        }

        // 验证配置是否启用
        if (!config.getEnabled()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "邮箱配置未启用: " + scenario);
        }

        // 获取该配置对应的MailSender
        JavaMailSender sender = mailSenderFactory.getMailSender(config);

        // 验证邮箱地址
        validateEmail(to);

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(config.getUsername());
            message.setTo(to);
            message.setSubject(subject);
            message.setText(content);

            sender.send(message);

            log.info("场景邮件发送成功，场景: {}, 收件人: {}", scenario, to);
        } catch (Exception e) {
            log.error("场景邮件发送失败，场景: {}, 收件人: {}, 错误: {}", scenario, to, e.getMessage(), e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "邮件发送失败: " + e.getMessage());
        }
    }

    /**
     * 根据场景发送HTML邮件
     *
     * @param scenario 场景标识
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param htmlContent HTML邮件内容
     */
    @Override
    public void sendHtmlMailByScenario(String scenario, String to, String subject, String htmlContent) {
        log.info("根据场景发送HTML邮件，场景: {}, 收件人: {}, 主题: {}", scenario, to, subject);

        // 获取场景对应的邮箱配置
        MailConfig config = mailConfigService.getMailConfigByScenario(scenario);
        if (config == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "场景未配置邮箱: " + scenario);
        }

        // 验证配置是否启用
        if (!config.getEnabled()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "邮箱配置未启用: " + scenario);
        }

        // 获取该配置对应的MailSender
        JavaMailSender sender = mailSenderFactory.getMailSender(config);

        // 验证邮箱地址
        validateEmail(to);

        try {
            MimeMessage message = sender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(config.getUsername());
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            sender.send(message);

            log.info("场景HTML邮件发送成功，场景: {}, 收件人: {}", scenario, to);
        } catch (Exception e) {
            log.error("场景HTML邮件发送失败，场景: {}, 收件人: {}, 错误: {}", scenario, to, e.getMessage(), e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "HTML邮件发送失败: " + e.getMessage());
        }
    }

    /**
     * 根据配置ID发送简单邮件
     *
     * @param configId 邮箱配置ID
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param content 邮件内容
     */
    @Override
    public void sendMailByConfigId(Long configId, String to, String subject, String content) {
        log.info("根据配置ID发送简单邮件，配置ID: {}, 收件人: {}, 主题: {}", configId, to, subject);

        // 获取邮箱配置
        MailConfigVO configVO = mailConfigService.getMailConfigById(configId);
        if (configVO == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "邮箱配置不存在，ID: " + configId);
        }

        // 转换为实体（需要完整配置信息）
        MailConfig config = new MailConfig();
        config.setId(configVO.getId());
        config.setHost(configVO.getHost());
        config.setPort(configVO.getPort());
        config.setUsername(configVO.getUsername());
        config.setProtocol(configVO.getProtocol());
        config.setEncoding(configVO.getEncoding());
        config.setSslEnabled(configVO.getSslEnabled());
        config.setAuthEnabled(configVO.getAuthEnabled());
        config.setConnectionTimeout(configVO.getConnectionTimeout());
        config.setReadTimeout(configVO.getReadTimeout());
        config.setEnabled(configVO.getEnabled());

        // 验证配置是否启用
        if (!config.getEnabled()) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "邮箱配置未启用，ID: " + configId);
        }

        // 获取该配置对应的MailSender
        JavaMailSender sender = mailSenderFactory.getMailSender(config);

        // 验证邮箱地址
        validateEmail(to);

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(config.getUsername());
            message.setTo(to);
            message.setSubject(subject);
            message.setText(content);

            sender.send(message);

            log.info("配置ID邮件发送成功，配置ID: {}, 收件人: {}", configId, to);
        } catch (Exception e) {
            log.error("配置ID邮件发送失败，配置ID: {}, 收件人: {}, 错误: {}", configId, to, e.getMessage(), e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "邮件发送失败: " + e.getMessage());
        }
    }

    // ==================== 🔥 新增：支持订阅过滤的方法 ====================

    /**
     * 发送简单文本邮件（支持订阅过滤）
     *
     * @param userId 用户ID（用于订阅检查，可为null表示系统邮件）
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param content 邮件内容（纯文本）
     * @param noticeType 通知类型（用于订阅检查，可为null表示不检查）
     */
    public void sendSimpleMail(Long userId, String to, String subject, String content, NoticeType noticeType) {
        // 🔥 订阅过滤：检查用户是否允许接收邮件
        if (!isAllowedToSendEmail(userId, noticeType)) {
            log.info("用户已关闭邮件订阅，跳过发送，userId={}, noticeType={}", userId, noticeType);
            return;
        }

        // 调用原有方法发送
        sendSimpleMail(to, subject, content);
    }

    /**
     * 发送HTML邮件（支持订阅过滤）
     *
     * @param userId 用户ID
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param htmlContent 邮件内容（HTML格式）
     * @param noticeType 通知类型
     */
    public void sendHtmlMail(Long userId, String to, String subject, String htmlContent, NoticeType noticeType) {
        // 🔥 订阅过滤：检查用户是否允许接收邮件
        if (!isAllowedToSendEmail(userId, noticeType)) {
            log.info("用户已关闭邮件订阅，跳过发送，userId={}, noticeType={}", userId, noticeType);
            return;
        }

        // 调用原有方法发送
        sendHtmlMail(to, subject, htmlContent);
    }

    /**
     * 异步发送简单邮件（支持订阅过滤）
     *
     * @param userId 用户ID
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param content 邮件内容
     * @param noticeType 通知类型
     */
    @Async
    public void sendSimpleMailAsync(Long userId, String to, String subject, String content, NoticeType noticeType) {
        // 🔥 订阅过滤：检查用户是否允许接收邮件
        if (!isAllowedToSendEmail(userId, noticeType)) {
            log.info("用户已关闭邮件订阅，跳过异步发送，userId={}, noticeType={}", userId, noticeType);
            return;
        }

        // 调用原有方法发送
        sendSimpleMailAsync(to, subject, content);
    }

    /**
     * 异步发送HTML邮件（支持订阅过滤）
     *
     * @param userId 用户ID
     * @param to 收件人邮箱
     * @param subject 邮件主题
     * @param htmlContent HTML邮件内容
     * @param noticeType 通知类型
     */
    @Async
    public void sendHtmlMailAsync(Long userId, String to, String subject, String htmlContent, NoticeType noticeType) {
        // 🔥 订阅过滤：检查用户是否允许接收邮件
        if (!isAllowedToSendEmail(userId, noticeType)) {
            log.info("用户已关闭邮件订阅，跳过异步发送，userId={}, noticeType={}", userId, noticeType);
            return;
        }

        // 调用原有方法发送
        sendHtmlMailAsync(to, subject, htmlContent);
    }

    /**
     * 批量发送邮件（支持订阅过滤）
     *
     * @param userIds 用户ID数组
     * @param toEmails 收件人邮箱数组
     * @param subject 邮件主题
     * @param content 邮件内容
     * @param noticeType 通知类型
     * @return 实际发送的邮件数量
     */
    public int sendBatchMail(Long[] userIds, String[] toEmails, String subject, String content, NoticeType noticeType) {
        if (userIds == null || toEmails == null || userIds.length != toEmails.length) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "用户ID数组和邮箱数组长度必须一致");
        }

        int successCount = 0;
        for (int i = 0; i < userIds.length; i++) {
            // 🔥 逐个检查订阅权限
            if (isAllowedToSendEmail(userIds[i], noticeType)) {
                try {
                    sendSimpleMail(toEmails[i], subject, content);
                    successCount++;
                } catch (Exception e) {
                    log.error("批量发送邮件失败，收件人: {}, 错误: {}", toEmails[i], e.getMessage());
                }
            } else {
                log.debug("用户已关闭邮件订阅，跳过发送，userId={}, email={}", userIds[i], toEmails[i]);
            }
        }

        log.info("批量邮件发送完成，目标数: {}, 实际发送: {}", userIds.length, successCount);
        return successCount;
    }

    /**
     * 检查是否允许发送邮件（订阅过滤核心逻辑）
     *
     * @param userId 用户ID
     * @param noticeType 通知类型
     * @return true-允许发送，false-拒绝发送
     */
    private boolean isAllowedToSendEmail(Long userId, NoticeType noticeType) {
        // 1. userId为null，表示系统级邮件，不检查订阅
        if (userId == null) {
            log.debug("系统级邮件，跳过订阅检查");
            return true;
        }

        // 2. noticeType为null，无法判断类型，默认允许发送
        if (noticeType == null) {
            log.debug("通知类型为null，跳过订阅检查");
            return true;
        }

        // 3. 调用订阅服务检查
        try {
            return subscriptionService.isAllowedToSend(userId, noticeType, "email");
        } catch (Exception e) {
            log.error("订阅检查失败，默认允许发送，userId={}, noticeType={}, error={}", 
                    userId, noticeType, e.getMessage());
            // 发生异常时，默认允许发送（避免阻塞业务）
            return true;
        }
    }
}

