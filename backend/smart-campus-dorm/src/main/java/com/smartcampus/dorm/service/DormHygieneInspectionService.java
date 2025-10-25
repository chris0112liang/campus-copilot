package com.smartcampus.dorm.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.dorm.entity.DormHygieneInspection;

import java.time.LocalDate;
import java.util.List;

/**
 * 宿舍卫生检查服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface DormHygieneInspectionService {

    /**
     * 创建卫生检查记录
     *
     * @param inspection 检查记录
     * @return 是否成功
     */
    boolean createInspection(DormHygieneInspection inspection);

    /**
     * 更新整改状态
     *
     * @param id 记录ID
     * @param status 整改状态
     * @param note 整改说明
     * @return 是否成功
     */
    boolean updateRectificationStatus(Long id, Integer status, String note);

    /**
     * 查询房间的卫生检查记录
     *
     * @param roomId 房间ID
     * @return 检查记录列表
     */
    List<DormHygieneInspection> getRoomInspections(Long roomId);

    /**
     * 查询待整改记录
     *
     * @param page 分页对象
     * @return 分页结果
     */
    Page<DormHygieneInspection> getPendingRectifications(Page<DormHygieneInspection> page);

    /**
     * 查询日期范围内的检查记录
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 检查记录列表
     */
    List<DormHygieneInspection> getInspectionsByDateRange(LocalDate startDate, LocalDate endDate);

    /**
     * 计算房间平均分数
     *
     * @param roomId 房间ID
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @return 平均分数
     */
    double calculateAverageScore(Long roomId, LocalDate startDate, LocalDate endDate);

    /**
     * 获取卫生排名
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param limit 返回数量
     * @return 排名列表
     */
    List<Object> getHygieneRanking(LocalDate startDate, LocalDate endDate, Integer limit);

    /**
     * 删除检查记录
     *
     * @param id 记录ID
     * @return 是否成功
     */
    boolean deleteInspection(Long id);
}
