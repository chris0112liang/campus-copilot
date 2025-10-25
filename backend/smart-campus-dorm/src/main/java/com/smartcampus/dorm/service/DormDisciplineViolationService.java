package com.smartcampus.dorm.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.dorm.entity.DormDisciplineViolation;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 宿舍违纪记录服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface DormDisciplineViolationService {

    /**
     * 创建违纪记录
     *
     * @param violation 违纪记录
     * @return 是否成功
     */
    boolean createViolation(DormDisciplineViolation violation);

    /**
     * 更新处理状态
     *
     * @param id 记录ID
     * @param status 处理状态
     * @param handleNote 处理说明
     * @param handlerId 处理人ID
     * @param handlerName 处理人姓名
     * @return 是否成功
     */
    boolean updateHandleStatus(Long id, Integer status, String handleNote, Long handlerId, String handlerName);

    /**
     * 查询学生违纪记录
     *
     * @param studentId 学生ID
     * @return 违纪记录列表
     */
    List<DormDisciplineViolation> getStudentViolations(Long studentId);

    /**
     * 查询房间违纪记录
     *
     * @param roomId 房间ID
     * @return 违纪记录列表
     */
    List<DormDisciplineViolation> getRoomViolations(Long roomId);

    /**
     * 按类型查询违纪记录
     *
     * @param page 分页对象
     * @param type 违纪类型
     * @return 分页结果
     */
    Page<DormDisciplineViolation> getViolationsByType(Page<DormDisciplineViolation> page, Integer type);

    /**
     * 查询待处理违纪记录
     *
     * @param page 分页对象
     * @return 分页结果
     */
    Page<DormDisciplineViolation> getPendingViolations(Page<DormDisciplineViolation> page);

    /**
     * 统计学生违纪次数
     *
     * @param studentId 学生ID
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @return 违纪次数
     */
    int countStudentViolations(Long studentId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 查询高频违纪学生
     *
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @param limit 返回数量
     * @return 学生列表
     */
    List<Object> getFrequentViolators(LocalDateTime startTime, LocalDateTime endTime, Integer limit);

    /**
     * 删除违纪记录
     *
     * @param id 记录ID
     * @return 是否成功
     */
    boolean deleteViolation(Long id);
}
