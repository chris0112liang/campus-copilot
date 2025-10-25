package com.smartcampus.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.library.dto.SeatReserveDTO;
import com.smartcampus.library.entity.ReadingRoom;
import com.smartcampus.library.entity.Seat;
import com.smartcampus.library.entity.SeatReservation;
import com.smartcampus.library.mapper.ReadingRoomMapper;
import com.smartcampus.library.mapper.SeatMapper;
import com.smartcampus.library.mapper.SeatReservationMapper;
import com.smartcampus.library.service.SeatReservationService;
import com.smartcampus.library.vo.SeatMapVO;
import com.smartcampus.library.vo.SeatReservationVO;
import com.smartcampus.library.vo.SeatStatisticsVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 座位预约服务实现（轻量化版本）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SeatReservationServiceImpl implements SeatReservationService {

    private final SeatReservationMapper reservationMapper;
    private final SeatMapper seatMapper;
    private final ReadingRoomMapper readingRoomMapper;

    /**
     * 实时座位图
     */
    @Override
    public SeatMapVO getSeatMap(Long roomId, String floor) {
        LambdaQueryWrapper<Seat> wrapper = new LambdaQueryWrapper<>();
        if (roomId != null) {
            wrapper.eq(Seat::getRoomId, roomId);
        }
        if (StringUtils.hasText(floor)) {
            wrapper.eq(Seat::getFloor, floor);
        }
        List<Seat> seats = seatMapper.selectList(wrapper);
        SeatMapVO vo = new SeatMapVO();
        if (CollectionUtils.isEmpty(seats)) {
            vo.setSeats(Collections.emptyList());
            vo.setTotalSeats(0);
            vo.setAvailableSeats(0);
            vo.setReservedSeats(0);
            vo.setOccupiedSeats(0);
            vo.setRoomId(roomId);
            vo.setFloor(floor);
            return vo;
        }

        Seat sample = seats.get(0);
        vo.setRoomId(roomId != null ? roomId : sample.getRoomId());
        vo.setRoomName(sample.getRoomName());
        vo.setFloor(sample.getFloor());
        vo.setTotalSeats(seats.size());
        vo.setAvailableSeats((int) seats.stream().filter(seat -> "AVAILABLE".equals(seat.getStatus())).count());
        vo.setReservedSeats((int) seats.stream().filter(seat -> "RESERVED".equals(seat.getStatus())).count());
        vo.setOccupiedSeats((int) seats.stream().filter(seat -> "OCCUPIED".equals(seat.getStatus())).count());

        List<SeatMapVO.SeatInfo> seatInfos = new ArrayList<>();
        for (Seat seat : seats) {
            SeatMapVO.SeatInfo info = new SeatMapVO.SeatInfo();
            info.setSeatId(seat.getId());
            info.setSeatNumber(seat.getSeatNo());
            info.setStatus(seat.getStatus());
            info.setPositionX(seat.getPositionX());
            info.setPositionY(seat.getPositionY());
            info.setSeatType(seat.getSeatType());
            info.setIsWindow(seat.getIsWindow());
            info.setHasPower(seat.getHasPower());
            seatInfos.add(info);
        }
        vo.setSeats(seatInfos);
        return vo;
    }

    /**
     * 预约座位
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long reserve(SeatReserveDTO reserveDTO) {
        Seat seat = requireSeat(reserveDTO.getSeatId());
        if (!"AVAILABLE".equals(seat.getStatus())) {
            throw new BusinessException("座位当前不可预约");
        }

        SeatReservation reservation = new SeatReservation();
        reservation.setUserId(reserveDTO.getUserId());
        reservation.setSeatId(seat.getId());
        reservation.setSeatNo(seat.getSeatNo());
        reservation.setRoomId(seat.getRoomId());
        reservation.setRoomName(seat.getRoomName());
        reservation.setReserveDate(LocalDate.parse(reserveDTO.getReserveDate()));
        reservation.setStartTime(LocalTime.parse(reserveDTO.getStartTime()));
        reservation.setEndTime(LocalTime.parse(reserveDTO.getEndTime()));
        reservation.setStatus("RESERVED");
        reservation.setRemark(reserveDTO.getRemark());
        reservationMapper.insert(reservation);

        seat.setStatus("RESERVED");
        seat.setCurrentReservationId(reservation.getId());
        seatMapper.updateById(seat);

        return reservation.getId();
    }

    /**
     * 签到
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> checkIn(Long reservationId, String qrCode) {
        SeatReservation reservation = requireReservation(reservationId);
        if (!"RESERVED".equals(reservation.getStatus())) {
            throw new BusinessException("当前预约无法签到");
        }
        reservation.setStatus("CHECKED_IN");
        reservation.setCheckinTime(LocalDateTime.now());
        reservationMapper.updateById(reservation);

        Seat seat = requireSeat(reservation.getSeatId());
        seat.setStatus("OCCUPIED");
        seatMapper.updateById(seat);

        return Map.of("success", true, "message", "签到成功");
    }

    /**
     * 签退
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> checkOut(Long reservationId) {
        SeatReservation reservation = requireReservation(reservationId);
        if (!"CHECKED_IN".equals(reservation.getStatus()) &&
            !"TEMPORARY_LEAVE".equals(reservation.getStatus())) {
            throw new BusinessException("当前状态无法签退");
        }
        reservation.setStatus("CHECKED_OUT");
        reservation.setCheckoutTime(LocalDateTime.now());
        reservationMapper.updateById(reservation);

        Seat seat = requireSeat(reservation.getSeatId());
        seat.setStatus("AVAILABLE");
        seat.setCurrentReservationId(null);
        seatMapper.updateById(seat);

        return Map.of("success", true, "message", "签退完成");
    }

    /**
     * 临时离开
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> temporaryLeave(Long reservationId, Integer minutes) {
        SeatReservation reservation = requireReservation(reservationId);
        if (!"CHECKED_IN".equals(reservation.getStatus())) {
            throw new BusinessException("当前状态无法暂离");
        }
        reservation.setStatus("TEMPORARY_LEAVE");
        reservation.setLeaveTime(LocalDateTime.now());
        reservationMapper.updateById(reservation);
        return Map.of("success", true, "message", "已标记暂离");
    }

    /**
     * 取消预约
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelReservation(Long id, String reason) {
        SeatReservation reservation = requireReservation(id);
        if ("CANCELLED".equals(reservation.getStatus())) {
            return;
        }
        reservation.setStatus("CANCELLED");
        reservation.setCancelReason(reason);
        reservationMapper.updateById(reservation);

        Seat seat = requireSeat(reservation.getSeatId());
        if ("RESERVED".equals(seat.getStatus())) {
            seat.setStatus("AVAILABLE");
            seat.setCurrentReservationId(null);
            seatMapper.updateById(seat);
        }
    }

    /**
     * 我的预约
     */
    @Override
    public List<SeatReservationVO> getMyReservations(Long userId, String status) {
        LambdaQueryWrapper<SeatReservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SeatReservation::getUserId, userId);
        if (StringUtils.hasText(status)) {
            wrapper.eq(SeatReservation::getStatus, status);
        }
        wrapper.orderByDesc(SeatReservation::getCreateTime);
        return reservationMapper.selectList(wrapper).stream().map(this::toVO).collect(Collectors.toList());
    }

    /**
     * 使用记录
     */
    @Override
    public Page<SeatReservationVO> getSeatHistory(Long userId, Integer pageNum, Integer pageSize) {
        Page<SeatReservation> page = new Page<>(pageNum, pageSize);
        Page<SeatReservation> recordPage = reservationMapper.selectPage(
            page,
            new LambdaQueryWrapper<SeatReservation>()
                .eq(SeatReservation::getUserId, userId)
                .orderByDesc(SeatReservation::getCreateTime));

        Page<SeatReservationVO> result = new Page<>(recordPage.getCurrent(), recordPage.getSize(), recordPage.getTotal());
        result.setRecords(recordPage.getRecords().stream().map(this::toVO).collect(Collectors.toList()));
        return result;
    }

    /**
     * 违约记录
     *
     * @param userId 用户ID
     * @return 违约记录列表
     * @author BaSui
     * @date 2025-10-23
     * @description TDD开发完成：包含爽约、迟到签到、早退、长时间离开、未签退5种违约类型
     */
    @Override
    public List<Map<String, Object>> getViolations(Long userId) {
        // 查询用户的违约记录
        List<SeatReservation> violations = reservationMapper.selectViolationRecords(userId);

        // 转换为Map格式返回
        return violations.stream().map(violation -> {
            Map<String, Object> map = new HashMap<>(16);
            map.put("id", violation.getId());
            map.put("userId", violation.getUserId());
            map.put("userName", violation.getUserName());
            map.put("roomId", violation.getRoomId());
            map.put("roomName", violation.getRoomName());
            map.put("seatId", violation.getSeatId());
            map.put("seatNumber", violation.getSeatNo());
            map.put("reserveDate", violation.getReserveDate() != null ? violation.getReserveDate().toString() : null);
            map.put("startTime", violation.getStartTime() != null ? violation.getStartTime().toString() : null);
            map.put("endTime", violation.getEndTime() != null ? violation.getEndTime().toString() : null);
            map.put("checkinTime", violation.getCheckinTime());
            map.put("checkoutTime", violation.getCheckoutTime());
            map.put("status", violation.getStatus());
            map.put("violationType", violation.getViolationType());
            map.put("violationName", getViolationName(violation.getViolationType()));
            map.put("creditDeducted", violation.getCreditDeducted());
            map.put("remark", violation.getRemark());
            map.put("createTime", violation.getCreateTime());
            return map;
        }).collect(Collectors.toList());
    }

    /**
     * 获取违约类型名称
     *
     * @param violationType 违约类型代码
     * @return 违约类型名称
     */
    private String getViolationName(String violationType) {
        if (violationType == null) {
            return "未知";
        }
        return switch (violationType) {
            case "NO_SHOW" -> "爽约";
            case "LATE_CHECKIN" -> "迟到签到";
            case "EARLY_LEAVE" -> "早退";
            case "LONG_LEAVE" -> "长时间离开";
            case "NO_CHECKOUT" -> "未签退";
            default -> violationType;
        };
    }

    /**
     * 黑名单（当前未启用）
     */
    @Override
    public Page<Map<String, Object>> getBlacklist(Integer pageNum, Integer pageSize) {
        return new Page<>(pageNum, pageSize);
    }

    /**
     * 使用统计
     */
    @Override
    public SeatStatisticsVO getStatistics(Long roomId, String date) {
        LambdaQueryWrapper<SeatReservation> wrapper = new LambdaQueryWrapper<>();
        if (roomId != null) {
            wrapper.eq(SeatReservation::getRoomId, roomId);
        }
        if (StringUtils.hasText(date)) {
            wrapper.eq(SeatReservation::getReserveDate, LocalDate.parse(date));
        }
        List<SeatReservation> reservations = reservationMapper.selectList(wrapper);

        SeatStatisticsVO vo = new SeatStatisticsVO();
        vo.setTotalReservations(reservations.size());
        vo.setTodayReservations((int) reservations.stream().filter(r -> r.getReserveDate() != null &&
            r.getReserveDate().isEqual(LocalDate.now())).count());
        vo.setCheckInCount((int) reservations.stream().filter(r -> "CHECKED_IN".equals(r.getStatus()) ||
            "CHECKED_OUT".equals(r.getStatus())).count());
        vo.setViolationCount((int) reservations.stream().filter(r -> "VIOLATED".equals(r.getStatus())).count());
        vo.setAverageDuration(calculateAverageDuration(reservations));
        vo.setUtilizationRate(calculateUtilizationRate(reservations));
        vo.setCheckInRate(vo.getTotalReservations() == 0 ? 0D :
            (double) vo.getCheckInCount() / vo.getTotalReservations());
        vo.setViolationRate(vo.getTotalReservations() == 0 ? 0D :
            (double) vo.getViolationCount() / vo.getTotalReservations());
        vo.setPeakHours("09:00-11:00");
        vo.setHotSeatCount((int) reservations.stream()
            .collect(Collectors.groupingBy(SeatReservation::getSeatId))
            .values()
            .stream()
            .filter(list -> list.size() >= 3)
            .count());
        return vo;
    }

    /**
     * 阅览室列表
     */
    @Override
    public List<Map<String, Object>> getRooms(String status) {
        LambdaQueryWrapper<ReadingRoom> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(status)) {
            wrapper.eq(ReadingRoom::getStatus, status);
        }
        return readingRoomMapper.selectList(wrapper).stream().map(room -> {
            Map<String, Object> item = new HashMap<>(8);
            item.put("id", room.getId());
            item.put("name", room.getRoomName());
            item.put("floor", room.getFloor());
            item.put("status", room.getStatus());
            item.put("totalSeats", room.getTotalSeats());
            item.put("availableSeats", room.getAvailableSeats());
            return item;
        }).collect(Collectors.toList());
    }

    /**
     * 快速预约
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long quickReserve(Long userId, Long roomId, String date, String startTime, String endTime) {
        LambdaQueryWrapper<Seat> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Seat::getStatus, "AVAILABLE");
        if (roomId != null) {
            wrapper.eq(Seat::getRoomId, roomId);
        }
        wrapper.orderByAsc(Seat::getSortOrder);
        Seat seat = seatMapper.selectList(wrapper).stream().findFirst()
            .orElseThrow(() -> new BusinessException("暂无可用座位"));

        SeatReserveDTO dto = new SeatReserveDTO();
        dto.setUserId(userId);
        dto.setSeatId(seat.getId());
        dto.setReserveDate(StringUtils.hasText(date) ? date : LocalDate.now().toString());
        dto.setStartTime(StringUtils.hasText(startTime) ? startTime : LocalTime.now().withSecond(0).withNano(0).toString());
        dto.setEndTime(StringUtils.hasText(endTime) ? endTime : LocalTime.now().plusHours(2).withSecond(0).withNano(0).toString());
        return reserve(dto);
    }

    // ---------- 内部方法 ----------

    private Seat requireSeat(Long seatId) {
        Seat seat = seatMapper.selectById(seatId);
        if (seat == null) {
            throw new BusinessException("座位不存在，ID=" + seatId);
        }
        return seat;
    }

    private SeatReservation requireReservation(Long id) {
        SeatReservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new BusinessException("预约记录不存在，ID=" + id);
        }
        return reservation;
    }

    private SeatReservationVO toVO(SeatReservation reservation) {
        SeatReservationVO vo = new SeatReservationVO();
        vo.setId(reservation.getId());
        vo.setUserId(reservation.getUserId());
        vo.setUserName(reservation.getUserName());
        vo.setSeatId(reservation.getSeatId());
        vo.setSeatNumber(reservation.getSeatNo());
        vo.setRoomId(reservation.getRoomId());
        vo.setRoomName(reservation.getRoomName());
        if (reservation.getReserveDate() != null) {
            vo.setReserveDate(reservation.getReserveDate().toString());
        }
        if (reservation.getStartTime() != null) {
            vo.setStartTime(reservation.getStartTime().toString());
        }
        if (reservation.getEndTime() != null) {
            vo.setEndTime(reservation.getEndTime().toString());
        }
        vo.setCheckInTime(reservation.getCheckinTime());
        vo.setCheckOutTime(reservation.getCheckoutTime());
        vo.setStatus(reservation.getStatus());
        vo.setStatusName(resolveSeatStatusName(reservation.getStatus()));
        vo.setIsViolated("VIOLATED".equals(reservation.getStatus()));
        vo.setViolationReason(reservation.getViolationType());
        vo.setRemark(reservation.getRemark());
        vo.setCreateTime(reservation.getCreateTime());

        if (reservation.getCheckinTime() != null && reservation.getCheckoutTime() != null) {
            vo.setActualDuration((int) Duration.between(reservation.getCheckinTime(), reservation.getCheckoutTime()).toMinutes());
        }
        return vo;
    }

    private String resolveSeatStatusName(String status) {
        if (!StringUtils.hasText(status)) {
            return "未知";
        }
        return switch (status) {
            case "RESERVED" -> "已预约";
            case "CHECKED_IN" -> "使用中";
            case "CHECKED_OUT" -> "已签退";
            case "TEMPORARY_LEAVE" -> "暂离";
            case "CANCELLED" -> "已取消";
            case "VIOLATED" -> "已违约";
            default -> status;
        };
    }

    private double calculateAverageDuration(List<SeatReservation> reservations) {
        List<SeatReservation> completed = reservations.stream()
            .filter(r -> r.getCheckinTime() != null && r.getCheckoutTime() != null)
            .toList();
        if (completed.isEmpty()) {
            return 0D;
        }
        double minutes = completed.stream()
            .mapToLong(r -> Duration.between(r.getCheckinTime(), r.getCheckoutTime()).toMinutes())
            .average()
            .orElse(0D);
        return Math.max(minutes, 0D);
    }

    private double calculateUtilizationRate(List<SeatReservation> reservations) {
        if (reservations.isEmpty()) {
            return 0D;
        }
        long used = reservations.stream()
            .filter(r -> "CHECKED_IN".equals(r.getStatus()) || "CHECKED_OUT".equals(r.getStatus()))
            .count();
        return (double) used / reservations.size();
    }
}
