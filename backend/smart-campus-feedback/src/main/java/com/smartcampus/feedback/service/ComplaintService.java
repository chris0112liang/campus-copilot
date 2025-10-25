package com.smartcampus.feedback.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.feedback.dto.ComplaintSubmitDTO;
import com.smartcampus.feedback.entity.Complaint;
import com.smartcampus.feedback.vo.ComplaintVO;

/**
 * 投诉建议Service接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface ComplaintService {

    /**
     * 提交投诉建议
     *
     * @param dto 提交请求
     * @param ipAddress IP地址
     * @return 查询码
     */
    String submit(ComplaintSubmitDTO dto, String ipAddress);

    /**
     * 根据查询码查询（无需登录）
     *
     * @param queryCode 查询码
     * @return 投诉建议VO
     */
    ComplaintVO queryByCode(String queryCode);

    /**
     * 分页查询（管理员）
     *
     * @param page 分页参数
     * @param type 类型（投诉/建议）
     * @param status 状态
     * @return 分页结果
     */
    Page<ComplaintVO> page(Page<Complaint> page, String type, String status);

    /**
     * 分配处理
     *
     * @param id 投诉建议ID
     * @param deptId 部门ID
     */
    void assign(Long id, Long deptId);

    /**
     * 处理完成
     *
     * @param id 投诉建议ID
     * @param handleResult 处理结果
     * @param operatorId 操作人ID
     */
    void handle(Long id, String handleResult, Long operatorId);

    /**
     * 关闭
     *
     * @param id 投诉建议ID
     * @param operatorId 操作人ID
     */
    void close(Long id, Long operatorId);

    /**
     * 统计数量
     *
     * @param type 类型（投诉/建议）
     * @param status 状态
     * @return 数量
     */
    Long count(String type, String status);

    /**
     * 类别统计
     *
     * @param type 类型（投诉/建议）
     * @return 类别统计数据 {category: count}
     */
    java.util.Map<String, Long> getCategoryStats(String type);

    /**
     * 趋势分析（按天统计）
     *
     * @param type 类型（投诉/建议）
     * @param days 天数（默认7天）
     * @return 趋势数据 {date: count}
     */
    java.util.Map<String, Long> getTrend(String type, Integer days);
}
