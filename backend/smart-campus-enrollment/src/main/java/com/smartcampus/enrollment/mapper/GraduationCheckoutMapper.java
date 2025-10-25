package com.smartcampus.enrollment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.enrollment.entity.GraduationCheckout;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 离校申请Mapper接口
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Mapper
public interface GraduationCheckoutMapper extends BaseMapper<GraduationCheckout> {

    /**
     * 根据学生ID和年份查询离校申请
     *
     * @param studentId 学生ID
     * @param year 毕业年份
     * @return 离校申请
     */
    GraduationCheckout selectByStudentIdAndYear(@Param("studentId") Long studentId, @Param("year") Integer year);
}
