package com.smartcampus.club.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.club.entity.ClubBudget;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 社团预算Mapper接口
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 社团预算数据访问层
 */
@Mapper
public interface ClubBudgetMapper extends BaseMapper<ClubBudget> {

    /**
     * 根据社团ID和年度查询预算
     *
     * @param clubId 社团ID
     * @param year   年度
     * @return 预算信息
     */
    ClubBudget selectByClubIdAndYear(@Param("clubId") Long clubId, @Param("year") Integer year);
}
