package com.smartcampus.notice.enums;

import lombok.Getter;

/**
 * 通知类型枚举
 *
 * @author BaSui
 * @date 2025-10-16
 */
@Getter
public enum NoticeType {
    
    SYSTEM("系统通知"),
    COURSE("课程通知"),
    EXAM("考试通知"),
    DORM("宿舍通知"),
    FINANCE("财务通知"),
    LIBRARY("图书馆通知"),
    CARD("一卡通通知"),
    ACTIVITY("活动通知");
    
    private final String description;
    
    NoticeType(String description) {
        this.description = description;
    }
}
