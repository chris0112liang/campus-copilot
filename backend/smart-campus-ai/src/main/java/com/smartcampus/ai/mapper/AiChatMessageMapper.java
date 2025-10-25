package com.smartcampus.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.ai.entity.AiChatMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * AI聊天消息Mapper接口
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 提供AI聊天消息的数据访问功能
 */
@Mapper
public interface AiChatMessageMapper extends BaseMapper<AiChatMessage> {

    /**
     * 根据会话ID查询消息列表（按时间顺序）
     *
     * @param sessionId 会话ID
     * @return 消息列表
     */
    List<AiChatMessage> selectBySessionIdOrderByTime(@Param("sessionId") Long sessionId);

    /**
     * 根据会话ID删除所有消息
     *
     * @param sessionId 会话ID
     * @return 删除的记录数
     */
    int deleteBySessionId(@Param("sessionId") Long sessionId);
}
