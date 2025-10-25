package com.smartcampus.ai.mapper;
import java.util.Map;
import java.time.LocalDateTime;
import java.time.LocalDate;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.ai.entity.AiModelUsage;
import com.smartcampus.ai.vo.UserUsageRankVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * AI模型使用统计Mapper接口
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 提供AI模型使用统计的数据访问功能，包括用户排行查询
 */
@Mapper
public interface AiModelUsageMapper extends BaseMapper<AiModelUsage> {

    /**
     * 查询Top用户排行
     *
     * @param topN      排行数量（如：Top 10）
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 用户使用排行列表
     */
    @Select("""
        SELECT
            u.id AS user_id,
            u.username,
            u.real_name,
            SUM(amu.request_count) AS total_requests,
            SUM(amu.total_tokens) AS total_tokens,
            SUM(amu.total_cost) AS total_cost
        FROM ai_model_usage amu
        JOIN sys_user u ON amu.user_id = u.id
        WHERE amu.date BETWEEN #{startDate} AND #{endDate}
        GROUP BY amu.user_id, u.username, u.real_name
        ORDER BY total_tokens DESC
        LIMIT #{topN}
    """)
    List<UserUsageRankVO> selectTopUsers(
        @Param("topN") Integer topN,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    Map<String, Object> getUserUsageStats(@Param("userId") Long userId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    List<Map<String, Object>> getUserModelUsage(@Param("userId") Long userId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    List<Map<String, Object>> getUserRequestTypeUsage(@Param("userId") Long userId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    LocalDateTime getUserLastActiveTime(@Param("userId") Long userId);

    Map<String, Object> getModelUsageStats(@Param("modelId") String modelId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    List<Map<String, Object>> getModelUserUsage(@Param("modelId") String modelId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    List<Map<String, Object>> getModelDailyUsage(@Param("modelId") String modelId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    Map<String, Object> getProviderUsageStats(@Param("providerId") Long providerId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    Map<String, Object> getGlobalUsageStats(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    List<Map<String, Object>> getHourlyUsageTrend(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    List<Map<String, Object>> getDailyUsageTrend(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    List<Map<String, Object>> getWeeklyUsageTrend(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    List<Map<String, Object>> getMonthlyUsageTrend(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    List<Map<String, Object>> getUserRankingByRequests(@Param("limit") Integer limit, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    List<Map<String, Object>> getUserRankingByTokens(@Param("limit") Integer limit, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    List<Map<String, Object>> getUserRankingByCost(@Param("limit") Integer limit, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    List<Map<String, Object>> getModelPerformanceRanking(@Param("limit") Integer limit, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    Map<String, Object> getCostAnalysis(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    List<Map<String, Object>> getProviderCostAnalysis(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    List<Map<String, Object>> getModelCostAnalysis(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    List<Map<String, Object>> getUserCostAnalysis(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    List<Map<String, Object>> getMonthlyCostAnalysis(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    List<Map<String, Object>> findModelsWithHighFailureRate(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate, @Param("failureRateThreshold") double failureRateThreshold, @Param("minRequests") int minRequests);
}
