package com.smartcampus.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.ai.entity.AiOperationConfirmation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * AI操作确认记录Mapper
 *
 * BaSui说：敏感操作确认用这个，别tm忘了！
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Mapper
public interface AiOperationConfirmationMapper extends BaseMapper<AiOperationConfirmation> {

    /**
     * 根据确认Token查询
     *
     * @param confirmToken 确认Token
     * @return 确认记录
     */
    @Select("SELECT * FROM ai_operation_confirmation " +
            "WHERE confirm_token = #{confirmToken}")
    AiOperationConfirmation selectByConfirmToken(@Param("confirmToken") String confirmToken);

    /**
     * 查询用户待确认的操作
     *
     * @param userId 用户ID
     * @return 待确认操作列表
     */
    @Select("SELECT * FROM ai_operation_confirmation " +
            "WHERE user_id = #{userId} " +
            "  AND status = 'pending' " +
            "  AND expire_time > NOW() " +
            "ORDER BY create_time DESC")
    List<AiOperationConfirmation> selectPendingByUser(@Param("userId") Long userId);

    /**
     * 将过期的确认记录标记为expired
     *
     * @return 更新数量
     */
    @Update("UPDATE ai_operation_confirmation " +
            "SET status = 'expired' " +
            "WHERE status = 'pending' " +
            "  AND expire_time < NOW()")
    int markExpiredConfirmations();

    /**
     * 查询会话的待确认操作
     *
     * @param sessionId 会话ID
     * @return 待确认操作列表
     */
    @Select("SELECT * FROM ai_operation_confirmation " +
            "WHERE session_id = #{sessionId} " +
            "  AND status = 'pending' " +
            "  AND expire_time > NOW() " +
            "ORDER BY create_time DESC")
    List<AiOperationConfirmation> selectPendingBySession(@Param("sessionId") Long sessionId);
}
