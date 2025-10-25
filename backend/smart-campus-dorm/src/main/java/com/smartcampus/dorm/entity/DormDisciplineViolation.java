package com.smartcampus.dorm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 宿舍违纪记录实体
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 宿舍违纪记录，包括晚归、违规用电等违纪行为
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dorm_discipline_violation")
public class DormDisciplineViolation extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 学生姓名
     */
    private String studentName;

    /**
     * 房间ID
     */
    private Long roomId;

    /**
     * 违纪类型（1-晚归，2-违规用电，3-打架斗殴，4-喧哗扰民，5-其他）
     */
    private Integer violationType;

    /**
     * 违纪时间
     */
    private LocalDateTime violationTime;

    /**
     * 违纪描述
     */
    private String description;

    /**
     * 严重程度（1-轻微，2-一般，3-严重）
     */
    private Integer severityLevel;

    /**
     * 处罚措施
     */
    private String penalty;

    /**
     * 上报人ID
     */
    private Long reporterId;

    /**
     * 上报人姓名
     */
    private String reporterName;

    /**
     * 处理状态（0-待处理，1-已处理，2-已撤销）
     */
    private Integer status;

    /**
     * 处理人ID
     */
    private Long handlerId;

    /**
     * 处理人姓名
     */
    private String handlerName;

    /**
     * 处理时间
     */
    private LocalDateTime handleTime;

    /**
     * 处理说明
     */
    private String handleNote;

    /**
     * 证据照片URL（多个用逗号分隔）
     */
    private String evidencePhotoUrls;

    /**
     * 备注
     */
    private String remark;
}
