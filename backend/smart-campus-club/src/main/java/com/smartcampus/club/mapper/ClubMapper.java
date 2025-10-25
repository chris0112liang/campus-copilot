package com.smartcampus.club.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.club.entity.Club;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 社团Mapper接口
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 社团数据访问层
 */
@Mapper
public interface ClubMapper extends BaseMapper<Club> {

    /**
     * 根据社团编号查询社团
     *
     * @param clubCode 社团编号
     * @return 社团信息
     */
    Club selectByClubCode(@Param("clubCode") String clubCode);

    /**
     * 根据社团名称查询社团
     *
     * @param clubName 社团名称
     * @return 社团信息
     */
    Club selectByClubName(@Param("clubName") String clubName);
}
