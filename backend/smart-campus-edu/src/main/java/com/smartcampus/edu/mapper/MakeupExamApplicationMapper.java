package com.smartcampus.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.edu.entity.MakeupExamApplication;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 补考/缓考申请Mapper接口
 *
 * @author BaSui
 * @date 2025-10-17
 * @description TDD开发 - 补考/缓考数据访问层
 */
@Mapper
public interface MakeupExamApplicationMapper extends BaseMapper<MakeupExamApplication> {

    /**
     * 统计学生在某次考试的补考/缓考申请数量
     *
     * @param studentId 学生ID
     * @param examId    考试ID
     * @param examType  考试类型（1-补考/2-缓考）
     * @return 申请数量
     */
    int countByStudentAndExam(@Param("studentId") Long studentId, 
                               @Param("examId") Long examId, 
                               @Param("examType") Integer examType);

    /**
     * 查询学生的所有申请记录
     *
     * @param studentId 学生ID
     * @return 申请记录列表
     */
    List<MakeupExamApplication> findByStudentId(@Param("studentId") Long studentId);

    /**
     * 查询学生的指定类型申请记录
     *
     * @param studentId 学生ID
     * @param examType  考试类型（1-补考/2-缓考）
     * @return 申请记录列表
     */
    List<MakeupExamApplication> findByStudentIdAndType(@Param("studentId") Long studentId, 
                                                         @Param("examType") Integer examType);

    /**
     * 按审批状态查询
     *
     * @param approvalStatus 审批状态（0-待审批/1-通过/2-拒绝）
     * @return 申请记录列表
     */
    List<MakeupExamApplication> findByApprovalStatus(@Param("approvalStatus") Integer approvalStatus);

    /**
     * 查询课程的补考/缓考记录
     *
     * @param courseId 课程ID
     * @return 申请记录列表
     */
    List<MakeupExamApplication> findByCourseId(@Param("courseId") Long courseId);

    /**
     * 查询课程某次考试的补考/缓考记录
     *
     * @param courseId 课程ID
     * @param examId   考试ID
     * @param examType 考试类型（1-补考/2-缓考）
     * @return 申请记录列表
     */
    List<MakeupExamApplication> findByCourseAndExam(@Param("courseId") Long courseId, 
                                                      @Param("examId") Long examId, 
                                                      @Param("examType") Integer examType);

    /**
     * 查询所有申请记录
     *
     * @return 申请记录列表
     */
    List<MakeupExamApplication> findAll();
}
