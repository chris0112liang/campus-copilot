package com.smartcampus.logistics.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 会议预约DTO
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Data
public class MeetingBookingDTO {
    private Long roomId;
    private Long bookerId;
    private String bookerName;
    private String department;
    private String meetingTitle;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer participantCount;
}
