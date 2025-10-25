package com.smartcampus.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.edu.entity.MajorChangeRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 转专业记录Mapper接口
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 转专业记录数据访问层
 */
@Mapper
public interface MajorChangeRecordMapper extends BaseMapper<MajorChangeRecord> {

    /**
     * 根据学生ID查询转专业记录
     *
     * @param studentId 学生ID
     * @return 转专业记录列表
     */
    List<MajorChangeRecord> findByStudentId(@Param("studentId") Long studentId);

    /**
     * 统计学生待审批的转专业记录数量
     *
     * @param studentId 学生ID
     * @return 待审批记录数量
     */
    int countPendingByStudentId(@Param("studentId") Long studentId);

    /**
     * 查询待审批记录列表
     *
     * @return 待审批记录列表
     */
    List<MajorChangeRecord> findPendingApprovals();
}
