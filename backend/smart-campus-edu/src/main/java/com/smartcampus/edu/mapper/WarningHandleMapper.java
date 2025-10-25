package com.smartcampus.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.edu.entity.WarningHandle;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 预警处理记录Mapper
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Mapper
public interface WarningHandleMapper extends BaseMapper<WarningHandle> {

    /**
     * 查询预警的处理记录
     *
     * @param warningId 预警ID
     * @return 处理记录列表
     */
    @Select("SELECT * FROM edu_warning_handle " +
            "WHERE warning_id = #{warningId} AND deleted = FALSE " +
            "ORDER BY handle_time DESC")
    List<WarningHandle> selectByWarningId(@Param("warningId") Long warningId);
}
