package com.smartcampus.notice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.notice.entity.MessageSubscription;
import com.smartcampus.notice.enums.NoticeType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 消息订阅配置 Mapper
 *
 * @author BaSui
 * @date 2025-10-16
 */
@Mapper
public interface MessageSubscriptionMapper extends BaseMapper<MessageSubscription> {
    
    /**
     * 查询用户特定类型的订阅配置
     */
    MessageSubscription findByUserIdAndNoticeType(@Param("userId") Long userId, @Param("noticeType") NoticeType noticeType);
}
