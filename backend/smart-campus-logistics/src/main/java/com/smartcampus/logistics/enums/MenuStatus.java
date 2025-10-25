package com.smartcampus.logistics.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum MenuStatus {
    
    AVAILABLE("AVAILABLE", "可用"),
    UNAVAILABLE("UNAVAILABLE", "不可用");
    
    @EnumValue
    private final String code;
    private final String description;
    
    MenuStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }
}
