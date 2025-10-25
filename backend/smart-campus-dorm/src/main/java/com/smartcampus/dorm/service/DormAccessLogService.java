package com.smartcampus.dorm.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.dorm.dto.AccessLogDTO;
import com.smartcampus.dorm.entity.DormAccessLog;
import com.smartcampus.dorm.vo.DormAccessLogVO;

import java.time.LocalDateTime;

/**
 * 宿舍门禁记录Service接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供宿舍门禁记录管理的业务逻辑,包括门禁记录查询、统计分析等
 */
public interface DormAccessLogService extends IService<DormAccessLog> {

    /**
     * 新增门禁记录
     *
     * @param dto 门禁记录DTO,包含用户信息、楼栋房间、进出类型、验证结果等,不能为null
     * @return 新增门禁记录的ID
     */
    Long add(AccessLogDTO dto);

    /**
     * 分页查询门禁记录
     *
     * @param current 当前页码,必须≥1
     * @param size 每页大小,必须≥1
     * @param userId 用户ID（可选）
     * @param buildingId 楼栋ID（可选）
     * @param accessType 进出类型（可选,1-进入,2-离开）
     * @param accessResult 验证结果（可选,1-成功,2-失败）
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @return 门禁记录VO分页对象
     */
    Page<DormAccessLogVO> page(Long current, Long size, Long userId, Long buildingId,
                                Integer accessType, Integer accessResult,
                                LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 查询用户今日进出记录
     *
     * @param userId 用户ID,不能为null
     * @return 今日进出记录列表
     */
    java.util.List<DormAccessLogVO> getTodayAccessLogs(Long userId);

    /**
     * 统计楼栋今日进出人数
     *
     * @param buildingId 楼栋ID,不能为null
     * @return 包含进入人数和离开人数的Map对象
     */
    java.util.Map<String, Long> countTodayAccess(Long buildingId);
}
