package com.smartcampus.finance.service;

import com.smartcampus.finance.entity.StudentFee;

/**
 * 催缴通知服务接口
 *
 * @author BaSui
 * @date 2025-10-10
 */
public interface RemindNotificationService {

    /**
     * 发送催缴通知（站内信）
     *
     * @param fee 学生账单信息
     */
    void sendRemindNotification(StudentFee fee);
}
