package com.smartcampus.edu.service;

import com.smartcampus.edu.entity.StudentWarning;
import com.smartcampus.edu.entity.WarningHandle;
import com.smartcampus.edu.vo.WarningStatisticsVO;

import java.util.List;

/**
 * 学业预警服务接口
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 提供预警检测、通知、处理等功能
 */
public interface WarningService {

    /**
     * 执行预警检测（全部类型）
     * 检测学分、GPA、挂科、考勤、毕业预警
     */
    void detectAllWarnings();

    /**
     * 检测单个学生的预警
     *
     * @param studentId 学生ID
     * @return 预警记录列表
     */
    List<StudentWarning> detectStudentWarnings(Long studentId);

    /**
     * 检测学分预警
     *
     * @param studentId 学生ID
     * @return 预警记录（如果触发）
     */
    StudentWarning checkCreditWarning(Long studentId);

    /**
     * 检测GPA预警
     *
     * @param studentId 学生ID
     * @return 预警记录（如果触发）
     */
    StudentWarning checkGPAWarning(Long studentId);

    /**
     * 检测挂科预警
     *
     * @param studentId 学生ID
     * @return 预警记录（如果触发）
     */
    StudentWarning checkFailureWarning(Long studentId);

    /**
     * 查询学生的预警列表
     *
     * @param studentId 学生ID
     * @return 预警记录列表
     */
    List<StudentWarning> getStudentWarnings(Long studentId);

    /**
     * 查询学生未处理的预警
     *
     * @param studentId 学生ID
     * @return 预警记录列表
     */
    List<StudentWarning> getUnhandledWarnings(Long studentId);

    /**
     * 处理预警
     *
     * @param warningId 预警ID
     * @param handle 处理记录
     * @return 处理记录
     */
    WarningHandle handleWarning(Long warningId, WarningHandle handle);

    /**
     * 解除预警
     *
     * @param warningId 预警ID
     */
    void resolveWarning(Long warningId);

    /**
     * 发送预警通知
     *
     * @param warning 预警记录
     */
    void sendWarningNotification(StudentWarning warning);

    /**
     * 查询预警统计数据
     *
     * @return 统计数据VO
     */
    WarningStatisticsVO getWarningStatistics();

    /**
     * 查询指定条件的预警数量
     *
     * @param warningType 预警类型
     * @param warningLevel 预警等级
     * @param status 处理状态
     * @return 预警数量
     */
    Long countWarnings(Integer warningType, Integer warningLevel, Integer status);
}
