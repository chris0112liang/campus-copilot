package com.smartcampus.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.ai.entity.AiChatSession;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * AI聊天会话Mapper接口
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 提供AI聊天会话的数据访问功能
 */
@Mapper
public interface AiChatSessionMapper extends BaseMapper<AiChatSession> {

    /**
     * 根据用户ID查询会话列表（按更新时间倒序）
     *
     * @param userId 用户ID
     * @return 会话列表
     */
    List<AiChatSession> selectByUserIdOrderByUpdateTime(@Param("userId") Long userId);
}
