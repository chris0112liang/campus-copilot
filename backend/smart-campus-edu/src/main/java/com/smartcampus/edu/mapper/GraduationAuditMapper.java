package com.smartcampus.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.edu.entity.GraduationAudit;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 毕业审核记录Mapper接口
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Mapper
public interface GraduationAuditMapper extends BaseMapper<GraduationAudit> {

    /**
     * 查询学生的审核记录
     *
     * @param studentId 学生ID
     * @return 审核记录列表
     */
    List<GraduationAudit> selectByStudentId(@Param("studentId") Long studentId);

    /**
     * 查询学生最新的审核记录
     *
     * @param studentId 学生ID
     * @return 最新审核记录
     */
    GraduationAudit selectLatestByStudentId(@Param("studentId") Long studentId);
}
