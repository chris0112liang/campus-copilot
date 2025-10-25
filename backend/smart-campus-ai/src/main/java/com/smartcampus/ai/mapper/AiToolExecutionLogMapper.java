package com.smartcampus.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.ai.entity.AiToolExecutionLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * AI工具执行日志Mapper
 *
 * BaSui说：日志查询用这个Mapper，别tm直接写SQL！
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Mapper
public interface AiToolExecutionLogMapper extends BaseMapper<AiToolExecutionLog> {

    /**
     * 查询用户的工具调用历史
     *
     * @param userId 用户ID
     * @param limit 限制数量
     * @return 日志列表
     */
    @Select("SELECT * FROM ai_tool_execution_log " +
            "WHERE user_id = #{userId} " +
            "ORDER BY create_time DESC " +
            "LIMIT #{limit}")
    List<AiToolExecutionLog> selectUserHistory(@Param("userId") Long userId,
                                               @Param("limit") Integer limit);

    /**
     * 查询工具调用统计
     *
     * @param toolName 工具名称
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计数据
     */
    @Select("SELECT " +
            "  COUNT(*) as total_calls, " +
            "  SUM(CASE WHEN status = 'success' THEN 1 ELSE 0 END) as success_calls, " +
            "  SUM(CASE WHEN status = 'failed' THEN 1 ELSE 0 END) as failed_calls, " +
            "  SUM(CASE WHEN status = 'denied' THEN 1 ELSE 0 END) as denied_calls, " +
            "  AVG(execution_time) as avg_execution_time, " +
            "  COUNT(DISTINCT user_id) as unique_users " +
            "FROM ai_tool_execution_log " +
            "WHERE tool_name = #{toolName} " +
            "  AND create_time BETWEEN #{startTime} AND #{endTime}")
    Map<String, Object> selectToolStatistics(@Param("toolName") String toolName,
                                            @Param("startTime") LocalDateTime startTime,
                                            @Param("endTime") LocalDateTime endTime);

    /**
     * 查询失败的工具调用
     *
     * @param userId 用户ID
     * @param hours 最近N小时
     * @return 失败日志列表
     */
    @Select("SELECT * FROM ai_tool_execution_log " +
            "WHERE user_id = #{userId} " +
            "  AND status = 'failed' " +
            "  AND create_time > NOW() - INTERVAL '#{hours} hours' " +
            "ORDER BY create_time DESC")
    List<AiToolExecutionLog> selectFailedLogs(@Param("userId") Long userId,
                                              @Param("hours") Integer hours);
}
