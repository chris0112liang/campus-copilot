package com.smartcampus.logistics.dto;

import com.smartcampus.logistics.enums.BookingStatus;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 会议预约查询DTO
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Data
public class MeetingBookingQueryDTO {
    private Long roomId;
    private Long bookerId;
    private BookingStatus status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
