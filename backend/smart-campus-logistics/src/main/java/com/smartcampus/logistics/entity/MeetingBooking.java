package com.smartcampus.logistics.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import com.smartcampus.logistics.enums.BookingStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 会议预约实体
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("meeting_booking")
public class MeetingBooking extends BaseEntity {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long roomId;
    private Long bookerId;
    private String bookerName;
    private String department;
    private String meetingTitle;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer participantCount;
    private BookingStatus status;
    private String approvalRemark;
    private LocalDateTime actualStartTime;
    private LocalDateTime actualEndTime;

    public Long getMeetingRoomId() {
        return roomId;
    }

    public void setMeetingRoomId(Long meetingRoomId) {
        this.roomId = meetingRoomId;
    }
}
