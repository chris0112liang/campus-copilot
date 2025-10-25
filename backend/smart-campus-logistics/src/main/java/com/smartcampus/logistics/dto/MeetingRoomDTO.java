package com.smartcampus.logistics.dto;

import lombok.Data;

/**
 * 会议室DTO
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Data
public class MeetingRoomDTO {
    private String roomName;
    private String roomNo;
    private String location;
    private Integer capacity;
    private String equipment;
    private String status;
    private String remark;
}
