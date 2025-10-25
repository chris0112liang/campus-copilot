package com.smartcampus.finance.service.impl;

import com.smartcampus.finance.entity.StudentFee;
import com.smartcampus.finance.service.RemindNotificationService;
import com.smartcampus.notice.entity.Message;
import com.smartcampus.notice.enums.MessageReadStatus;
import com.smartcampus.notice.service.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 催缴通知服务实现类
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RemindNotificationServiceImpl implements RemindNotificationService {

    private final MessageService messageService;

    @Override
    public void sendRemindNotification(StudentFee fee) {
        try {
            // 构建通知内容
            String title = "学费缴纳催缴通知";
            String content = buildNotificationContent(fee);

            // 创建站内消息
            Message message = new Message();
            message.setReceiverId(fee.getStudentId());
            message.setReceiverName(fee.getStudentName());
            message.setTitle(title);
            message.setContent(content);
            message.setMessageType("FEE_REMIND"); // 学费催缴通知类型
            message.setReadStatus(MessageReadStatus.UNREAD.name()); // 未读状态
            message.setPushStatus("SUCCESS"); // 推送成功
            message.setPushChannel("SITE_MESSAGE"); // 站内信渠道
            message.setPushTime(LocalDateTime.now());
            message.setStatus("ACTIVE");
            // createTime和updateTime由MyBatis-Plus自动填充

            // 保存消息
            messageService.save(message);

            log.info("催缴通知已发送给学生 {} ({}), 消息ID: {}",
                     fee.getStudentName(), fee.getStudentNo(), message.getId());
        } catch (Exception e) {
            log.error("发送催缴通知失败，学生: {} ({})", fee.getStudentName(), fee.getStudentNo(), e);
            // 不抛出异常，避免影响催缴记录的保存
        }
    }

    /**
     * 构建催缴通知内容
     *
     * @param fee 学生账单信息
     * @return 通知内容
     */
    private String buildNotificationContent(StudentFee fee) {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        return String.format(
            "亲爱的%s同学：\n\n" +
            "您好！您有一笔学费尚未缴纳，详情如下：\n\n" +
            "【账单信息】\n" +
            "账单编号：%s\n" +
            "学年学期：%s 第%d学期\n" +
            "专业年级：%s %d级\n\n" +
            "【费用明细】\n" +
            "应缴总额：%.2f元\n" +
            "已缴金额：%.2f元\n" +
            "欠费金额：%.2f元\n\n" +
            "【重要提醒】\n" +
            "缴费截止日期：%s\n" +
            "催缴次数：第 %d 次\n\n" +
            "请您尽快缴纳学费，避免影响学业。如有疑问，请联系财务处。\n\n" +
            "智慧校园财务处\n" +
            "%s",
            fee.getStudentName(),
            fee.getBillNo(),
            fee.getAcademicYear(),
            fee.getSemester(),
            fee.getMajorName(),
            fee.getGrade(),
            fee.getTotalAmount(),
            fee.getPaidAmount(),
            fee.getUnpaidAmount(),
            fee.getDueDate() != null ? fee.getDueDate().format(dateFormatter) : "未设置",
            fee.getRemindCount(),
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
        );
    }
}
