package com.smartcampus.feedback.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.feedback.entity.LeaderMailbox;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;

/**
 * 领导信箱Mapper
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface LeaderMailboxMapper extends BaseMapper<LeaderMailbox> {

    /**
     * 根据查询码查询
     */
    @Select("SELECT * FROM leader_mailbox WHERE query_code = #{queryCode}")
    LeaderMailbox selectByQueryCode(@Param("queryCode") String queryCode);

    /**
     * 统计指定IP在指定时间范围内的提交次数
     */
    @Select("SELECT COUNT(*) FROM leader_mailbox WHERE ip_address = #{ipAddress} AND created_at >= #{startTime}")
    Integer countByIpAndTimeRange(@Param("ipAddress") String ipAddress, @Param("startTime") LocalDateTime startTime);
}
