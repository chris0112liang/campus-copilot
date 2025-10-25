package com.smartcampus.notice.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 邮箱配置更新DTO
 *
 * @author BaSui
 * @date 2025-10-16
 */
@Data
public class MailConfigUpdateDTO {

    /**
     * 配置ID
     */
    @NotNull(message = "配置ID不能为空")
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
     * 发件人邮箱密码/授权码
     */
    private String password;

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
     * 备注说明
     */
    private String remark;
}
