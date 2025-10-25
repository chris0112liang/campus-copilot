package com.smartcampus.club.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.club.entity.ActivityCheckIn;

import java.util.List;

/**
 * 活动签到服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 活动签到管理服务（生成二维码/签到/学分发放）
 */
public interface ActivityCheckInService {

    /**
     * 生成活动签到二维码
     *
     * @param activityId 活动ID
     * @return 签到二维码
     */
    String generateQRCode(Long activityId);

    /**
     * 扫码签到
     *
     * @param qrCode           签到二维码
     * @param studentId        学生ID
     * @param studentName      学生姓名
     * @param checkInLocation  签到位置（可选）
     * @return 是否成功
     */
    boolean checkInByQRCode(String qrCode, Long studentId, String studentName, String checkInLocation);

    /**
     * 手动签到
     *
     * @param activityId  活动ID
     * @param studentId   学生ID
     * @param studentName 学生姓名
     * @return 是否成功
     */
    boolean manualCheckIn(Long activityId, Long studentId, String studentName);

    /**
     * 分页查询活动签到记录
     *
     * @param page       分页参数
     * @param activityId 活动ID
     * @return 分页结果
     */
    Page<ActivityCheckIn> listCheckInRecords(Page<ActivityCheckIn> page, Long activityId);

    /**
     * 查询学生签到记录
     *
     * @param studentId 学生ID
     * @return 签到记录列表
     */
    List<ActivityCheckIn> listStudentCheckIns(Long studentId);

    /**
     * 统计活动签到率
     *
     * @param activityId 活动ID
     * @return 签到率（0-1之间）
     */
    double calculateCheckInRate(Long activityId);

    /**
     * 发放第二课堂学分
     *
     * @param checkInId 签到记录ID
     * @return 是否成功
     */
    boolean awardSecondClassCredit(Long checkInId);

    /**
     * 批量发放活动学分
     *
     * @param activityId 活动ID
     * @return 发放数量
     */
    int batchAwardCredits(Long activityId);
}
