package com.smartcampus.logistics.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

/**
 * 会议室状态枚举
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Getter
public enum MeetingRoomStatus {
    
    /**
     * 可用
     */
    AVAILABLE("AVAILABLE", "可用"),
    
    /**
     * 维护中
     */
    MAINTENANCE("MAINTENANCE", "维护中"),
    
    /**
     * 已停用
     */
    DISABLED("DISABLED", "已停用");
    
    @EnumValue
    private final String code;
    private final String description;
    
    MeetingRoomStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }
}
