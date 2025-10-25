package com.smartcampus.hr.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.hr.entity.PerformanceEvaluation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 绩效考核Mapper
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface PerformanceEvaluationMapper extends BaseMapper<PerformanceEvaluation> {

    /**
     * 查询部门绩效统计
     */
    List<Map<String, Object>> selectDepartmentStatistics(@Param("year") Integer year, 
                                                          @Param("period") Integer period);

    /**
     * 查询员工排名
     */
    List<Map<String, Object>> selectEmployeeRanking(@Param("year") Integer year, 
                                                     @Param("period") Integer period);
}
