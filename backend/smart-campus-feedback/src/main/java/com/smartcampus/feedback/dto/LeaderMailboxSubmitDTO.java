package com.smartcampus.feedback.dto;

import lombok.Data;

/**
 * 领导信箱提交DTO
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Data
public class LeaderMailboxSubmitDTO {

    /** 标题 */
    private String title;

    /** 内容 */
    private String content;

    /** 类别 */
    private String category;

    /** 提交人姓名（可选） */
    private String submitterName;

    /** 联系方式（可选） */
    private String submitterContact;

    /** 是否匿名 */
    private Boolean isAnonymous;

    /** IP地址 */
    private String ipAddress;

    /** 浏览器信息 */
    private String userAgent;
}
