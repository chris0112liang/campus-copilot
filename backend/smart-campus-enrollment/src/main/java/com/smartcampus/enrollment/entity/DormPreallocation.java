package com.smartcampus.enrollment.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import com.smartcampus.enrollment.enums.DormPreallocationStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 宿舍预分配实体
 *
 * @author BaSui
 * @date 2025-10-18
 * @description 表示新生宿舍预分配信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dorm_preallocation")
public class DormPreallocation extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 新生ID
     */
    private Long freshmanId;

    /**
     * 宿舍楼ID
     */
    private Long dormBuildingId;

    /**
     * 宿舍房间ID
     */
    private Long dormRoomId;

    /**
     * 床位号
     */
    private String bedNo;

    /**
     * 状态
     */
    private DormPreallocationStatus status;

    /**
     * 选择时间
     */
    private LocalDateTime selectionTime;

    /**
     * 确认时间
     */
    private LocalDateTime confirmedTime;

    /**
     * 确认人ID
     */
    private Long confirmedBy;

    /**
     * 备注
     */
    private String remark;
}
