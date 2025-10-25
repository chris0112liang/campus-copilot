package com.smartcampus.club.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.club.entity.ActivityCheckIn;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 活动签到Mapper接口
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 活动签到数据访问层
 */
@Mapper
public interface ActivityCheckInMapper extends BaseMapper<ActivityCheckIn> {

    /**
     * 根据报名记录ID查询签到记录
     *
     * @param enrollmentId 报名记录ID
     * @return 签到记录
     */
    ActivityCheckIn selectByEnrollmentId(@Param("enrollmentId") Long enrollmentId);

    /**
     * 根据学生ID查询签到记录列表
     *
     * @param studentId 学生ID
     * @return 签到记录列表
     */
    List<ActivityCheckIn> selectByStudentId(@Param("studentId") Long studentId);

    /**
     * 分页查询活动签到记录
     *
     * @param page       分页参数
     * @param activityId 活动ID
     * @return 分页结果
     */
    Page<ActivityCheckIn> selectByActivityId(Page<ActivityCheckIn> page, @Param("activityId") Long activityId);

    /**
     * 统计活动签到人数
     *
     * @param activityId 活动ID
     * @return 签到人数
     */
    Integer countByActivityId(@Param("activityId") Long activityId);

    /**
     * 查询活动的所有签到记录（用于批量发放学分）
     *
     * @param activityId 活动ID
     * @return 签到记录列表
     */
    List<ActivityCheckIn> selectByActivityId(@Param("activityId") Long activityId);
}
