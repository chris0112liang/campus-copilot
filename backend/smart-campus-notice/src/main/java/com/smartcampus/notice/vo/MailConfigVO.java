package com.smartcampus.notice.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 邮箱配置VO
 *
 * @author BaSui
 * @date 2025-10-16
 */
@Data
public class MailConfigVO {

    /**
     * 配置ID
     */
    private Long id;

    /**
     * 配置名称
     */
    private String name;

    /**
     * SMTP服务器地址
     */
    private String host;

    /**
     * SMTP端口
     */
    private Integer port;

    /**
     * 发件人邮箱账号
     */
    private String username;

    /**
     * 发件人显示名称
     */
    private String fromName;

    /**
     * 场景标识
     */
    private String scenario;

    /**
     * 协议类型
     */
    private String protocol;

    /**
     * 编码格式
     */
    private String encoding;

    /**
     * 是否启用SSL
     */
    private Boolean sslEnabled;

    /**
     * 是否启用认证
     */
    private Boolean authEnabled;

    /**
     * 连接超时时间（毫秒）
     */
    private Integer connectionTimeout;

    /**
     * 读取超时时间（毫秒）
     */
    private Integer readTimeout;

    /**
     * 是否启用
     */
    private Boolean enabled;

    /**
     * 备注说明
     */
    private String remark;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
