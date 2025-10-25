package com.smartcampus.publicinfo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.publicinfo.entity.RecruitmentInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 招生信息Mapper接口
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface RecruitmentInfoMapper extends BaseMapper<RecruitmentInfo> {

    /**
     * 原子性增加浏览次数
     * 
     * @param id 信息ID
     * @return 更新行数
     */
    @Update("UPDATE recruitment_info SET views = views + 1 WHERE id = #{id}")
    int incrementViews(@Param("id") Long id);

    /**
     * 查询可用的招生年份列表
     * 
     * @return 年份列表（降序）
     */
    @Select("SELECT DISTINCT year FROM recruitment_info WHERE status = 'published' ORDER BY year DESC")
    List<Integer> selectAvailableYears();
}
