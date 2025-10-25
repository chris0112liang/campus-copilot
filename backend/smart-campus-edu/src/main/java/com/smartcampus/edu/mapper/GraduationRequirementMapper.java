package com.smartcampus.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.edu.entity.GraduationRequirement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 毕业要求配置Mapper接口
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Mapper
public interface GraduationRequirementMapper extends BaseMapper<GraduationRequirement> {

    /**
     * 根据专业ID和入学年份查询毕业要求
     *
     * @param majorId        专业ID
     * @param enrollmentYear 入学年份
     * @return 毕业要求配置
     */
    GraduationRequirement selectByMajorAndYear(@Param("majorId") Long majorId,
                                                @Param("enrollmentYear") Integer enrollmentYear);
}
