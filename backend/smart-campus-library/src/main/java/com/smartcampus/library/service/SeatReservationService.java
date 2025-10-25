package com.smartcampus.library.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.library.dto.SeatReserveDTO;
import com.smartcampus.library.vo.SeatMapVO;
import com.smartcampus.library.vo.SeatReservationVO;
import com.smartcampus.library.vo.SeatStatisticsVO;

import java.util.List;
import java.util.Map;

/**
 * 座位预约服务接口
 *
 * @author BaSui
 * @date 2025-10-12
 */
public interface SeatReservationService {

    /**
     * 获取座位图
     */
    SeatMapVO getSeatMap(Long roomId, String floor);

    /**
     * 预约座位
     */
    Long reserve(SeatReserveDTO reserveDTO);

    /**
     * 签到
     */
    Map<String, Object> checkIn(Long reservationId, String qrCode);

    /**
     * 签退
     */
    Map<String, Object> checkOut(Long reservationId);

    /**
     * 临时离开
     */
    Map<String, Object> temporaryLeave(Long reservationId, Integer minutes);

    /**
     * 取消预约
     */
    void cancelReservation(Long id, String reason);

    /**
     * 获取我的预约
     */
    List<SeatReservationVO> getMyReservations(Long userId, String status);

    /**
     * 获取使用历史
     */
    Page<SeatReservationVO> getSeatHistory(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 获取违约记录
     */
    List<Map<String, Object>> getViolations(Long userId);

    /**
     * 获取黑名单
     */
    Page<Map<String, Object>> getBlacklist(Integer pageNum, Integer pageSize);

    /**
     * 获取统计
     */
    SeatStatisticsVO getStatistics(Long roomId, String date);

    /**
     * 获取阅览室列表
     */
    List<Map<String, Object>> getRooms(String status);

    /**
     * 快速预约
     */
    Long quickReserve(Long userId, Long roomId, String date, String startTime, String endTime);
}
