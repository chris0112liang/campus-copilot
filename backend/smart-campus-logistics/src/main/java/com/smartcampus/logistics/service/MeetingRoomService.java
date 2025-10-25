package com.smartcampus.logistics.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.logistics.dto.BookingCreateDTO;
import com.smartcampus.logistics.dto.MeetingBookingDTO;
import com.smartcampus.logistics.dto.MeetingRoomQueryDTO;
import com.smartcampus.logistics.entity.MeetingBooking;
import com.smartcampus.logistics.entity.MeetingRoom;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 会议室管理服务接口
 *
 * @author BaSui
 * @date 2025-10-19
 */
public interface MeetingRoomService {
    
    /**
     * 创建会议室
     */
    MeetingRoom createMeetingRoom(MeetingRoom meetingRoom);
    
    /**
     * 更新会议室
     */
    MeetingRoom updateMeetingRoom(MeetingRoom meetingRoom);
    
    /**
     * 根据ID查询会议室
     */
    MeetingRoom getMeetingRoomById(Long id);
    
    /**
     * 查询可用会议室列表
     */
    List<MeetingRoom> listAvailableRooms(LocalDateTime startTime, LocalDateTime endTime, Integer capacity);
    
    /**
     * 预约会议室
     */
    MeetingBooking bookMeetingRoom(MeetingBookingDTO bookingDTO);
    
    /**
     * 创建预约
     */
    Long createBooking(BookingCreateDTO createDTO);
    
    /**
     * 审批预约（通过）
     */
    void approveBooking(Long id);
    
    /**
     * 审批预约（通过，带备注）
     */
    MeetingBooking approveBooking(Long id, String approvalRemark);
    
    /**
     * 审批预约（拒绝）
     */
    MeetingBooking rejectBooking(Long id, String approvalRemark);
    
    /**
     * 取消预约
     */
    MeetingBooking cancelBooking(Long id);
    
    /**
     * 完成会议
     */
    MeetingBooking completeBooking(Long id);
    
    /**
     * 查询我的预约
     */
    IPage<MeetingBooking> listMyBookings(Long bookerId, Page<MeetingBooking> page);
    
    /**
     * 分页查询预约记录
     */
    IPage<MeetingBooking> listBookings(Page<MeetingBooking> page, MeetingRoomQueryDTO queryDTO);
    
    /**
     * 查询使用记录
     */
    List<MeetingBooking> getUsageRecords(Long roomId);
    
    /**
     * 计算月度使用率
     */
    double calculateMonthlyUsageRate(Long roomId, int year, int month);
}
