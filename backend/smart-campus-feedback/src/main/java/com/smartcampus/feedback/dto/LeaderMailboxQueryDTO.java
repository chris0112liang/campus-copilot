package com.smartcampus.feedback.dto;

import lombok.Data;

/**
 * 领导信箱查询DTO
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Data
public class LeaderMailboxQueryDTO {

    /** 页码 */
    private Integer pageNum = 1;

    /** 每页大小 */
    private Integer pageSize = 10;

    /** 类别 */
    private String category;

    /** 状态 */
    private String status;

    /** 关键词（标题/内容） */
    private String keyword;
}
