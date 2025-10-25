package com.smartcampus.edu.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.edu.entity.ClassroomReservation;
import com.smartcampus.edu.vo.ClassroomReservationVO;

import java.time.LocalDate;
import java.util.List;

/**
 * 教室预约服务接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 教室预约业务逻辑接口
 */
public interface ClassroomReservationService {

    /**
     * 创建预约申请
     *
     * @param reservation 预约信息
     * @param applyBy 申请人ID
     * @return 预约ID
     */
    Long createReservation(ClassroomReservation reservation, Long applyBy);

    /**
     * 取消预约
     *
     * @param id 预约ID
     * @param userId 操作人ID
     */
    void cancelReservation(Long id, Long userId);

    /**
     * 审批预约
     *
     * @param id 预约ID
     * @param approved 是否通过
     * @param approveBy 审批人ID
     * @param approveRemark 审批意见
     */
    void approveReservation(Long id, Boolean approved, Long approveBy, String approveRemark);

    /**
     * 完成预约（使用后填写反馈）
     *
     * @param id 预约ID
     * @param feedback 使用反馈
     */
    void completeReservation(Long id, String feedback);

    /**
     * 分页查询预约记录
     *
     * @param page 分页参数
     * @param classroomId 教室ID（可选）
     * @param status 状态（可选）
     * @param applyBy 申请人ID（可选）
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @return 预约分页结果
     */
    Page<ClassroomReservationVO> getReservationPage(
            Page<ClassroomReservation> page,
            Long classroomId,
            Integer status,
            Long applyBy,
            LocalDate startDate,
            LocalDate endDate
    );

    /**
     * 根据ID查询预约详情
     *
     * @param id 预约ID
     * @return 预约详情
     */
    ClassroomReservationVO getReservationById(Long id);

    /**
     * 查询我的预约记录
     *
     * @param userId 用户ID
     * @param status 状态（可选）
     * @return 预约列表
     */
    List<ClassroomReservationVO> getMyReservations(Long userId, Integer status);

    /**
     * 查询待审批的预约列表
     *
     * @return 待审批预约列表
     */
    List<ClassroomReservationVO> getPendingReservations();

    /**
     * 检查预约冲突
     *
     * @param classroomId 教室ID
     * @param reservationDate 预约日期
     * @param periodStart 开始节次
     * @param periodEnd 结束节次
     * @param excludeId 排除的预约ID（用于更新时）
     * @return 是否存在冲突
     */
    boolean checkReservationConflict(
            Long classroomId,
            LocalDate reservationDate,
            Integer periodStart,
            Integer periodEnd,
            Long excludeId
    );

    /**
     * 查询教室在指定日期的已预约时段
     *
     * @param classroomId 教室ID
     * @param reservationDate 预约日期
     * @return 已预约的时段列表
     */
    List<ClassroomReservation> getReservedPeriods(Long classroomId, LocalDate reservationDate);

    /**
     * 删除预约记录
     *
     * @param id 预约ID
     */
    void deleteReservation(Long id);
}
