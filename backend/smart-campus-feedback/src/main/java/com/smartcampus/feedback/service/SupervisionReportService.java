package com.smartcampus.feedback.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.feedback.dto.SupervisionReportSubmitDTO;
import com.smartcampus.feedback.entity.SupervisionReport;
import com.smartcampus.feedback.vo.SupervisionReportVO;

/**
 * 纪检举报Service接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface SupervisionReportService {

    /**
     * 提交纪检举报
     *
     * @param dto 提交请求
     * @param ipAddress IP地址
     * @return 查询码
     */
    String submit(SupervisionReportSubmitDTO dto, String ipAddress);

    /**
     * 根据查询码查询（需要纪检权限）
     *
     * @param queryCode 查询码
     * @return 纪检举报VO（内容已解密）
     */
    SupervisionReportVO queryByCode(String queryCode);

    /**
     * 分页查询（纪检部门管理员）
     *
     * @param page 分页参数
     * @param status 状态
     * @param category 类别
     * @return 分页结果
     */
    Page<SupervisionReportVO> page(Page<SupervisionReport> page, String status, String category);

    /**
     * 分配调查
     *
     * @param id 举报ID
     * @param supervisorId 监察人员ID
     */
    void assign(Long id, Long supervisorId);

    /**
     * 关闭
     *
     * @param id 举报ID
     * @param operatorId 操作人ID
     */
    void close(Long id, Long operatorId);

    /**
     * 统计数量
     *
     * @param status 状态
     * @param category 类别
     * @return 数量
     */
    Long count(String status, String category);

    /**
     * 类别统计
     *
     * @return 类别统计数据 {category: count}
     */
    java.util.Map<String, Long> getCategoryStats();
}
