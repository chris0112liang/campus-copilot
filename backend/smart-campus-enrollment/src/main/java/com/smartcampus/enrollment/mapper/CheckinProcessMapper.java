package com.smartcampus.enrollment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.enrollment.entity.CheckinProcess;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 报到流程Mapper接口
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Mapper
public interface CheckinProcessMapper extends BaseMapper<CheckinProcess> {

    /**
     * 根据学生ID和年份查询报到流程
     *
     * @param studentId 学生ID
     * @param year 报到年份
     * @return 报到流程
     */
    CheckinProcess selectByStudentIdAndYear(@Param("studentId") Long studentId, @Param("year") Integer year);
}
