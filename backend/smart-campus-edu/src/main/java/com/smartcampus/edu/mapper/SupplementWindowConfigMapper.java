package com.smartcampus.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.edu.entity.SupplementWindowConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 补退选窗口配置Mapper
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Mapper
public interface SupplementWindowConfigMapper extends BaseMapper<SupplementWindowConfig> {

    /**
     * 按学期查询补退选窗口配置
     */
    SupplementWindowConfig selectBySemester(@Param("semester") String semester);
}
