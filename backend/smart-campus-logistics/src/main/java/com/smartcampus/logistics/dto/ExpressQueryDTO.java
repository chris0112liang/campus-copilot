package com.smartcampus.logistics.dto;

import com.smartcampus.logistics.enums.ExpressStatus;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 快递查询DTO
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Data
public class ExpressQueryDTO {
    private String trackingNo;
    private Long recipientId;
    private ExpressStatus status;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
}
