package com.smartcampus.notice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 邮箱配置保存DTO
 *
 * @author BaSui
 * @date 2025-10-16
 */
@Data
public class MailConfigSaveDTO {

    /**
     * 配置名称
     */
    @NotBlank(message = "配置名称不能为空")
    private String name;

    /**
     * SMTP服务器地址
     */
    @NotBlank(message = "SMTP服务器地址不能为空")
    private String host;

    /**
     * SMTP端口
     */
    @NotNull(message = "SMTP端口不能为空")
    private Integer port;

    /**
     * 发件人邮箱账号
     */
    @NotBlank(message = "发件人邮箱账号不能为空")
    private String username;

    /**
     * 发件人邮箱密码/授权码
     */
    @NotBlank(message = "邮箱密码不能为空")
    private String password;

    /**
     * 发件人显示名称
     */
    private String fromName;

    /**
     * 场景标识
     */
    @NotBlank(message = "场景标识不能为空")
    private String scenario;

    /**
     * 协议类型
     */
    private String protocol = "smtp";

    /**
     * 编码格式
     */
    private String encoding = "UTF-8";

    /**
     * 是否启用SSL
     */
    private Boolean sslEnabled = false;

    /**
     * 是否启用认证
     */
    private Boolean authEnabled = true;

    /**
     * 连接超时时间（毫秒）
     */
    private Integer connectionTimeout = 5000;

    /**
     * 读取超时时间（毫秒）
     */
    private Integer readTimeout = 3000;

    /**
     * 备注说明
     */
    private String remark;
}
