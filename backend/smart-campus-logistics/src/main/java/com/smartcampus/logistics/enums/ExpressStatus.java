package com.smartcampus.logistics.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum ExpressStatus {
    
    PENDING("PENDING", "待取件"),
    ARRIVED("ARRIVED", "已到达"),
    PICKED_UP("PICKED_UP", "已取件");
    
    @EnumValue
    private final String code;
    private final String description;
    
    ExpressStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }
}
