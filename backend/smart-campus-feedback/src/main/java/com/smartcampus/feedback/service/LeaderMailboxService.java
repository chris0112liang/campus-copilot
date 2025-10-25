package com.smartcampus.feedback.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.feedback.dto.LeaderMailboxSubmitDTO;
import com.smartcampus.feedback.entity.LeaderMailbox;
import com.smartcampus.feedback.vo.LeaderMailboxVO;

/**
 * 领导信箱Service接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface LeaderMailboxService {

    /**
     * 提交领导信箱
     *
     * @param dto 提交请求
     * @param ipAddress IP地址
     * @return 查询码
     */
    String submit(LeaderMailboxSubmitDTO dto, String ipAddress);

    /**
     * 根据查询码查询（无需登录）
     *
     * @param queryCode 查询码
     * @return 领导信箱VO
     */
    LeaderMailboxVO queryByCode(String queryCode);

    /**
     * 分页查询（管理员）
     *
     * @param page 分页参数
     * @param status 状态
     * @param category 类别
     * @return 分页结果
     */
    Page<LeaderMailboxVO> page(Page<LeaderMailbox> page, String status, String category);

    /**
     * 分配处理
     *
     * @param id 领导信箱ID
     * @param deptId 部门ID
     * @param userId 用户ID
     */
    void assign(Long id, Long deptId, Long userId);

    /**
     * 回复
     *
     * @param id 领导信箱ID
     * @param replyContent 回复内容
     * @param operatorId 操作人ID
     */
    void reply(Long id, String replyContent, Long operatorId);

    /**
     * 满意度评价
     *
     * @param queryCode 查询码
     * @param score 评分（1-5分）
     */
    void rate(String queryCode, Integer score);

    /**
     * 关闭
     *
     * @param id 领导信箱ID
     * @param operatorId 操作人ID
     */
    void close(Long id, Long operatorId);

    /**
     * 统计数量
     *
     * @param status 状态
     * @return 数量
     */
    Long countByStatus(String status);

    /**
     * 获取平均评分
     *
     * @param category 类别（可选）
     * @return 平均评分
     */
    Double getAvgRating(String category);

    /**
     * 获取超时列表（超过48小时未处理）
     *
     * @param hours 超时小时数（默认48小时）
     * @return 超时列表
     */
    Page<LeaderMailboxVO> getTimeoutList(Page<LeaderMailbox> page, Integer hours);
}
