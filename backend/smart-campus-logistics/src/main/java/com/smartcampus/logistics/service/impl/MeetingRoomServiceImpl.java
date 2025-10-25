package com.smartcampus.logistics.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.logistics.dto.MeetingBookingDTO;
import com.smartcampus.logistics.dto.MeetingRoomQueryDTO;
import com.smartcampus.logistics.entity.MeetingBooking;
import com.smartcampus.logistics.entity.MeetingRoom;
import com.smartcampus.logistics.enums.BookingStatus;
import com.smartcampus.logistics.mapper.MeetingBookingMapper;
import com.smartcampus.logistics.mapper.MeetingRoomMapper;
import com.smartcampus.logistics.service.MeetingRoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 会议室管理服务实现
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Service
@RequiredArgsConstructor
public class MeetingRoomServiceImpl implements MeetingRoomService {
    
    private final MeetingRoomMapper meetingRoomMapper;
    private final MeetingBookingMapper meetingBookingMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public MeetingRoom createMeetingRoom(MeetingRoom room) {
        meetingRoomMapper.insert(room);
        return room;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public MeetingRoom updateMeetingRoom(MeetingRoom room) {
        getMeetingRoomById(room.getId());
        meetingRoomMapper.updateById(room);
        return meetingRoomMapper.selectById(room.getId());
    }
    
    @Override
    public MeetingRoom getMeetingRoomById(Long id) {
        MeetingRoom room = meetingRoomMapper.selectById(id);
        if (room == null) {
            throw new BusinessException("会议室不存在");
        }
        return room;
    }
    
    @Override
    public List<MeetingRoom> listAvailableRooms(LocalDateTime startTime, LocalDateTime endTime, Integer minCapacity) {
        // 查询所有会议室
        LambdaQueryWrapper<MeetingRoom> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MeetingRoom::getStatus, "AVAILABLE")
               .ge(minCapacity != null, MeetingRoom::getCapacity, minCapacity);
        
        List<MeetingRoom> allRooms = meetingRoomMapper.selectList(wrapper);
        
        // 过滤掉时间冲突的会议室
        return allRooms.stream()
            .filter(room -> !hasTimeConflict(room.getId(), startTime, endTime, null))
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public MeetingBooking bookMeetingRoom(MeetingBookingDTO bookingDTO) {
        // 验证会议室存在
        MeetingRoom room = getMeetingRoomById(bookingDTO.getRoomId());
        
        // 验证容量
        if (bookingDTO.getParticipantCount() != null && 
            bookingDTO.getParticipantCount() > room.getCapacity()) {
            throw new BusinessException("参会人数超过会议室容量不足");
        }
        
        // 检查时间冲突
        if (hasTimeConflict(bookingDTO.getRoomId(), bookingDTO.getStartTime(), bookingDTO.getEndTime(), null)) {
            throw new BusinessException("会议室在该时间段已被预约，存在时间冲突");
        }
        
        // 创建预约记录
        MeetingBooking booking = new MeetingBooking();
        BeanUtils.copyProperties(bookingDTO, booking);
        booking.setStatus(BookingStatus.PENDING);
        meetingBookingMapper.insert(booking);
        
        return booking;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public MeetingBooking approveBooking(Long id, String approvalRemark) {
        MeetingBooking booking = getBookingById(id);
        
        if (!BookingStatus.PENDING.equals(booking.getStatus())) {
            throw new BusinessException("只能审批待审核的预约");
        }
        
        booking.setStatus(BookingStatus.APPROVED);
        booking.setApprovalRemark(approvalRemark);
        meetingBookingMapper.updateById(booking);
        
        return booking;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public MeetingBooking rejectBooking(Long id, String approvalRemark) {
        MeetingBooking booking = getBookingById(id);
        
        if (!BookingStatus.PENDING.equals(booking.getStatus())) {
            throw new BusinessException("只能审批待审核的预约");
        }
        
        booking.setStatus(BookingStatus.REJECTED);
        booking.setApprovalRemark(approvalRemark);
        meetingBookingMapper.updateById(booking);
        
        return booking;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public MeetingBooking cancelBooking(Long id) {
        MeetingBooking booking = getBookingById(id);
        if (BookingStatus.APPROVED.equals(booking.getStatus())) {
            throw new BusinessException("已审批通过的预约需联系管理员取消");
        }
        booking.setStatus(BookingStatus.CANCELLED);
        meetingBookingMapper.updateById(booking);
        return booking;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public MeetingBooking completeBooking(Long id) {
        MeetingBooking booking = getBookingById(id);
        booking.setStatus(BookingStatus.COMPLETED);
        booking.setActualEndTime(LocalDateTime.now());
        meetingBookingMapper.updateById(booking);
        return booking;
    }
    
    @Override
    public IPage<MeetingBooking> listMyBookings(Long bookerId, Page<MeetingBooking> page) {
        LambdaQueryWrapper<MeetingBooking> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MeetingBooking::getBookerId, bookerId)
               .orderByDesc(MeetingBooking::getId);
        return meetingBookingMapper.selectPage(page, wrapper);
    }
    
    @Override
    public IPage<MeetingBooking> listBookings(Page<MeetingBooking> page, MeetingRoomQueryDTO queryDTO) {
        return meetingBookingMapper.selectPage(page, new LambdaQueryWrapper<>());
    }
    
    /**
     * 检查时间冲突
     */
    private boolean hasTimeConflict(Long roomId, LocalDateTime startTime, LocalDateTime endTime, Long excludeId) {
        LambdaQueryWrapper<MeetingBooking> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MeetingBooking::getRoomId, roomId)
               .in(MeetingBooking::getStatus, BookingStatus.PENDING, BookingStatus.APPROVED)
               .ne(excludeId != null, MeetingBooking::getId, excludeId);
        
        List<MeetingBooking> existingBookings = meetingBookingMapper.selectList(wrapper);
        
        for (MeetingBooking existing : existingBookings) {
            // 区间重叠检测
            if (startTime.isBefore(existing.getEndTime()) && endTime.isAfter(existing.getStartTime())) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * 获取预约记录
     */
    private MeetingBooking getBookingById(Long id) {
        MeetingBooking booking = meetingBookingMapper.selectById(id);
        if (booking == null) {
            throw new BusinessException("预约记录不存在");
        }
        return booking;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createBooking(com.smartcampus.logistics.dto.BookingCreateDTO createDTO) {
        // 验证会议室存在
        MeetingRoom room = getMeetingRoomById(createDTO.getMeetingRoomId());
        
        // 验证容量
        if (createDTO.getParticipantCount() > room.getCapacity()) {
            throw new BusinessException("参会人数超过会议室容量");
        }
        
        // 检查时间冲突
        List<MeetingBooking> conflicts = meetingBookingMapper.selectConflictBookings(
            createDTO.getMeetingRoomId(),
            createDTO.getStartTime(),
            createDTO.getEndTime()
        );
        
        if (!conflicts.isEmpty()) {
            throw new BusinessException("时间冲突");
        }
        
        // 创建预约记录
        MeetingBooking booking = new MeetingBooking();
        booking.setRoomId(createDTO.getMeetingRoomId());
        booking.setMeetingTitle(createDTO.getMeetingTitle());
        booking.setStartTime(createDTO.getStartTime());
        booking.setEndTime(createDTO.getEndTime());
        booking.setParticipantCount(createDTO.getParticipantCount());
        booking.setDescription(createDTO.getDescription());
        booking.setBookerId(createDTO.getBookerId());
        booking.setBookerName(createDTO.getBookerName());
        booking.setStatus(BookingStatus.PENDING);
        
        meetingBookingMapper.insert(booking);
        return booking.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveBooking(Long id) {
        MeetingBooking booking = getBookingById(id);
        
        if (!BookingStatus.PENDING.equals(booking.getStatus())) {
            throw new BusinessException("只能审批待审核的预约");
        }
        
        booking.setStatus(BookingStatus.APPROVED);
        meetingBookingMapper.updateById(booking);
    }
    
    @Override
    public List<MeetingBooking> getUsageRecords(Long roomId) {
        return meetingBookingMapper.selectByRoomId(roomId);
    }
    
    @Override
    public double calculateMonthlyUsageRate(Long roomId, int year, int month) {
        List<MeetingBooking> bookings = meetingBookingMapper.selectByRoomAndMonth(roomId, year, month);
        
        if (bookings.isEmpty()) {
            return 0.0;
        }
        
        // 计算总使用小时数
        long totalUsageHours = bookings.stream()
            .mapToLong(booking -> {
                LocalDateTime start = booking.getStartTime();
                LocalDateTime end = booking.getEndTime();
                return java.time.Duration.between(start, end).toHours();
            })
            .sum();
        
        // 一个月工作日约22天，每天8小时
        double monthlyAvailableHours = 22 * 8;
        
        return (totalUsageHours / monthlyAvailableHours) * 100;
    }
}
