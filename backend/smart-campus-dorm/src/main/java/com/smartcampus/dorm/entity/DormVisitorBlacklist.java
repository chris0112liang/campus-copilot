package com.smartcampus.dorm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 访客黑名单实体
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 管理宿舍访客黑名单，拦截不受欢迎的访客。支持按身份证号和手机号匹配黑名单，并记录违规次数和拉黑原因。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dorm_visitor_blacklist")
public class DormVisitorBlacklist extends BaseEntity {

    /**
     * 身份证号（唯一标识）
     */
    private String idCard;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 访客姓名
     */
    private String visitorName;

    /**
     * 拉黑原因（如：多次违规、安全隐患）
     */
    private String blacklistReason;

    /**
     * 黑名单状态（1-启用，2-禁用）
     */
    private Integer blacklistStatus;

    /**
     * 拉黑日期
     */
    private LocalDate blacklistDate;

    /**
     * 到期日期（为空表示永久）
     */
    private LocalDate expiryDate;

    /**
     * 最后一次来访时间
     */
    private LocalDateTime lastVisitTime;

    /**
     * 违规次数
     */
    private Integer violationCount;

    /**
     * 备注
     */
    private String remark;
}
