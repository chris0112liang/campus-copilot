package com.smartcampus.logistics.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 就诊记录实体
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Data
@TableName("clinic_visit")
public class ClinicVisit {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long patientId;
    private String patientName;
    private String patientType;
    private LocalDateTime visitDate;
    private String symptoms;
    private String diagnosis;
    private String prescription;
    private Long doctorId;
    private String doctorName;
    private BigDecimal fee;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
