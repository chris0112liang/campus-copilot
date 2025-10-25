package com.smartcampus.feedback.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 领导信箱VO
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Data
public class LeaderMailboxVO {

    private Long id;

    /** 查询码 */
    private String queryCode;

    /** 标题 */
    private String title;

    /** 内容 */
    private String content;

    /** 类别 */
    private String category;

    /** 提交人姓名（匿名则为null） */
    private String submitterName;

    /** 联系方式（匿名则为null） */
    private String submitterContact;

    /** 是否匿名 */
    private Boolean isAnonymous;

    /** 状态 */
    private String status;

    /** 回复内容 */
    private String replyContent;

    /** 回复时间 */
    private LocalDateTime replyAt;

    /** 满意度评分 */
    private Integer satisfactionScore;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
