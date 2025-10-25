package com.smartcampus.dorm.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 访客黑名单VO
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 返回给前端的黑名单数据，包含完整的黑名单信息
 */
@Data
public class DormVisitorBlacklistVO {

    /**
     * 黑名单ID
     */
    private Long id;

    /**
     * 身份证号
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
     * 拉黑原因
     */
    private String blacklistReason;

    /**
     * 黑名单状态（1-启用，2-禁用）
     */
    private Integer blacklistStatus;

    /**
     * 黑名单状态文本（用于前端显示）
     */
    private String blacklistStatusText;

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

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
