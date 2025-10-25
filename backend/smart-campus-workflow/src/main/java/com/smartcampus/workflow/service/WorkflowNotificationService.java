package com.smartcampus.workflow.service;

import com.smartcampus.common.infrastructure.sms.SmsService;
import com.smartcampus.common.infrastructure.sms.SmsTemplate;
import com.smartcampus.common.persistence.service.MessageSendService;
import com.smartcampus.notice.service.MailService;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import com.smartcampus.workflow.vo.TaskSlaVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Map;

/**
 * 工作流通知服务
 * 负责发送工作流相关的通知（预警、超时、任务提醒等）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkflowNotificationService {

    private static final String MESSAGE_TYPE_WARNING = "WORKFLOW_WARNING";
    private static final String MESSAGE_TYPE_TIMEOUT = "WORKFLOW_TIMEOUT";
    private static final String MESSAGE_TYPE_ASSIGN = "WORKFLOW_TASK_ASSIGN";
    private static final String MESSAGE_TYPE_COMPLETE = "WORKFLOW_TASK_COMPLETE";

    private final MessageSendService messageSendService;
    private final UserService userService;
    private final SmsService smsService;

    private MailService mailService;

    @Autowired(required = false)
    public void setMailService(MailService mailService) {
        this.mailService = mailService;
    }

    /**
     * 发送预警通知（任务即将超时）
     */
    public void sendWarningNotification(TaskSlaVO taskSla) {
        Long userId = parseUserId(taskSla.getAssigneeId());
        if (userId == null) {
            return;
        }

        User user = userService.getUserById(userId);
        if (user == null) {
            log.warn("发送预警通知失败，用户不存在: {}", taskSla.getAssigneeId());
            return;
        }

        String taskName = safeTaskName(taskSla.getTaskName());
        double elapsed = taskSla.getElapsedHours() != null ? taskSla.getElapsedHours() : 0D;
        double remaining = taskSla.getRemainingHours() != null ? taskSla.getRemainingHours() : 0D;

        String messageContent = String.format(
            "您有一个任务【%s】已处理%.2f小时，剩余%.2f小时，即将超时，请及时处理！",
            taskName, elapsed, remaining);
        messageSendService.sendMessage(userId, "任务预警提醒", messageContent, MESSAGE_TYPE_WARNING);

        sendEmailIfPossible(user, "工作流任务预警", buildWarningEmailContent(taskSla, user));
        sendSmsIfPossible(user, MESSAGE_TYPE_WARNING, Map.of(
            "taskName", taskName,
            "elapsedHours", String.format("%.2f", elapsed),
            "remainingHours", String.format("%.2f", remaining)
        ));

        log.warn("任务预警 - taskId={}, assigneeId={}, elapsedHours={}, remainingHours={}",
            taskSla.getTaskId(), taskSla.getAssigneeId(), elapsed, remaining);
    }

    /**
     * 发送超时通知（任务已超时）
     */
    public void sendTimeoutNotification(TaskSlaVO taskSla) {
        Long userId = parseUserId(taskSla.getAssigneeId());
        if (userId == null) {
            return;
        }

        User user = userService.getUserById(userId);
        if (user == null) {
            log.warn("发送超时通知失败，用户不存在: {}", taskSla.getAssigneeId());
            return;
        }

        String taskName = safeTaskName(taskSla.getTaskName());
        double overtime = taskSla.getOvertimeHours() != null ? taskSla.getOvertimeHours() : 0D;

        String messageContent = String.format(
            "【紧急】您的任务【%s】已超时%.2f小时，请立即处理！",
            taskName, overtime);
        messageSendService.sendMessage(userId, "任务超时提醒", messageContent, MESSAGE_TYPE_TIMEOUT);

        sendEmailIfPossible(user, "【重要】工作流任务超时", buildTimeoutEmailContent(taskSla, user));
        sendSmsIfPossible(user, MESSAGE_TYPE_TIMEOUT, Map.of(
            "taskName", taskName,
            "overtimeHours", String.format("%.2f", overtime)
        ));

        log.error("任务超时 - taskId={}, assigneeId={}, overtimeHours={}",
            taskSla.getTaskId(), taskSla.getAssigneeId(), overtime);
    }

    /**
     * 发送任务分配通知
     */
    public void sendTaskAssignNotification(String taskId, String taskName, String assigneeId) {
        Long userId = parseUserId(assigneeId);
        if (userId == null) {
            return;
        }

        User user = userService.getUserById(userId);
        if (user == null) {
            log.warn("发送任务分配通知失败，用户不存在: {}", assigneeId);
            return;
        }

        String safeTaskName = safeTaskName(taskName);
        String content = String.format("您有一个新的任务【%s】需要处理，请及时登录系统处理。", safeTaskName);
        messageSendService.sendMessage(userId, "新任务待处理", content, MESSAGE_TYPE_ASSIGN);
        sendEmailIfPossible(user, "新任务待处理", buildAssignEmailContent(safeTaskName, taskId, user));

        log.info("任务分配通知已发送: taskId={}, assigneeId={}", taskId, assigneeId);
    }

    /**
     * 发送任务完成通知
     */
    public void sendTaskCompleteNotification(String taskId, String taskName, String initiatorId) {
        Long userId = parseUserId(initiatorId);
        if (userId == null) {
            return;
        }

        User user = userService.getUserById(userId);
        if (user == null) {
            log.warn("发送任务完成通知失败，流程发起人不存在: {}", initiatorId);
            return;
        }

        String safeTaskName = safeTaskName(taskName);
        String content = String.format("您的任务【%s】已完成审批，请登录系统查看结果。", safeTaskName);
        messageSendService.sendMessage(userId, "任务已完成", content, MESSAGE_TYPE_COMPLETE);
        sendEmailIfPossible(user, "任务审批已完成", buildCompleteEmailContent(safeTaskName, taskId, user));

        log.info("任务完成通知已发送: taskId={}, initiatorId={}", taskId, initiatorId);
    }

    private void sendEmailIfPossible(User user, String subject, String htmlContent) {
        if (mailService == null) {
            log.debug("MailService 未配置，跳过邮件发送: userId={}", user.getId());
            return;
        }
        if (!StringUtils.hasText(user.getEmail())) {
            log.debug("用户邮箱为空，跳过邮件发送: userId={}", user.getId());
            return;
        }
        try {
            mailService.sendHtmlMailAsync(user.getEmail(), subject, htmlContent);
        } catch (Exception e) {
            log.error("发送邮件通知失败: userId={}, email={}", user.getId(), user.getEmail(), e);
        }
    }

    private void sendSmsIfPossible(User user, String templateCode, Map<String, String> params) {
        if (!StringUtils.hasText(user.getPhone())) {
            return;
        }
        if (!smsService.validatePhone(user.getPhone())) {
            log.debug("手机号格式不正确，跳过短信通知: phone={}", user.getPhone());
            return;
        }
        SmsTemplate template = SmsTemplate.builder()
            .phone(user.getPhone())
            .templateCode(templateCode)
            .params(params)
            .build();
        try {
            smsService.send(template);
        } catch (Exception e) {
            log.error("发送短信通知失败: phone={}", user.getPhone(), e);
        }
    }

    private Long parseUserId(String userId) {
        if (!StringUtils.hasText(userId)) {
            return null;
        }
        try {
            return Long.parseLong(userId);
        } catch (NumberFormatException ex) {
            log.debug("无法解析用户ID: {}", userId);
            return null;
        }
    }

    private String safeTaskName(String taskName) {
        return StringUtils.hasText(taskName) ? taskName : "未知任务";
    }

    private String safeProcessName(TaskSlaVO taskSla) {
        return StringUtils.hasText(taskSla.getProcessName()) ? taskSla.getProcessName() : "未知流程";
    }

    private String buildWarningEmailContent(TaskSlaVO taskSla, User user) {
        return String.format("""
            <h3>工作流任务预警提醒</h3>
            <p>%s，您好：</p>
            <p>您有一个任务即将超时，请尽快处理。</p>
            <ul>
                <li>任务名称：%s</li>
                <li>所属流程：%s</li>
                <li>已耗时：%.2f 小时</li>
                <li>剩余时长：%.2f 小时</li>
                <li>超时阈值：%d 小时</li>
            </ul>
            <p>请登录系统查看详情并及时处理。</p>
            """,
            StringUtils.hasText(user.getRealName()) ? user.getRealName() : "尊敬的用户",
            safeTaskName(taskSla.getTaskName()),
            safeProcessName(taskSla),
            taskSla.getElapsedHours() != null ? taskSla.getElapsedHours() : 0D,
            taskSla.getRemainingHours() != null ? taskSla.getRemainingHours() : 0D,
            taskSla.getTimeoutHours() != null ? taskSla.getTimeoutHours() : 0);
    }

    private String buildTimeoutEmailContent(TaskSlaVO taskSla, User user) {
        return String.format("""
            <h3>【紧急】工作流任务超时提醒</h3>
            <p>%s，您好：</p>
            <p>您的任务已经超时，请立即处理。</p>
            <ul>
                <li>任务名称：%s</li>
                <li>所属流程：%s</li>
                <li>超时时长：%.2f 小时</li>
                <li>超时阈值：%d 小时</li>
            </ul>
            <p>请立即登录系统处理，避免影响业务流程。</p>
            """,
            StringUtils.hasText(user.getRealName()) ? user.getRealName() : "尊敬的用户",
            safeTaskName(taskSla.getTaskName()),
            safeProcessName(taskSla),
            taskSla.getOvertimeHours() != null ? taskSla.getOvertimeHours() : 0D,
            taskSla.getTimeoutHours() != null ? taskSla.getTimeoutHours() : 0);
    }

    private String buildAssignEmailContent(String taskName, String taskId, User user) {
        return String.format("""
            <h3>新的工作流任务待处理</h3>
            <p>%s，您好：</p>
            <p>系统为您分配了新的审批任务，请及时处理：</p>
            <ul>
                <li>任务名称：%s</li>
                <li>任务标识：%s</li>
            </ul>
            <p>建议尽快登录系统查看详情并处理。</p>
            """,
            StringUtils.hasText(user.getRealName()) ? user.getRealName() : "尊敬的用户",
            taskName,
            taskId);
    }

    private String buildCompleteEmailContent(String taskName, String taskId, User user) {
        return String.format("""
            <h3>工作流任务审批已完成</h3>
            <p>%s，您好：</p>
            <p>您发起的任务已完成审批，请留意审批结果：</p>
            <ul>
                <li>任务名称：%s</li>
                <li>任务标识：%s</li>
            </ul>
            <p>如需查看详情，请登录系统。</p>
            """,
            StringUtils.hasText(user.getRealName()) ? user.getRealName() : "尊敬的用户",
            taskName,
            taskId);
    }
}
