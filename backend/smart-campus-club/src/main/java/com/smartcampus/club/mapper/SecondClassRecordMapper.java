package com.smartcampus.club.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.club.entity.SecondClassRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 第二课堂记录Mapper接口
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 第二课堂记录数据访问层
 */
@Mapper
public interface SecondClassRecordMapper extends BaseMapper<SecondClassRecord> {

    /**
     * 根据学生ID和活动ID查询记录
     *
     * @param studentId  学生ID
     * @param activityId 活动ID
     * @return 记录
     */
    SecondClassRecord selectByStudentIdAndActivityId(@Param("studentId") Long studentId, @Param("activityId") Long activityId);

    /**
     * 查询学生总学分
     *
     * @param studentId 学生ID
     * @return 总学分
     */
    Integer sumCreditByStudentId(@Param("studentId") Long studentId);

    /**
     * 按学年学期查询学分
     *
     * @param studentId    学生ID
     * @param academicYear 学年
     * @param semester     学期
     * @return 学分
     */
    Integer sumCreditByStudentIdAndSemester(@Param("studentId") Long studentId,
                                             @Param("academicYear") Integer academicYear,
                                             @Param("semester") Integer semester);

    /**
     * 按活动类型查询学分
     *
     * @param studentId    学生ID
     * @param activityType 活动类型
     * @return 学分
     */
    Integer sumCreditByStudentIdAndActivityType(@Param("studentId") Long studentId, @Param("activityType") Integer activityType);

    /**
     * 查询学生学分详情列表
     *
     * @param studentId 学生ID
     * @return 记录列表
     */
    List<SecondClassRecord> selectByStudentId(@Param("studentId") Long studentId);

    /**
     * 查询学分排名前N的学生
     *
     * @param limit 数量
     * @return 学生列表
     */
    List<Map<String, Object>> selectTopStudents(@Param("limit") Integer limit);

    /**
     * 统计学生参与活动数量
     *
     * @param studentId 学生ID
     * @return 活动数量
     */
    Integer countActivitiesByStudentId(@Param("studentId") Long studentId);

    /**
     * 查询学分低于指定值的学生
     *
     * @param minCredit 最低学分
     * @return 学生列表
     */
    List<Map<String, Object>> selectStudentsWithLowCredit(@Param("minCredit") Integer minCredit);

    /**
     * 按类型统计学分
     *
     * @param studentId 学生ID
     * @return 统计结果
     */
    List<Map<String, Object>> selectCreditStatisticsByType(@Param("studentId") Long studentId);
}
