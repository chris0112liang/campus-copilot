package com.smartcampus.common.model.dto.request;

import lombok.Data;

/**
 * 分页查询DTO
 *
 * 艹，这个基础DTO用于所有分页查询请求
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
public class PageQuery {

    /**
     * 页码（从1开始）
     */
    private Integer pageNum = 1;

    /**
     * 每页数量
     */
    private Integer pageSize = 10;
}
