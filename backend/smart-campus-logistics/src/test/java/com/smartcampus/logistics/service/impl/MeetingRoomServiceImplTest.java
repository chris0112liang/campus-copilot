package com.smartcampus.logistics.service.impl;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.logistics.dto.BookingCreateDTO;
import com.smartcampus.logistics.entity.MeetingBooking;
import com.smartcampus.logistics.entity.MeetingRoom;
import com.smartcampus.logistics.enums.BookingStatus;
import com.smartcampus.logistics.mapper.MeetingBookingMapper;
import com.smartcampus.logistics.mapper.MeetingRoomMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 会议室预约管理服务单元测试
 * 
 * 改为纯单元测试，不依赖Spring Boot上下文
 *
 * @author BaSui
 * @date 2025-10-17
 * @updated 2025-10-20
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("会议室预约管理服务测试")
class MeetingRoomServiceImplTest {

    @Mock
    private MeetingRoomMapper roomMapper;

    @Mock
    private MeetingBookingMapper bookingMapper;

    @InjectMocks
    private MeetingRoomServiceImpl roomService;

    private BookingCreateDTO createDTO;
    private MeetingRoom mockRoom;
    private MeetingBooking mockBooking;
    private LocalDateTime now;

    @BeforeEach
    public void setUp() {
        // 纯单元测试，不需要调用super.setUp()
        now = LocalDateTime.now();
        
        createDTO = new BookingCreateDTO();
        createDTO.setMeetingRoomId(1L);
        createDTO.setMeetingTitle("项目评审会");
        createDTO.setStartTime(now.plusHours(1));
        createDTO.setEndTime(now.plusHours(3));
        createDTO.setParticipantCount(10);

        mockRoom = new MeetingRoom();
        mockRoom.setId(1L);
        mockRoom.setRoomName("大会议室");
        mockRoom.setCapacity(50);

        mockBooking = new MeetingBooking();
        mockBooking.setId(1L);
        mockBooking.setRoomId(1L);
        mockBooking.setStatus(BookingStatus.PENDING);
    }

    @Test
    @DisplayName("创建预约 - 成功")
    void testCreateBooking_Success() {
        // Given
        when(roomMapper.selectById(1L)).thenReturn(mockRoom);
        when(bookingMapper.selectConflictBookings(any(), any(), any())).thenReturn(Arrays.asList());
        doAnswer(invocation -> {
            MeetingBooking arg = invocation.getArgument(0);
            arg.setId(1L);
            return 1;
        }).when(bookingMapper).insert(any(MeetingBooking.class));

        // When
        Long bookingId = roomService.createBooking(createDTO);

        // Then
        assertThat(bookingId).isNotNull();
        verify(roomMapper).selectById(1L);
        verify(bookingMapper).selectConflictBookings(any(), any(), any());
        verify(bookingMapper).insert(any(MeetingBooking.class));
    }

    @Test
    @DisplayName("创建预约 - 会议室不存在")
    void testCreateBooking_RoomNotFound() {
        // Given
        when(roomMapper.selectById(999L)).thenReturn(null);
        createDTO.setMeetingRoomId(999L);

        // When & Then
        assertThatThrownBy(() -> roomService.createBooking(createDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("会议室不存在");
    }

    @Test
    @DisplayName("创建预约 - 时间冲突检测（完全重叠）")
    void testCreateBooking_TimeConflict_CompleteOverlap() {
        // Given
        MeetingBooking existingBooking = new MeetingBooking();
        existingBooking.setStartTime(now.plusHours(1));
        existingBooking.setEndTime(now.plusHours(3));
        existingBooking.setStatus(BookingStatus.APPROVED);

        when(roomMapper.selectById(1L)).thenReturn(mockRoom);
        when(bookingMapper.selectConflictBookings(any(), any(), any()))
                .thenReturn(Arrays.asList(existingBooking));

        // When & Then
        assertThatThrownBy(() -> roomService.createBooking(createDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("时间冲突");
    }

    @Test
    @DisplayName("创建预约 - 时间冲突检测（部分重叠）")
    void testCreateBooking_TimeConflict_PartialOverlap() {
        // Given
        MeetingBooking existingBooking = new MeetingBooking();
        existingBooking.setStartTime(now.plusHours(2));  // 在新预约时间内
        existingBooking.setEndTime(now.plusHours(4));    // 超出新预约时间
        existingBooking.setStatus(BookingStatus.APPROVED);

        when(roomMapper.selectById(1L)).thenReturn(mockRoom);
        when(bookingMapper.selectConflictBookings(any(), any(), any()))
                .thenReturn(Arrays.asList(existingBooking));

        // When & Then
        assertThatThrownBy(() -> roomService.createBooking(createDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("时间冲突");
    }

    @Test
    @DisplayName("创建预约 - 无冲突（时间不重叠）")
    void testCreateBooking_NoConflict() {
        // Given
        MeetingBooking earlierBooking = new MeetingBooking();
        earlierBooking.setStartTime(now.minusHours(2));
        earlierBooking.setEndTime(now.minusHours(1));  // 在新预约开始前
        earlierBooking.setStatus(BookingStatus.APPROVED);

        when(roomMapper.selectById(1L)).thenReturn(mockRoom);
        when(bookingMapper.selectConflictBookings(any(), any(), any())).thenReturn(Arrays.asList());
        doAnswer(invocation -> {
            MeetingBooking arg = invocation.getArgument(0);
            arg.setId(1L);
            return 1;
        }).when(bookingMapper).insert(any(MeetingBooking.class));

        // When
        Long bookingId = roomService.createBooking(createDTO);

        // Then
        assertThat(bookingId).isNotNull();
    }

    @Test
    @DisplayName("创建预约 - 人数超过会议室容量")
    void testCreateBooking_ExceedCapacity() {
        // Given
        mockRoom.setCapacity(5);
        createDTO.setParticipantCount(10);

        when(roomMapper.selectById(1L)).thenReturn(mockRoom);

        // When & Then
        assertThatThrownBy(() -> roomService.createBooking(createDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("参会人数超过会议室容量");
    }

    @Test
    @DisplayName("审批预约 - 通过")
    void testApproveBooking_Success() {
        // Given
        when(bookingMapper.selectById(1L)).thenReturn(mockBooking);
        when(bookingMapper.updateById(any(MeetingBooking.class))).thenReturn(1);

        // When
        roomService.approveBooking(1L);

        // Then
        verify(bookingMapper).selectById(1L);
        verify(bookingMapper).updateById(any(MeetingBooking.class));
    }

    @Test
    @DisplayName("取消预约 - 成功")
    void testCancelBooking_Success() {
        // Given
        when(bookingMapper.selectById(1L)).thenReturn(mockBooking);
        when(bookingMapper.updateById(any(MeetingBooking.class))).thenReturn(1);

        // When
        MeetingBooking result = roomService.cancelBooking(1L);

        // Then
        verify(bookingMapper).selectById(1L);
        verify(bookingMapper).updateById(any(MeetingBooking.class));
        assertThat(result.getStatus()).isEqualTo(BookingStatus.CANCELLED);
    }

    @Test
    @DisplayName("取消预约 - 已通过不允许取消")
    void testCancelBooking_ApprovedNotAllowed() {
        // Given
        mockBooking.setStatus(BookingStatus.APPROVED);
        mockBooking.setStartTime(now.plusHours(1));  // 未开始
        
        when(bookingMapper.selectById(1L)).thenReturn(mockBooking);

        // When & Then
        assertThatThrownBy(() -> roomService.cancelBooking(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("已审批通过的预约需联系管理员取消");
    }

    @Test
    @DisplayName("完成预约 - 成功")
    void testCompleteBooking_Success() {
        // Given
        mockBooking.setStatus(BookingStatus.APPROVED);
        when(bookingMapper.selectById(1L)).thenReturn(mockBooking);
        when(bookingMapper.updateById(any(MeetingBooking.class))).thenReturn(1);

        // When
        MeetingBooking result = roomService.completeBooking(1L);

        // Then
        verify(bookingMapper).selectById(1L);
        verify(bookingMapper).updateById(any(MeetingBooking.class));
        assertThat(result.getStatus()).isEqualTo(BookingStatus.COMPLETED);
        assertThat(result.getActualEndTime()).isNotNull();
    }

    @Test
    @DisplayName("查询使用记录")
    void testGetUsageRecords() {
        // Given
        when(bookingMapper.selectByRoomId(1L)).thenReturn(Arrays.asList(mockBooking));

        // When
        List<MeetingBooking> records = roomService.getUsageRecords(1L);

        // Then
        assertThat(records).hasSize(1);
        verify(bookingMapper).selectByRoomId(1L);
    }

    @Test
    @DisplayName("使用率统计 - 计算使用率")
    void testCalculateUsageRate() {
        // Given
        MeetingBooking booking1 = new MeetingBooking();
        booking1.setStartTime(now.minusHours(2));
        booking1.setEndTime(now.minusHours(1));  // 1小时
        
        MeetingBooking booking2 = new MeetingBooking();
        booking2.setStartTime(now.plusHours(1));
        booking2.setEndTime(now.plusHours(3));  // 2小时

        when(bookingMapper.selectByRoomAndMonth(1L, 2025, 1))
                .thenReturn(Arrays.asList(booking1, booking2));

        // When
        double usageRate = roomService.calculateMonthlyUsageRate(1L, 2025, 1);

        // Then
        // 总使用时间: 3小时
        // 一个月工作时间: 约22天 * 8小时 = 176小时
        // 使用率: 3 / 176 ≈ 1.7%
        assertThat(usageRate).isGreaterThan(0);
        assertThat(usageRate).isLessThan(100);
    }
}
