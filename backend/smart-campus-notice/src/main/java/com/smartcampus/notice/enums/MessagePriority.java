package com.smartcampus.notice.enums;

import lombok.Getter;

/**
 * 消息优先级枚举
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Getter
public enum MessagePriority {
    
    /**
     * 紧急消息（最高优先级）
     * <p>如：系统故障通知、安全警报</p>
     */
    URGENT(4, "紧急"),
    
    /**
     * 高优先级消息
     * <p>如：考试通知、缴费提醒</p>
     */
    HIGH(3, "高"),
    
    /**
     * 中等优先级消息（默认）
     * <p>如：课程通知、成绩发布</p>
     */
    MEDIUM(2, "中"),
    
    /**
     * 低优先级消息
     * <p>如：活动推荐、图书推荐</p>
     */
    LOW(1, "低");

    /**
     * 优先级权重（数值越大优先级越高）
     */
    private final int weight;

    /**
     * 优先级描述
     */
    private final String description;

    /**
     * 构造函数
     */
    MessagePriority(int weight, String description) {
        this.weight = weight;
        this.description = description;
    }
}
