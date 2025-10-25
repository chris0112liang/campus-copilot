package com.smartcampus.club.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.club.entity.ClubExpense;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 社团报销Mapper接口
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 社团报销数据访问层
 */
@Mapper
public interface ClubExpenseMapper extends BaseMapper<ClubExpense> {

    /**
     * 根据社团ID查询报销记录列表
     *
     * @param clubId 社团ID
     * @return 报销记录列表
     */
    List<ClubExpense> selectByClubId(@Param("clubId") Long clubId);
}
