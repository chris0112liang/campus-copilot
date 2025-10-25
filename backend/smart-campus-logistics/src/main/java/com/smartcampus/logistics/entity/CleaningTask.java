package com.smartcampus.logistics.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 保洁任务实体
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("cleaning_task")
public class CleaningTask extends BaseEntity {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String taskName;
    private String area;
    private String taskType;
    private Long assignedTo;
    private String assignedName;
    private LocalDate scheduledDate;
    private String status;
    private LocalDateTime actualStartTime;
    private LocalDateTime actualEndTime;
    private Integer qualityScore;
    private String qualityRemark;
    private String photos;
}
