package com.smartcampus.logistics.dto;

import lombok.Data;

/**
 * 快递DTO
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Data
public class ExpressDTO {
    private String trackingNo;
    private String courier;
    private Long recipientId;
    private String recipientName;
    private String recipientPhone;
    private String shelfNo;
    private String remark;
}
