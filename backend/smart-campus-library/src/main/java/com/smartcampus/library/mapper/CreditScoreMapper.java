package com.smartcampus.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.library.entity.CreditScore;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 信用积分Mapper
 *
 * @author BaSui
 * @date 2025-10-15
 */
@Mapper
public interface CreditScoreMapper extends BaseMapper<CreditScore> {
    
    /**
     * 根据用户ID查询信用积分
     */
    @Select("SELECT * FROM lib_credit_score WHERE user_id = #{userId} AND deleted = 0")
    CreditScore selectByUserId(@Param("userId") Long userId);
    
    /**
     * 查询黑名单用户
     */
    @Select("SELECT * FROM lib_credit_score WHERE is_blacklisted = 1 AND deleted = 0")
    List<CreditScore> selectBlacklistedUsers();
    
    /**
     * 查询信用等级为指定级别的用户
     */
    @Select("SELECT * FROM lib_credit_score WHERE level = #{level} AND deleted = 0")
    List<CreditScore> selectByLevel(@Param("level") String level);
}
