package com.smartcampus.logistics.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 会议室实体
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("meeting_room")
public class MeetingRoom extends BaseEntity {
    
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 会议室名称
     */
    private String roomName;
    
    /**
     * 会议室编号
     */
    private String roomNo;
    
    /**
     * 位置
     */
    private String location;
    
    /**
     * 容纳人数
     */
    private Integer capacity;
    
    /**
     * 设备清单（JSON格式）
     */
    private String equipment;
    
    /**
     * 会议室状态
     */
    private String status;
}
