package com.smartcampus.notice.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.FieldFill;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 邮箱配置实体
 * <p>支持多邮箱配置，不同业务场景使用不同的邮箱发送</p>
 *
 * @author BaSui
 * @date 2025-10-16
 */
@Data
@TableName("mail_config")
public class MailConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 配置名称（如：QQ邮箱、Gmail、企业邮箱）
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
     * 发件人显示名称（可选）
     */
    private String fromName;

    /**
     * 场景标识（如：notice通知、finance财务、system系统）
     * 唯一索引，同一场景只能有一个邮箱配置
     */
    private String scenario;

    /**
     * 协议类型（默认smtp）
     */
    private String protocol;

    /**
     * 编码格式（默认UTF-8）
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
     * 是否启用（软删除标识）
     */
    private Boolean enabled;

    /**
     * 备注说明
     */
    private String remark;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 创建人ID
     */
    private Long createBy;

    /**
     * 更新人ID
     */
    private Long updateBy;

    /**
     * 逻辑删除（0=未删除 1=已删除）
     */
    @TableLogic
    private Integer deleted;
}
