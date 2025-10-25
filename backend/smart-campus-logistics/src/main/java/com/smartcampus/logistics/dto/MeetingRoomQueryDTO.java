package com.smartcampus.logistics.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 会议室查询DTO
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Data
public class MeetingRoomQueryDTO {
    private String roomNo;
    private Integer minCapacity;
    private String status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
