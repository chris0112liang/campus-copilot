package com.smartcampus.dorm.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AccessLogDTO {
    private Long userId;
    private Integer accessType;
    private Long buildingId;
    private Long roomId;
    private Long studentId;
    private String studentName;
    private String buildingName;
    private LocalDateTime accessTime;
    private String direction; // "IN" or "OUT"
}
