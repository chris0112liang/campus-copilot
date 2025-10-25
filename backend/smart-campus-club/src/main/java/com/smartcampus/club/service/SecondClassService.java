package com.smartcampus.club.service;

import com.smartcampus.club.entity.SecondClassRecord;

import java.util.List;
import java.util.Map;

/**
 * 第二课堂服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 第二课堂成绩单服务（学分统计/排名/证书生成）
 */
public interface SecondClassService {

    /**
     * 记录学分
     *
     * @param studentId  学生ID
     * @param activityId 活动ID
     * @param checkInId  签到记录ID
     * @return 是否成功
     */
    boolean recordCredit(Long studentId, Long activityId, Long checkInId);

    /**
     * 查询学生总学分
     *
     * @param studentId 学生ID
     * @return 总学分
     */
    int getTotalCredit(Long studentId);

    /**
     * 按学年学期查询学分
     *
     * @param studentId    学生ID
     * @param academicYear 学年
     * @param semester     学期
     * @return 学分
     */
    int getCreditBySemester(Long studentId, Integer academicYear, Integer semester);

    /**
     * 按活动类型查询学分
     *
     * @param studentId    学生ID
     * @param activityType 活动类型
     * @return 学分
     */
    int getCreditByActivityType(Long studentId, Integer activityType);

    /**
     * 查询学分详情
     *
     * @param studentId 学生ID
     * @return 学分记录列表
     */
    List<SecondClassRecord> getCreditDetails(Long studentId);

    /**
     * 生成第二课堂证书
     *
     * @param studentId       学生ID
     * @param requiredCredit  要求学分
     * @return 是否成功
     */
    boolean generateCertificate(Long studentId, Integer requiredCredit);

    /**
     * 查询学分排名
     *
     * @param limit 返回数量
     * @return 排名列表
     */
    List<Map<String, Object>> getRankings(Integer limit);

    /**
     * 统计活动参与度
     *
     * @param studentId 学生ID
     * @return 参与活动数量
     */
    int getParticipationStatistics(Long studentId);

    /**
     * 查询低学分预警学生
     *
     * @param minCredit 最低学分要求
     * @return 学生列表
     */
    List<Map<String, Object>> getLowCreditWarningStudents(Integer minCredit);

    /**
     * 按类型统计学分
     *
     * @param studentId 学生ID
     * @return 统计结果
     */
    List<Map<String, Object>> getCreditStatisticsByType(Long studentId);
}
