package com.smartcampus.auth.gateway.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("gateway_api_permission")
public class ApiPermissionEntity {
    @TableId
    private Long id;
    private String appId;
    private String permission;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Short deleted;
}
